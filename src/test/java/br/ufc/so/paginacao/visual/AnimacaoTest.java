package br.ufc.so.paginacao.visual;

import br.ufc.so.paginacao.entrada.ErroDeEntrada;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Só "avançar um passo" anima; voltar, reiniciar, saltar e ir ao fim mostram o estado final na hora.
class AnimacaoTest {

    private final PainelSimulacao painel = new PainelSimulacao();
    private final TabelaPassos tabela = painel.tabela();

    AnimacaoTest() throws ErroDeEntrada {
        painel.carrega(Path.of("traces", "silberschatz2001.trace"));
    }

    @Test
    void avancarUmPassoAnima() {
        painel.avanca();

        assertTrue(tabela.animando());
        assertTrue(tabela.progresso() < 1.0);
    }

    @Test
    void voltarMostraOEstadoFinalNaHora() {
        painel.avanca();
        painel.avanca();
        painel.volta();

        assertFalse(tabela.animando());
        assertEquals(1.0, tabela.progresso());
        assertEquals(1, painel.simulacao().posicao());
    }

    @Test
    void reiniciarEIrAoFimNaoAnimam() {
        painel.avanca();
        painel.reinicia();
        assertFalse(tabela.animando());

        painel.vaiParaOFim();
        assertFalse(tabela.animando());
    }

    @Test
    void saltoPelaTabelaSoAnimaSeForOPassoSeguinte() {
        painel.simulacao().irPara(3);
        tabela.setSize(1000, 400);

        clicaNaColuna(3);
        assertEquals(4, painel.simulacao().posicao());
        assertTrue(tabela.animando());

        clicaNaColuna(9);
        assertEquals(10, painel.simulacao().posicao());
        assertFalse(tabela.animando());
    }

    @Test
    void trocarAlgoritmoInterrompeAAnimacao() {
        painel.avanca();
        painel.defineAlgoritmo("lru");

        assertFalse(tabela.animando());
    }

    @Test
    void animacoesDesligadas() {
        painel.defineAnimacoes(false);
        painel.avanca();

        assertFalse(tabela.animando());
        assertFalse(tabela.animacoesLigadas());

        painel.defineAnimacoes(true);
        painel.avanca();
        assertTrue(tabela.animando());
    }

    @Test
    void desligarNoMeioDaAnimacaoTerminaNaHora() {
        painel.avanca();
        painel.defineAnimacoes(false);

        assertFalse(tabela.animando());
    }

    @Test
    void animacaoTerminaSozinha() throws InterruptedException {
        painel.avanca();
        long limite = System.currentTimeMillis() + 5 * TabelaPassos.DURACAO_ANIMACAO_MS;
        while (tabela.animando() && System.currentTimeMillis() < limite) {
            Thread.sleep(20);
        }

        assertFalse(tabela.animando());
        assertEquals(1.0, tabela.progresso());
    }

    @Test
    void quadrosIntermediariosDesenhamSemErros() {
        tabela.setSize(1000, 400);
        // Passo 4 (evicção), passo 5 (acerto) e passo 1 (frame livre)
        for (int posicao : new int[]{4, 5, 1}) {
            painel.simulacao().irPara(posicao);
            tabela.animaPassoAtual();
            for (double progresso = 0.0; progresso <= 1.0; progresso += 0.1) {
                tabela.congelaAnimacao(progresso);
                BufferedImage imagem = new BufferedImage(1000, 400, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = imagem.createGraphics();
                tabela.paint(g);
                g.dispose();
            }
            tabela.interrompeAnimacao();
        }
    }

    private void clicaNaColuna(int coluna) {
        tabela.dispatchEvent(new MouseEvent(tabela, MouseEvent.MOUSE_CLICKED, 0, 0,
                tabela.xDaColuna(coluna) + 3, tabela.yDaLinha(0) + 3, 1, false));
    }
}
