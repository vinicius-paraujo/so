package br.ufc.so.alocacao.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MemoriaLiberaTest {

    @Test
    void liberarEntreDoisAlocadosCriaUmBuracoSemCoalescencia() {
        Memoria memoria = new Montagem(64).alocado(1, 10).alocado(2, 8).alocado(3, 6).buraco(40).memoria();

        Relato relato = memoria.liberaPorId(2);

        assertTrue(relato.sucesso());
        assertEquals("id=2 @10 +8B", Layout.descreve(relato.blocoAfetado()));
        assertTrue(relato.buracosUnidos().isEmpty());
        assertEquals("id=1 @0 +10B, buraco @10 +8B, id=3 @18 +6B, buraco @24 +40B", Layout.completo(memoria));
        Invariantes.verifica(memoria);
    }

    @Test
    void uneComOBuracoPosterior() {
        Memoria memoria = new Montagem(64).alocado(1, 10).alocado(2, 8).alocado(3, 6).buraco(40).memoria();

        Relato relato = memoria.liberaPorId(3);

        assertEquals(List.of("buraco @24 +40B"), descreve(relato.buracosUnidos()));
        assertEquals("id=1 @0 +10B, id=2 @10 +8B, buraco @18 +46B", Layout.completo(memoria));
        Invariantes.verifica(memoria);
    }

    @Test
    void uneComOBuracoAnterior() {
        Memoria memoria = new Montagem(64).alocado(1, 10).buraco(8).alocado(3, 6).alocado(4, 40).memoria();

        Relato relato = memoria.liberaPorId(3);

        assertEquals(List.of("buraco @10 +8B"), descreve(relato.buracosUnidos()));
        assertEquals("id=1 @0 +10B, buraco @10 +14B, id=4 @24 +40B", Layout.completo(memoria));
        Invariantes.verifica(memoria);
    }

    @Test
    void uneComOsDoisVizinhos() {
        Memoria memoria = new Montagem(64).alocado(1, 10).buraco(8).alocado(3, 6).buraco(40).memoria();

        Relato relato = memoria.liberaPorId(3);

        assertEquals(List.of("buraco @10 +8B", "buraco @24 +40B"), descreve(relato.buracosUnidos()));
        assertEquals("id=1 @0 +10B, buraco @10 +54B", Layout.completo(memoria));
        Invariantes.verifica(memoria);
    }

    @Test
    void liberarOUnicoBlocoDeixaAMemoriaInteiraLivre() {
        Memoria memoria = new Montagem(32).alocado(1, 32).memoria();

        memoria.liberaPorId(1);

        assertEquals("buraco @0 +32B", Layout.completo(memoria));
        Invariantes.verifica(memoria);
    }

    @Test
    void freeaddrLiberaPeloEnderecoInicial() {
        Memoria memoria = new Montagem(64).alocado(1, 10).buraco(8).alocado(3, 6).buraco(40).memoria();

        Relato relato = memoria.liberaPorEndereco(18);

        assertTrue(relato.sucesso());
        assertEquals("id=3 @18 +6B", Layout.descreve(relato.blocoAfetado()));
        assertEquals("id=1 @0 +10B, buraco @10 +54B", Layout.completo(memoria));
        Invariantes.verifica(memoria);
    }

    @Test
    void liberarNaoMoveOPonteiroNemMudaOProximoId() {
        Memoria memoria = new Montagem(32).alocado(1, 8).alocado(2, 8).alocado(3, 8).buraco(8).ponteiro(24).memoria();

        memoria.liberaPorId(1);
        memoria.liberaPorEndereco(8);

        assertEquals(24, memoria.ponteiroNextFit());
        assertEquals(4, memoria.proximoId);
    }

    @ParameterizedTest
    @ValueSource(ints = {9, 2, 0, -1})
    void freeidDeIdInexistenteEhErroENaoAlteraAMemoria(int id) {
        Memoria memoria = new Montagem(64).alocado(1, 10).buraco(8).alocado(3, 6).buraco(40).memoria();
        String antes = Layout.completo(memoria);

        Relato relato = memoria.liberaPorId(id);

        assertFalse(relato.sucesso());
        assertEquals("Erro: não existe bloco alocado com id " + id, relato.mensagemErro());
        assertEquals(antes, Layout.completo(memoria));
    }

    // 5 fica no meio do id=1, 10 e 24 são inícios de buracos, 64 e -1 estão fora da memória.
    @ParameterizedTest
    @ValueSource(ints = {5, 10, 24, 64, -1})
    void freeaddrForaDoInicioDeUmBlocoAlocadoEhErroENaoAlteraAMemoria(int endereco) {
        Memoria memoria = new Montagem(64).alocado(1, 10).buraco(8).alocado(3, 6).buraco(40).memoria();
        String antes = Layout.completo(memoria);

        Relato relato = memoria.liberaPorEndereco(endereco);

        assertFalse(relato.sucesso());
        assertEquals("Erro: o endereço " + endereco + " não é o início de um bloco alocado", relato.mensagemErro());
        assertEquals(antes, Layout.completo(memoria));
    }

    @Test
    void liberarDuasVezesOMesmoIdEhErro() {
        Memoria memoria = new Montagem(32).alocado(1, 8).buraco(24).memoria();

        assertTrue(memoria.liberaPorId(1).sucesso());
        assertFalse(memoria.liberaPorId(1).sucesso());
    }

    private static List<String> descreve(List<Bloco> blocos) {
        return blocos.stream().map(Layout::descreve).toList();
    }
}
