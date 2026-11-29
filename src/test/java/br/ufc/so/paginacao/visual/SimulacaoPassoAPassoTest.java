package br.ufc.so.paginacao.visual;

import br.ufc.so.paginacao.Referencias;
import br.ufc.so.paginacao.nucleo.Simulador;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulacaoPassoAPassoTest {

    // FIFO, 2 frames: falta, falta, acerto, falta (sai 1, escrita), falta (sai 2)
    private final SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(
            Simulador.simula("fifo", 2, Referencias.de("1W", "2", "1", "3", "4")));

    @Test
    void comecaAntesDaPrimeiraReferencia() {
        assertEquals(0, simulacao.posicao());
        assertTrue(simulacao.noInicio());
        assertNull(simulacao.passoAtual());
        assertEquals(0, simulacao.faltas());
        assertEquals(0.0, simulacao.taxaDeFaltas());
    }

    @Test
    void avancaEVoltaUmPassoPorVez() {
        simulacao.avanca();
        simulacao.avanca();
        assertEquals(2, simulacao.posicao());
        assertEquals(2, simulacao.passoAtual().numero());

        simulacao.volta();
        assertEquals(1, simulacao.posicao());
        assertEquals(1, simulacao.passoAtual().numero());
    }

    @Test
    void naoPassaDosLimites() {
        simulacao.volta();
        assertEquals(0, simulacao.posicao());

        simulacao.vaiParaOFim();
        assertTrue(simulacao.noFim());
        simulacao.avanca();
        assertEquals(5, simulacao.posicao());

        simulacao.irPara(99);
        assertEquals(5, simulacao.posicao());
        simulacao.irPara(-3);
        assertEquals(0, simulacao.posicao());
    }

    @Test
    void metricasContamSoAsReferenciasProcessadas() {
        simulacao.irPara(3);
        assertEquals(2, simulacao.faltas());
        assertEquals(0, simulacao.eviccoes());
        assertEquals(200.0 / 3, simulacao.taxaDeFaltas(), 1e-9);

        simulacao.irPara(4);
        assertEquals(3, simulacao.faltas());
        assertEquals(1, simulacao.eviccoes());
        assertEquals(1, simulacao.escritasEmDisco());

        simulacao.vaiParaOFim();
        assertEquals(simulacao.resultado().faltasDePagina(), simulacao.faltas());
        assertEquals(simulacao.resultado().eviccoes(), simulacao.eviccoes());
        assertEquals(simulacao.resultado().escritasEmDisco(), simulacao.escritasEmDisco());
    }

    @Test
    void reiniciaVoltaAoComeco() {
        simulacao.vaiParaOFim();
        simulacao.reinicia();
        assertTrue(simulacao.noInicio());
        assertFalse(simulacao.noFim());
    }
}
