package br.ufc.so.paginacao.visual;

import br.ufc.so.paginacao.entrada.ErroDeEntrada;
import org.junit.jupiter.api.Test;

import java.awt.event.MouseEvent;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComparacaoTest {

    private static final Path BELADY = Path.of("traces", "belady.trace");

    private final PainelSimulacao painel = new PainelSimulacao();

    ComparacaoTest() throws ErroDeEntrada {
        painel.carrega(BELADY);
    }

    @Test
    void desligadaNaoHaLadoB() {
        assertNull(painel.simulacaoB());
        assertNull(painel.textoDoAvisoDeBelady());
    }

    @Test
    void aoLigarBUsaOMesmoAlgoritmoComUmFrameAMais() {
        painel.defineAlgoritmo("lru");
        painel.defineFrames(3);
        painel.defineComparacao(true);

        assertNotNull(painel.simulacaoB());
        assertEquals("LRU", painel.simulacaoB().resultado().algoritmo());
        assertEquals(4, painel.simulacaoB().resultado().numeroFrames());
    }

    @Test
    void osDoisLadosAvancamJuntos() {
        painel.defineComparacao(true);

        painel.avanca();
        painel.avanca();
        assertEquals(2, painel.simulacaoB().posicao());
        painel.volta();
        assertEquals(1, painel.simulacaoB().posicao());
        painel.vaiParaOFim();
        assertTrue(painel.simulacaoB().noFim());
        painel.reinicia();
        assertTrue(painel.simulacaoB().noInicio());
    }

    @Test
    void cliqueNaTabelaDeBMoveOsDoisLados() {
        painel.defineComparacao(true);
        TabelaPassos tabelaB = painel.tabelaB();
        tabelaB.setSize(1000, 400);

        tabelaB.dispatchEvent(new MouseEvent(tabelaB, MouseEvent.MOUSE_CLICKED, 0, 0,
                tabelaB.xDaColuna(5) + 3, tabelaB.yDaLinha(0) + 3, 1, false));

        assertEquals(6, painel.simulacao().posicao());
        assertEquals(6, painel.simulacaoB().posicao());
    }

    @Test
    void trocarOLadoBMantemAPosicao() {
        painel.defineComparacao(true);
        for (int i = 0; i < 5; i++) {
            painel.avanca();
        }

        painel.defineAlgoritmoB("opt");
        painel.defineFramesB(2);

        assertEquals("OPT", painel.simulacaoB().resultado().algoritmo());
        assertEquals(2, painel.simulacaoB().resultado().numeroFrames());
        assertEquals(5, painel.simulacaoB().posicao());
        assertEquals("FIFO", painel.simulacao().resultado().algoritmo());
    }

    @Test
    void trocarOLadoANaoMudaAConfiguracaoDeB() {
        painel.defineComparacao(true);
        painel.defineAlgoritmo("lru");

        assertEquals("LRU", painel.simulacao().resultado().algoritmo());
        assertEquals("FIFO", painel.simulacaoB().resultado().algoritmo());
    }

    @Test
    void avisoDeBeladyComFifo3e4Frames() {
        painel.defineComparacao(true);

        String aviso = painel.textoDoAvisoDeBelady();
        assertNotNull(aviso);
        assertTrue(aviso.contains("com 4 frames, o FIFO tem 10 faltas"), aviso);
        assertTrue(aviso.contains("com 3 frames, tem 9"), aviso);
    }

    @Test
    void avisoTambemQuandoAEhOLadoComMaisFrames() {
        painel.defineFrames(4);
        painel.defineComparacao(true);
        painel.defineFramesB(3);

        assertNotNull(painel.textoDoAvisoDeBelady());
    }

    @Test
    void semAnomaliaNaoHaAviso() {
        painel.defineComparacao(true);

        painel.defineAlgoritmoB("lru");
        assertNull(painel.textoDoAvisoDeBelady(), "algoritmos diferentes");

        painel.defineAlgoritmoB("fifo");
        painel.defineFramesB(2);
        assertNull(painel.textoDoAvisoDeBelady(), "menos frames, mais faltas: o esperado");

        painel.defineAlgoritmo("lru");
        painel.defineAlgoritmoB("lru");
        painel.defineFramesB(4);
        assertNull(painel.textoDoAvisoDeBelady(), "LRU não apresenta a anomalia");
    }

    @Test
    void explicacaoMostraOsDoisLados() {
        painel.defineComparacao(true);
        for (int i = 0; i < 7; i++) {
            painel.avanca();
        }

        String texto = painel.textoDaExplicacao();
        assertTrue(texto.startsWith("A · FIFO, 3 frames: Falta com todos os frames ocupados."), texto);
        assertTrue(texto.contains("\n\nB · FIFO, 4 frames: Falta com todos os frames ocupados."), texto);
    }

    @Test
    void desligarVoltaAoModoSimples() {
        painel.defineComparacao(true);
        painel.avanca();
        painel.defineComparacao(false);

        assertNull(painel.simulacaoB());
        assertNull(painel.textoDoAvisoDeBelady());
        assertFalse(painel.textoDaExplicacao().contains("B ·"));
        assertEquals(1, painel.simulacao().posicao());
    }

    @Test
    void novoTracoRefazOsDoisLados() throws ErroDeEntrada {
        painel.defineComparacao(true);
        painel.carrega(Path.of("traces", "silberschatz2001.trace"));

        assertEquals(20, painel.simulacaoB().total());
        assertEquals(0, painel.simulacaoB().posicao());
    }

    @Test
    void asDuasTabelasAnimamAoAvancar() {
        painel.defineComparacao(true);
        painel.avanca();

        assertTrue(painel.tabela().animando());
        assertTrue(painel.tabelaB().animando());

        painel.volta();
        assertFalse(painel.tabela().animando());
        assertFalse(painel.tabelaB().animando());
    }
}
