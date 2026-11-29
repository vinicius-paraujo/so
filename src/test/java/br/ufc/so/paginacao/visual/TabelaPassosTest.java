package br.ufc.so.paginacao.visual;

import br.ufc.so.paginacao.Referencias;
import br.ufc.so.paginacao.nucleo.Simulador;
import br.ufc.so.paginacao.visual.TabelaPassos.Celula;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import static br.ufc.so.paginacao.visual.TabelaPassos.LINHA_CABECALHO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TabelaPassosTest {

    private static final String[] SILBERSCHATZ = {
        "7", "0", "1", "2", "0", "3", "0", "4", "2", "3", "0", "3", "2", "1", "2", "0", "1", "7", "0", "1"};

    private static TabelaPassos tabela(String algoritmo, int posicao) {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(
                Simulador.simula(algoritmo, 3, Referencias.de(SILBERSCHATZ)));
        simulacao.irPara(posicao);
        TabelaPassos tabela = new TabelaPassos();
        tabela.mostra(simulacao);
        tabela.setSize(1000, 400);
        return tabela;
    }

    @Test
    void colunasOcupamALarguraDisponivel() {
        TabelaPassos tabela = tabela("lru", 0);

        // (1000 - margens - rótulos) / 20 colunas
        assertEquals((1000 - 2 * TabelaPassos.MARGEM - TabelaPassos.LARGURA_ROTULOS) / 20, tabela.larguraColuna());

        tabela.setSize(300, 400);
        assertEquals(TabelaPassos.LARGURA_MINIMA_COLUNA, tabela.larguraColuna());
    }

    @Test
    void celulaNaPosicaoDoMouse() {
        TabelaPassos tabela = tabela("lru", 0);
        int x = tabela.xDaColuna(3) + 5;

        assertEquals(new Celula(3, LINHA_CABECALHO), tabela.celulaEm(x, tabela.yDaLinha(LINHA_CABECALHO) + 5));
        assertEquals(new Celula(3, 0), tabela.celulaEm(x, tabela.yDaLinha(0) + 5));
        assertEquals(new Celula(3, 2), tabela.celulaEm(x, tabela.yDaLinha(2) + 39));
        assertEquals(new Celula(3, 3), tabela.celulaEm(x, tabela.yDaLinha(3) + 5));
        assertEquals(new Celula(3, 4), tabela.celulaEm(x, tabela.yDaLinha(4) + 5));
        assertEquals(new Celula(19, 0), tabela.celulaEm(tabela.xDaColuna(19) + 1, tabela.yDaLinha(0) + 1));
    }

    @Test
    void foraDaGradeNaoHaCelula() {
        TabelaPassos tabela = tabela("lru", 0);

        assertNull(tabela.celulaEm(20, tabela.yDaLinha(0) + 5));
        assertNull(tabela.celulaEm(tabela.xDaColuna(20) + 2, tabela.yDaLinha(0) + 5));
        assertNull(tabela.celulaEm(tabela.xDaColuna(0) + 5, 2));
        assertNull(tabela.celulaEm(tabela.xDaColuna(0) + 5, tabela.yDaLinha(4) + TabelaPassos.ALTURA_RODAPE + 1));
    }

    @Test
    void cliqueLevaAoPassoDaColuna() {
        TabelaPassos tabela = tabela("lru", 0);
        int[] escolhido = {-1};
        tabela.aoEscolherPasso(posicao -> escolhido[0] = posicao);

        tabela.dispatchEvent(new MouseEvent(tabela, MouseEvent.MOUSE_CLICKED, 0, 0,
                tabela.xDaColuna(6) + 3, tabela.yDaLinha(LINHA_CABECALHO) + 3, 1, false));

        assertEquals(7, escolhido[0]);
    }

    @Test
    void dicaMostraOsAtributosDoFrame() {
        TabelaPassos tabela = tabela("lru", 5);

        String dica = tabela.dica(new Celula(3, 0));
        assertTrue(dica.contains("Frame 0"), dica);
        assertTrue(dica.contains("Página: 2"), dica);
        assertTrue(dica.contains("Carregada no passo: 4"), dica);
        assertTrue(dica.contains("Último acesso: passo 4"), dica);
        assertTrue(dica.contains("Acessos desde a carga: 1"), dica);
        assertTrue(dica.contains("R = 1 · M = 0"), dica);

        assertTrue(tabela.dica(new Celula(3, 4)).contains("saiu a página 7"));
        assertTrue(tabela.dica(new Celula(4, 3)).contains("acerto"));
        assertTrue(tabela.dica(new Celula(9, 0)).contains("ainda não processado"));
        assertTrue(tabela.dica(new Celula(9, LINHA_CABECALHO)).contains("Leitura da página 3"));
        assertTrue(tabela.dica(new Celula(0, 1)).contains("Vazio"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"fifo", "lru", "opt", "clock", "nru", "lfu", "mfu"})
    void desenhaSemErrosEmQualquerPasso(String algoritmo) {
        for (int posicao : new int[]{0, 1, 4, 20}) {
            TabelaPassos tabela = tabela(algoritmo, posicao);
            BufferedImage imagem = new BufferedImage(1000, 400, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = imagem.createGraphics();
            tabela.paint(g);
            g.dispose();
        }
    }

    @Test
    void semTracoMostraOrientacao() {
        TabelaPassos tabela = new TabelaPassos();
        tabela.setSize(600, 200);
        assertNull(tabela.celulaEm(150, 80));
        BufferedImage imagem = new BufferedImage(600, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagem.createGraphics();
        tabela.paint(g);
        g.dispose();
    }
}
