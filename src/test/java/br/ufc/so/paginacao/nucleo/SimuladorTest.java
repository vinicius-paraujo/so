package br.ufc.so.paginacao.nucleo;

import br.ufc.so.paginacao.Referencias;
import br.ufc.so.paginacao.algoritmos.AlgoritmoSubstituicao;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Regras do laço comum, verificadas com FIFO ou com uma estratégia de teste.
class SimuladorTest {

    private static List<Integer> frames(Integer... paginas) {
        return Arrays.asList(paginas);
    }

    @Test
    void paginaNovaOcupaOMenorFrameLivre() {
        Resultado resultado = Simulador.simula("fifo", 3, Referencias.de("7", "0", "1"));

        assertEquals(frames(7, null, null), resultado.passos().get(0).framesDepois());
        assertEquals(frames(7, 0, null), resultado.passos().get(1).framesDepois());
        assertEquals(frames(7, 0, 1), resultado.passos().get(2).framesDepois());
        assertEquals(0, resultado.eviccoes());
    }

    @Test
    void framesQueSobramFicamVaziosNoConjuntoFinal() {
        Resultado resultado = Simulador.simula("fifo", 4, Referencias.de("5", "6", "5"));

        assertEquals(frames(5, 6, null, null), resultado.framesFinais());
        assertEquals(2, resultado.faltasDePagina());
        assertEquals(0, resultado.eviccoes());
    }

    @Test
    void vitimaSoEhEscolhidaComTodosOsFramesOcupados() {
        List<Integer> chamadas = new ArrayList<>();
        AlgoritmoSubstituicao sempreOFrame1 = new AlgoritmoSubstituicao() {
            @Override
            public String nome() {
                return "TESTE";
            }

            @Override
            public int escolheVitima(Frame[] frames, int instante) {
                for (Frame frame : frames) {
                    assertFalse(frame.vazio());
                }
                chamadas.add(instante);
                return 1;
            }
        };

        Resultado resultado = Simulador.simula(sempreOFrame1, 2, Referencias.de("1", "2", "1", "3", "4"));

        assertEquals(List.of(4, 5), chamadas);
        assertEquals("TESTE", resultado.algoritmo());
        assertEquals(frames(1, 4), resultado.framesFinais());
        assertEquals(2, resultado.eviccoes());
    }

    @Test
    void ganchoAposCadaReferenciaVeAPaginaJaCarregada() {
        List<String> chamadas = new ArrayList<>();
        AlgoritmoSubstituicao registraGancho = new AlgoritmoSubstituicao() {
            @Override
            public String nome() {
                return "TESTE";
            }

            @Override
            public int escolheVitima(Frame[] frames, int instante) {
                return 0;
            }

            @Override
            public void aposReferencia(Frame[] frames, int instante) {
                chamadas.add(instante + ":" + frames[0].pagina());
            }
        };

        Simulador.simula(registraGancho, 1, Referencias.de("5", "5", "6"));

        assertEquals(List.of("1:5", "2:5", "3:6"), chamadas);
    }

    @Test
    void passosRegistramAcertoFaltaERemocao() {
        Resultado resultado = Simulador.simula("fifo", 2, Referencias.de("1", "2", "1", "3"));
        List<Passo> passos = resultado.passos();

        assertEquals(4, passos.size());
        assertEquals(1, passos.get(0).numero());
        assertFalse(passos.get(0).acerto());
        assertNull(passos.get(0).paginaRemovida());

        assertTrue(passos.get(2).acerto());
        assertNull(passos.get(2).paginaRemovida());

        Passo eviccao = passos.get(3);
        assertEquals(new Referencia(3, false), eviccao.referencia());
        assertFalse(eviccao.acerto());
        assertEquals(1, eviccao.paginaRemovida());
        assertFalse(eviccao.escreveuEmDisco());
        assertEquals(frames(3, 2), eviccao.framesDepois());
    }

    @Test
    void escritaEmDiscoSoNaEviccaoDePaginaModificada() {
        // FIFO, 2 frames: 1 (modificada) sai no passo 3; 2 (só lida) sai no passo 4
        Resultado resultado = Simulador.simula("fifo", 2, Referencias.de("1W", "2", "3", "4"));

        assertEquals(2, resultado.eviccoes());
        assertEquals(1, resultado.escritasEmDisco());
        assertTrue(resultado.passos().get(2).escreveuEmDisco());
        assertFalse(resultado.passos().get(3).escreveuEmDisco());
    }

    @Test
    void escritaNumAcertoTornaAPaginaModificada() {
        Resultado resultado = Simulador.simula("fifo", 1, Referencias.de("1", "1W", "2"));

        assertEquals(1, resultado.escritasEmDisco());
    }

    @Test
    void paginaRecarregadaPerdeOBitM() {
        // 1 é modificada e sai (escrita); volta só lida e sai de novo (sem escrita)
        Resultado resultado = Simulador.simula("fifo", 1, Referencias.de("1W", "2", "1", "2"));

        assertEquals(3, resultado.eviccoes());
        assertEquals(1, resultado.escritasEmDisco());
    }

    @Test
    void paginasModificadasAindaResidentesNaoContam() {
        Resultado resultado = Simulador.simula("fifo", 3, Referencias.de("1W", "2W", "3W"));

        assertEquals(0, resultado.escritasEmDisco());
    }

    @Test
    void conjuntoResidenteFinalFifoSilberschatz() {
        Resultado resultado = Simulador.simula("fifo", 3, Referencias.de(
                "7", "0", "1", "2", "0", "3", "0", "4", "2", "3", "0", "3", "2", "1", "2", "0", "1", "7", "0", "1"));

        assertEquals("FIFO", resultado.algoritmo());
        assertEquals(15, resultado.faltasDePagina());
        assertEquals(12, resultado.eviccoes());
        assertEquals(frames(7, 0, 1), resultado.framesFinais());
    }

    @Test
    void passoGuardaOEstadoDosFramesAntesEDepois() {
        Resultado resultado = Simulador.simula("fifo", 2, Referencias.de("1W", "2", "1", "3"));

        Passo acerto = resultado.passos().get(2);
        assertEquals(0, acerto.frame());
        assertEquals(1, acerto.antes().get(0).contadorAcessos());
        assertEquals(2, acerto.depois().get(0).contadorAcessos());
        assertEquals(3, acerto.depois().get(0).ultimoAcesso());

        Passo eviccao = resultado.passos().get(3);
        assertEquals(0, eviccao.frame());
        assertEquals(new EstadoFrame(1, 1, 3, 2, true, true), eviccao.antes().get(0));
        assertEquals(new EstadoFrame(3, 4, 4, 1, true, false), eviccao.depois().get(0));
        assertTrue(eviccao.antes().get(1).equals(eviccao.depois().get(1)));
    }

    @Test
    void ponteiroSoEhRegistradoNoClock() {
        Passo fifo = Simulador.simula("fifo", 2, Referencias.de("1", "2", "3")).passos().get(2);
        assertNull(fifo.ponteiroAntes());
        assertNull(fifo.ponteiroDepois());

        Passo clock = Simulador.simula("clock", 2, Referencias.de("1", "2", "3")).passos().get(2);
        assertEquals(0, clock.ponteiroAntes());
        assertEquals(1, clock.ponteiroDepois());
    }

    @Test
    void numeroDeFramesInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> Simulador.simula("fifo", 0, Referencias.de("1")));
    }
}
