package br.ufc.so.paginacao.visual;

import br.ufc.so.paginacao.entrada.ErroDeEntrada;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A tela é montada sem janela (modo headless); os botões e atalhos chamam as mesmas operações testadas aqui.
class PainelSimulacaoTest {

    private static final Path SILBERSCHATZ = Path.of("traces", "silberschatz2001.trace");
    private static final Path BELADY = Path.of("traces", "belady.trace");

    @TempDir
    Path pasta;

    private final PainelSimulacao painel = new PainelSimulacao();

    @Test
    void semTracoNadaAcontece() {
        assertNull(painel.simulacao());
        painel.avanca();
        painel.alternaReproducao();
        assertFalse(painel.reproduzindo());
        assertTrue(painel.textoDaExplicacao().contains("Abra um arquivo .trace"));
    }

    @Test
    void carregaComFifoE3FramesPorPadrao() throws ErroDeEntrada {
        painel.carrega(SILBERSCHATZ);

        assertEquals("FIFO", painel.simulacao().resultado().algoritmo());
        assertEquals(3, painel.simulacao().resultado().numeroFrames());
        assertEquals(0, painel.simulacao().posicao());
        assertEquals("Antes da primeira referência", painel.textoDoPasso());
    }

    @Test
    void avancaEVoltaAtualizandoAExplicacao() throws ErroDeEntrada {
        painel.carrega(SILBERSCHATZ);
        for (int i = 0; i < 4; i++) {
            painel.avanca();
        }

        assertEquals("Passo 4 de 20  ·  leitura da página 2", painel.textoDoPasso());
        assertTrue(painel.textoDaExplicacao().contains("FIFO compara o momento da carga"));

        painel.volta();
        assertEquals(3, painel.simulacao().posicao());
        painel.vaiParaOFim();
        assertTrue(painel.simulacao().noFim());
        painel.reinicia();
        assertTrue(painel.simulacao().noInicio());
    }

    @Test
    void trocarAlgoritmoOuFramesMantemOPasso() throws ErroDeEntrada {
        painel.carrega(BELADY);
        painel.simulacao().irPara(7);

        painel.defineAlgoritmo("lru");
        assertEquals("LRU", painel.simulacao().resultado().algoritmo());
        assertEquals(7, painel.simulacao().posicao());

        painel.defineFrames(4);
        assertEquals(4, painel.simulacao().resultado().numeroFrames());
        assertEquals(7, painel.simulacao().posicao());
    }

    @Test
    void anomaliaDeBeladyAparecePelosControles() throws ErroDeEntrada {
        painel.carrega(BELADY);
        painel.vaiParaOFim();
        assertEquals(9, painel.simulacao().faltas());

        painel.defineFrames(4);
        assertEquals(10, painel.simulacao().faltas());
    }

    @Test
    void painelPodeReceberOFocoDoTeclado() {
        // Nenhum outro componente da tela é focável; sem isto, as teclas não chegam aos atalhos
        assertTrue(painel.isFocusable());
    }

    @Test
    void atalhosDeTeclado() throws ErroDeEntrada {
        painel.carrega(SILBERSCHATZ);

        aciona("avancar");
        aciona("avancar");
        assertEquals(2, painel.simulacao().posicao());
        aciona("voltar");
        assertEquals(1, painel.simulacao().posicao());
        aciona("fim");
        assertTrue(painel.simulacao().noFim());
        aciona("reiniciar");
        assertTrue(painel.simulacao().noInicio());
        aciona("reproduzir");
        assertTrue(painel.reproduzindo());
        aciona("reproduzir");
        assertFalse(painel.reproduzindo());
    }

    @Test
    void reproduzirNoFimRecomecaDoInicio() throws ErroDeEntrada {
        painel.carrega(SILBERSCHATZ);
        painel.vaiParaOFim();

        painel.alternaReproducao();
        assertTrue(painel.reproduzindo());
        assertEquals(0, painel.simulacao().posicao());

        // Qualquer movimento manual pausa a reprodução
        painel.avanca();
        assertFalse(painel.reproduzindo());
    }

    @Test
    void cliqueNaTabelaLevaAoPasso() throws ErroDeEntrada {
        painel.carrega(SILBERSCHATZ);
        TabelaPassos tabela = painel.tabela();
        tabela.setSize(1000, 400);

        tabela.dispatchEvent(new MouseEvent(tabela, MouseEvent.MOUSE_CLICKED, 0, 0,
                tabela.xDaColuna(11) + 3, tabela.yDaLinha(0) + 3, 1, false));

        assertEquals(12, painel.simulacao().posicao());
    }

    @Test
    void tracoInvalidoNaoTrocaOQueEstaCarregado() throws ErroDeEntrada, IOException {
        painel.carrega(SILBERSCHATZ);
        SimulacaoPassoAPasso anterior = painel.simulacao();
        Path ruim = Files.writeString(pasta.resolve("ruim.trace"), "1\nX\n");

        assertThrows(ErroDeEntrada.class, () -> painel.carrega(ruim));
        assertSame(anterior, painel.simulacao());
    }

    private void aciona(String atalho) {
        painel.getActionMap().get(atalho).actionPerformed(new ActionEvent(painel, ActionEvent.ACTION_PERFORMED, atalho));
    }
}
