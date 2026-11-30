package br.ufc.so.alocacao.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

// First Fit, Best Fit, Worst Fit e o que é comum a todos os algoritmos.
class MemoriaAlocaTest {

    // Buracos @0 +8B, @12 +6B, @22 +8B e @34 +30B.
    private static Memoria memoriaComQuatroBuracos() {
        return new Montagem(64)
                .buraco(8).alocado(1, 4)
                .buraco(6).alocado(2, 4)
                .buraco(8).alocado(3, 4)
                .buraco(30)
                .memoria();
    }

    private static final List<String> QUATRO_BURACOS =
            List.of("buraco @0 +8B", "buraco @12 +6B", "buraco @22 +8B", "buraco @34 +30B");

    @Test
    void firstFitUsaOPrimeiroBuracoQueComporta() {
        Memoria memoria = memoriaComQuatroBuracos();

        Relato relato = memoria.aloca(5, Algoritmo.FIRST_FIT);

        assertEquals("id=4 @0 +5B", Layout.descreve(relato.blocoAfetado()));
        assertEquals(List.of("buraco @0 +8B"), descreve(relato.buracosExaminados()));
        Invariantes.verifica(memoria);
    }

    @Test
    void firstFitParaNoPrimeiroQueComportaMesmoQueSejaOUltimo() {
        Memoria memoria = memoriaComQuatroBuracos();

        Relato relato = memoria.aloca(9, Algoritmo.FIRST_FIT);

        assertEquals("id=4 @34 +9B", Layout.descreve(relato.blocoAfetado()));
        assertEquals(QUATRO_BURACOS, descreve(relato.buracosExaminados()));
        assertEquals("buraco @34 +30B", Layout.descreve(relato.buracoEscolhido()));
        Invariantes.verifica(memoria);
    }

    @Test
    void bestFitUsaOMenorBuracoQueComportaEExaminaTodos() {
        Memoria memoria = memoriaComQuatroBuracos();

        Relato relato = memoria.aloca(5, Algoritmo.BEST_FIT);

        assertEquals("id=4 @12 +5B", Layout.descreve(relato.blocoAfetado()));
        assertEquals(QUATRO_BURACOS, descreve(relato.buracosExaminados()));
        Invariantes.verifica(memoria);
    }

    // @0 e @22 têm 8 bytes: o empate vai para o menor endereço.
    @Test
    void bestFitDesempataPeloMenorEndereco() {
        Memoria memoria = memoriaComQuatroBuracos();

        Relato relato = memoria.aloca(7, Algoritmo.BEST_FIT);

        assertEquals("id=4 @0 +7B", Layout.descreve(relato.blocoAfetado()));
        Invariantes.verifica(memoria);
    }

    @Test
    void worstFitUsaOMaiorBuracoEExaminaTodos() {
        Memoria memoria = memoriaComQuatroBuracos();

        Relato relato = memoria.aloca(5, Algoritmo.WORST_FIT);

        assertEquals("id=4 @34 +5B", Layout.descreve(relato.blocoAfetado()));
        assertEquals(QUATRO_BURACOS, descreve(relato.buracosExaminados()));
        Invariantes.verifica(memoria);
    }

    @Test
    void worstFitDesempataPeloMenorEndereco() {
        Memoria memoria = new Montagem(64).buraco(10).alocado(1, 4).buraco(10).alocado(2, 40).memoria();

        Relato relato = memoria.aloca(3, Algoritmo.WORST_FIT);

        assertEquals("id=3 @0 +3B", Layout.descreve(relato.blocoAfetado()));
        Invariantes.verifica(memoria);
    }

    @ParameterizedTest
    @EnumSource(Algoritmo.class)
    void blocoOcupaOInicioDoBuracoEASobraContinuaLivre(Algoritmo algoritmo) {
        Memoria memoria = new Memoria();
        memoria.inicializa(32);

        memoria.aloca(10, algoritmo);

        assertEquals("id=1 @0 +10B, buraco @10 +22B", Layout.completo(memoria));
        Invariantes.verifica(memoria);
    }

    @ParameterizedTest
    @EnumSource(Algoritmo.class)
    void buracoDoTamanhoExatoNaoDeixaSobra(Algoritmo algoritmo) {
        Memoria memoria = new Montagem(64).alocado(1, 10).buraco(6).alocado(2, 48).memoria();

        memoria.aloca(6, algoritmo);

        assertEquals("id=1 @0 +10B, id=3 @10 +6B, id=2 @16 +48B", Layout.completo(memoria));
        Invariantes.verifica(memoria);
    }

    @ParameterizedTest
    @EnumSource(Algoritmo.class)
    void idsSaoSequenciaisENuncaReaproveitados(Algoritmo algoritmo) {
        Memoria memoria = new Memoria();
        memoria.inicializa(32);

        assertEquals(1, memoria.aloca(8, algoritmo).blocoAfetado().id());
        assertEquals(2, memoria.aloca(8, algoritmo).blocoAfetado().id());
        memoria.liberaPorId(1);
        memoria.liberaPorId(2);
        assertEquals(3, memoria.aloca(8, algoritmo).blocoAfetado().id());
        Invariantes.verifica(memoria);
    }

    @ParameterizedTest
    @EnumSource(Algoritmo.class)
    void falhaListaOsBuracosExaminadosSemEscolherNenhum(Algoritmo algoritmo) {
        Memoria memoria = memoriaComQuatroBuracos();

        Relato relato = memoria.aloca(31, algoritmo);

        assertFalse(relato.sucesso());
        assertNull(relato.buracoEscolhido());
        assertNull(relato.blocoAfetado());
        assertEquals(4, relato.buracosExaminados().size());
        assertEquals("Erro: sem espaço contíguo para 31 bytes (livre total: 52, maior buraco: 30)",
                relato.mensagemErro());
    }

    @ParameterizedTest
    @EnumSource(Algoritmo.class)
    void memoriaCheiaNaoTemBuracoParaExaminar(Algoritmo algoritmo) {
        Memoria memoria = new Montagem(16).alocado(1, 16).memoria();

        Relato relato = memoria.aloca(1, algoritmo);

        assertFalse(relato.sucesso());
        assertTrue(relato.buracosExaminados().isEmpty());
        assertEquals("Erro: sem espaço contíguo para 1 bytes (livre total: 0, maior buraco: 0)",
                relato.mensagemErro());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -3})
    void tamanhoNaoPositivoEhErroENaoAlteraAMemoria(int tamanho) {
        Memoria memoria = memoriaComQuatroBuracos();
        String antes = Layout.completo(memoria);

        Relato relato = memoria.aloca(tamanho, Algoritmo.FIRST_FIT);

        assertFalse(relato.sucesso());
        assertEquals("Erro: tamanho do bloco deve ser maior que zero (recebido: " + tamanho + ")",
                relato.mensagemErro());
        assertEquals(antes, Layout.completo(memoria));
        assertEquals(4, memoria.proximoId);
    }

    // O ponteiro fica logo após o último bloco alocado, qualquer que seja o algoritmo usado.
    @ParameterizedTest
    @EnumSource(value = Algoritmo.class, names = {"FIRST_FIT", "BEST_FIT", "WORST_FIT"})
    void qualquerAlocacaoBemSucedidaMoveOPonteiro(Algoritmo algoritmo) {
        Memoria memoria = memoriaComQuatroBuracos();

        Relato relato = memoria.aloca(5, algoritmo);

        Bloco novo = relato.blocoAfetado();
        assertEquals(novo.inicio() + novo.tamanho(), memoria.ponteiroNextFit());
    }

    private static List<String> descreve(List<Bloco> blocos) {
        return blocos.stream().map(Layout::descreve).toList();
    }
}
