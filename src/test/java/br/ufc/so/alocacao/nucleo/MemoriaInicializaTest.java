package br.ufc.so.alocacao.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MemoriaInicializaTest {

    @Test
    void antesDoInitNaoHaMemoria() {
        Memoria memoria = new Memoria();

        assertEquals(0, memoria.tamanho());
        assertTrue(memoria.blocos().isEmpty());
        Invariantes.verifica(memoria);
    }

    @Test
    void initCriaUmUnicoBuracoComAMemoriaInteira() {
        Memoria memoria = new Memoria();

        Relato relato = memoria.inicializa(64);

        assertTrue(relato.sucesso());
        assertEquals(64, memoria.tamanho());
        assertEquals("buraco @0 +64B", Layout.completo(memoria));
        assertEquals(1, memoria.proximoId);
        assertEquals(0, memoria.ponteiroNextFit());
        Invariantes.verifica(memoria);
    }

    @Test
    void initRepetidoTrocaOTamanho() {
        Memoria memoria = new Memoria();
        memoria.inicializa(64);

        memoria.inicializa(32);

        assertEquals("buraco @0 +32B", Layout.completo(memoria));
        Invariantes.verifica(memoria);
    }

    @Test
    void initRepetidoReiniciaIdsEPonteiro() {
        Memoria memoria = new Memoria();
        memoria.inicializa(64);
        memoria.aloca(10, Algoritmo.NEXT_FIT);
        memoria.aloca(8, Algoritmo.NEXT_FIT);

        memoria.inicializa(64);

        assertEquals("buraco @0 +64B", Layout.completo(memoria));
        assertEquals(0, memoria.ponteiroNextFit());
        assertEquals(1, memoria.aloca(4, Algoritmo.FIRST_FIT).blocoAfetado().id());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -5})
    void initComTamanhoNaoPositivoEhErroENaoAlteraAMemoria(int tamanho) {
        Memoria memoria = new Memoria();
        memoria.inicializa(32);

        Relato relato = memoria.inicializa(tamanho);

        assertFalse(relato.sucesso());
        assertEquals("Erro: tamanho da memória deve ser maior que zero (recebido: " + tamanho + ")",
                relato.mensagemErro());
        assertEquals(32, memoria.tamanho());
        assertEquals("buraco @0 +32B", Layout.completo(memoria));
    }

    @Test
    void blocosNaoPodemSerAlteradosPorFora() {
        Memoria memoria = new Memoria();
        memoria.inicializa(16);

        assertThrows(UnsupportedOperationException.class,
                () -> memoria.blocos().add(new Bloco(16, 4, false, 1)));
    }

    @Test
    void copiaGuardaOEstadoEhIndependenteDoOriginal() {
        Memoria memoria = new Memoria();
        memoria.inicializa(64);
        memoria.proximoId = 7;

        Memoria copia = memoria.copia();
        memoria.inicializa(16);

        assertEquals(64, copia.tamanho());
        assertEquals("buraco @0 +64B", Layout.completo(copia));
        assertEquals(7, copia.proximoId);
        assertEquals(0, copia.ponteiroNextFit());
    }
}
