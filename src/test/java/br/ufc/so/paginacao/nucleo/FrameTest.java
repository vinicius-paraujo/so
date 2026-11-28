package br.ufc.so.paginacao.nucleo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FrameTest {

    @Test
    void comecaVazio() {
        Frame frame = new Frame();

        assertTrue(frame.vazio());
        assertNull(frame.pagina());
    }

    @Test
    void cargaInicializaOsAtributos() {
        Frame frame = new Frame();
        frame.carrega(7, 3, true);

        assertEquals(7, frame.pagina());
        assertEquals(3, frame.cargaEm());
        assertEquals(3, frame.ultimoAcesso());
        assertEquals(1, frame.contadorAcessos());
        assertTrue(frame.bitR());
        assertTrue(frame.bitM());
    }

    @Test
    void acessoAtualizaOsAtributos() {
        Frame frame = new Frame();
        frame.carrega(7, 1, false);
        frame.zeraBitR();
        frame.registraAcesso(5, false);

        assertEquals(1, frame.cargaEm());
        assertEquals(5, frame.ultimoAcesso());
        assertEquals(2, frame.contadorAcessos());
        assertTrue(frame.bitR());
        assertFalse(frame.bitM());

        frame.registraAcesso(6, true);
        assertTrue(frame.bitM());
        // Uma leitura posterior não limpa o bit M
        frame.registraAcesso(7, false);
        assertTrue(frame.bitM());
    }

    @Test
    void novaCargaReiniciaOsAtributosDaPaginaAnterior() {
        Frame frame = new Frame();
        frame.carrega(7, 1, true);
        frame.registraAcesso(2, false);
        frame.registraAcesso(3, false);

        frame.carrega(4, 9, false);

        assertEquals(4, frame.pagina());
        assertEquals(9, frame.cargaEm());
        assertEquals(1, frame.contadorAcessos());
        assertFalse(frame.bitM());
    }
}
