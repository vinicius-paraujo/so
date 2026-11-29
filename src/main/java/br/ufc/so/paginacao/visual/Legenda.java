package br.ufc.so.paginacao.visual;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Legenda das marcações da tabela, desenhada com as mesmas cores e símbolos.
@SuppressWarnings("serial")
public final class Legenda extends JPanel {

    private enum Marca { ENTROU, ACESSADA, FALTA, ACERTO, SAIU, ESCRITA, PONTEIRO, BITS, ATUAL }

    public Legenda() {
        // Grade de 3 colunas: cabe sem cortar textos mesmo na largura mínima da janela
        super(new GridLayout(0, 3, 12, 4));
        setOpaque(false);
        item(Marca.ENTROU, "Página que entrou");
        item(Marca.ACESSADA, "Página acessada (acerto)");
        item(Marca.FALTA, "Falta de página");
        item(Marca.ACERTO, "Acerto");
        item(Marca.SAIU, "Página que saiu");
        item(Marca.ESCRITA, "Saiu com escrita em disco");
        item(Marca.PONTEIRO, "Ponteiro do Clock");
        item(Marca.BITS, "Bits R (Clock/NRU) e M");
        item(Marca.ATUAL, "Passo atual");
    }

    private void item(Marca marca, String texto) {
        JLabel rotulo = new JLabel(texto, new Amostra(marca), JLabel.LEFT);
        rotulo.setFont(Tema.fonte(12f, false));
        rotulo.setForeground(Tema.TEXTO_SUAVE);
        rotulo.setIconTextGap(6);
        add(rotulo);
    }

    private record Amostra(Marca marca) implements Icon {

        private static final int LARGURA = 26;
        private static final int ALTURA = 20;

        @Override
        public int getIconWidth() {
            return LARGURA;
        }

        @Override
        public int getIconHeight() {
            return ALTURA;
        }

        @Override
        public void paintIcon(Component componente, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            switch (marca) {
                case ENTROU -> {
                    g.setColor(Tema.ENTROU_FUNDO);
                    g.fillRoundRect(x + 1, y + 1, LARGURA - 2, ALTURA - 2, 6, 6);
                    g.setColor(Tema.ENTROU);
                    g.setStroke(new BasicStroke(1.5f));
                    g.drawRoundRect(x + 1, y + 1, LARGURA - 2, ALTURA - 2, 6, 6);
                    texto(g, "2", x, y, Tema.ENTROU, true);
                }
                case ACESSADA -> {
                    g.setColor(Tema.ACERTO);
                    g.setStroke(new BasicStroke(2f));
                    g.drawRoundRect(x + 1, y + 1, LARGURA - 2, ALTURA - 2, 6, 6);
                    texto(g, "0", x, y, Tema.TEXTO, true);
                }
                case FALTA -> {
                    g.setColor(Tema.FALTA_FUNDO);
                    g.fillRoundRect(x + 1, y + 1, LARGURA - 2, ALTURA - 2, 6, 6);
                    texto(g, "F", x, y, Tema.FALTA, true);
                }
                case ACERTO -> {
                    g.setColor(Tema.ACERTO_FUNDO);
                    g.fillRoundRect(x + 1, y + 1, LARGURA - 2, ALTURA - 2, 6, 6);
                    texto(g, "✓", x, y, Tema.ACERTO, true);
                }
                case SAIU -> texto(g, "7", x, y, Tema.SAIU, true);
                case ESCRITA -> texto(g, "1↓", x, y, Tema.ESCRITA_EM_DISCO, true);
                case PONTEIRO -> {
                    int meio = y + ALTURA / 2;
                    g.setColor(Tema.PONTEIRO);
                    g.fillPolygon(new int[]{x + 8, x + 18, x + 8}, new int[]{meio - 7, meio, meio + 7}, 3);
                }
                case BITS -> {
                    g.setFont(Tema.fonte(10f, true));
                    g.setColor(Tema.ACENTO);
                    g.drawString("R", x + 2, y + ALTURA - 5);
                    g.setColor(Tema.ESCRITA_EM_DISCO);
                    g.drawString("M", x + 14, y + ALTURA - 5);
                }
                case ATUAL -> {
                    g.setColor(Tema.COLUNA_ATUAL);
                    g.fillRect(x + 1, y + 1, LARGURA - 2, ALTURA - 2);
                    g.setColor(Tema.ACENTO);
                    g.setStroke(new BasicStroke(2f));
                    g.drawRect(x + 1, y + 1, LARGURA - 2, ALTURA - 2);
                }
            }
            g.dispose();
        }

        private static void texto(Graphics2D g, String texto, int x, int y, Color cor, boolean negrito) {
            g.setFont(Tema.fonteMonoespacada(13f, negrito));
            g.setColor(cor);
            FontMetrics metricas = g.getFontMetrics();
            g.drawString(texto, x + (LARGURA - metricas.stringWidth(texto)) / 2,
                    y + (ALTURA - metricas.getHeight()) / 2 + metricas.getAscent());
        }
    }
}
