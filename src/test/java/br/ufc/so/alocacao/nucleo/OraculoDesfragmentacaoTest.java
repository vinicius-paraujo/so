package br.ufc.so.alocacao.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Tabela de defrag do enunciado: memória de 64 bytes com id=1 @0 +10B e id=3 @18 +6B.
class OraculoDesfragmentacaoTest {

    private Memoria memoria;

    @BeforeEach
    void preparaMemoriaDoExemplo() {
        memoria = new Memoria();
        memoria.inicializa(64);
        memoria.aloca(10, Algoritmo.FIRST_FIT);
        memoria.aloca(8, Algoritmo.FIRST_FIT);
        memoria.aloca(6, Algoritmo.FIRST_FIT);
        memoria.liberaPorId(2);
        assertEquals("id=1 @0 +10B, id=3 @18 +6B", Layout.alocados(memoria));
    }

    @Test
    void initColaOsBlocosNoFimEMoveOsDois() {
        Relato relato = memoria.desfragmenta(OpcaoDesfragmentacao.INIT);

        assertTrue(relato.sucesso());
        assertEquals(2, relato.blocosMovidos().size());
        assertEquals(16, relato.bytesMovidos());
        assertEquals("buraco @0 +48B, id=1 @48 +10B, id=3 @58 +6B", Layout.completo(memoria));
    }

    @Test
    void endColaOsBlocosNoInicioEMoveSoOId3() {
        Relato relato = memoria.desfragmenta(OpcaoDesfragmentacao.END);

        assertTrue(relato.sucesso());
        assertEquals(1, relato.blocosMovidos().size());
        assertEquals(3, relato.blocosMovidos().get(0).id());
        assertEquals(6, relato.bytesMovidos());
        assertEquals("id=1 @0 +10B, id=3 @10 +6B, buraco @16 +48B", Layout.completo(memoria));
    }

    // k=1 e k=2 custam 6 B; o empate vai para o maior k, então o id=3 fica em @10, e não em @58.
    @Test
    void optEscolheOMaiorKNoEmpate() {
        Relato relato = memoria.desfragmenta(OpcaoDesfragmentacao.OPT);

        assertTrue(relato.sucesso());
        assertEquals(1, relato.blocosMovidos().size());
        assertEquals(6, relato.bytesMovidos());
        assertEquals("id=1 @0 +10B, id=3 @10 +6B, buraco @16 +48B", Layout.completo(memoria));
    }

    @Test
    void desfragmentarZeraOPonteiroDoNextFit() {
        memoria.aloca(4, Algoritmo.NEXT_FIT);

        memoria.desfragmenta(OpcaoDesfragmentacao.END);

        assertEquals(0, memoria.ponteiroNextFit());
    }
}
