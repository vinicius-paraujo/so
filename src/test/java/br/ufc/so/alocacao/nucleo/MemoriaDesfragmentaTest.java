package br.ufc.so.alocacao.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MemoriaDesfragmentaTest {

    @Test
    void relatoTrazOsBlocosMovidosJaNaPosicaoNova() {
        Memoria memoria = new Montagem(64).alocado(1, 10).buraco(8).alocado(3, 6).buraco(40).memoria();

        Relato relato = memoria.desfragmenta(OpcaoDesfragmentacao.END);

        assertEquals(List.of("id=3 @10 +6B"), descreve(relato.blocosMovidos()));
    }

    @Test
    void initMantemAOrdemRelativaComTresBlocos() {
        Memoria memoria = new Montagem(64)
                .alocado(1, 4).buraco(4).alocado(2, 8).buraco(20).alocado(3, 4).buraco(24)
                .memoria();

        Relato relato = memoria.desfragmenta(OpcaoDesfragmentacao.INIT);

        assertEquals("buraco @0 +48B, id=1 @48 +4B, id=2 @52 +8B, id=3 @60 +4B", Layout.completo(memoria));
        assertEquals(3, relato.blocosMovidos().size());
        assertEquals(16, relato.bytesMovidos());
        Invariantes.verifica(memoria);
    }

    // k=1 e k=2 movem só o id=2 (4 B); k=0 move 8 B e k=3 move 12 B. O empate vai para k=2.
    @Test
    void optDeixaOBuracoNoMeioQuandoIssoMoveMenos() {
        Memoria memoria = new Montagem(64)
                .alocado(1, 4).buraco(4).alocado(2, 4).buraco(44).alocado(3, 8)
                .memoria();

        Relato relato = memoria.desfragmenta(OpcaoDesfragmentacao.OPT);

        assertEquals("id=1 @0 +4B, id=2 @4 +4B, buraco @8 +48B, id=3 @56 +8B", Layout.completo(memoria));
        assertEquals(List.of("id=2 @4 +4B"), descreve(relato.blocosMovidos()));
        assertEquals(4, relato.bytesMovidos());
        Invariantes.verifica(memoria);
    }

    // Já colados no fim, k=0 não move nada; qualquer outro k moveria o id=1.
    @Test
    void optNaoMoveNadaQuandoOsBlocosJaEstaoColadosNoFim() {
        Memoria memoria = new Montagem(64).buraco(8).alocado(1, 4).alocado(2, 52).memoria();

        Relato relato = memoria.desfragmenta(OpcaoDesfragmentacao.OPT);

        assertEquals("buraco @0 +8B, id=1 @8 +4B, id=2 @12 +52B", Layout.completo(memoria));
        assertTrue(relato.blocosMovidos().isEmpty());
        assertEquals(0, relato.bytesMovidos());
    }

    @ParameterizedTest
    @EnumSource(OpcaoDesfragmentacao.class)
    void memoriaSemBlocosAlocadosContinuaUmBuracoSo(OpcaoDesfragmentacao opcao) {
        Memoria memoria = new Memoria();
        memoria.inicializa(32);

        Relato relato = memoria.desfragmenta(opcao);

        assertTrue(relato.sucesso());
        assertEquals("buraco @0 +32B", Layout.completo(memoria));
        assertTrue(relato.blocosMovidos().isEmpty());
    }

    @ParameterizedTest
    @EnumSource(OpcaoDesfragmentacao.class)
    void memoriaCheiaNaoMoveNadaNemCriaBuraco(OpcaoDesfragmentacao opcao) {
        Memoria memoria = new Montagem(32).alocado(1, 8).alocado(2, 24).memoria();

        Relato relato = memoria.desfragmenta(opcao);

        assertEquals("id=1 @0 +8B, id=2 @8 +24B", Layout.completo(memoria));
        assertEquals(0, relato.bytesMovidos());
        Invariantes.verifica(memoria);
    }

    @ParameterizedTest
    @EnumSource(OpcaoDesfragmentacao.class)
    void deixaUmUnicoBuracoEZeraOPonteiro(OpcaoDesfragmentacao opcao) {
        Memoria memoria = new Montagem(64)
                .buraco(2).alocado(1, 4).buraco(4).alocado(2, 8).buraco(20).alocado(3, 4).buraco(22)
                .ponteiro(42)
                .memoria();

        memoria.desfragmenta(opcao);

        assertEquals(1, memoria.quantidadeBuracos());
        assertEquals(48, memoria.maiorBuraco());
        assertEquals(0, memoria.ponteiroNextFit());
        assertEquals(4, memoria.proximoId);
        Invariantes.verifica(memoria);
    }

    private static List<String> descreve(List<Bloco> blocos) {
        return blocos.stream().map(Layout::descreve).toList();
    }
}
