package br.ufc.so.alocacao.visual;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import javax.swing.Icon;

// Pequeno ícone com a marcação usada no mapa, para a legenda e para a tabela de blocos.
public class Amostra implements Icon {

    public enum Tipo { ALOCADO, BURACO, EXAMINADO, ESCOLHIDO, LIBERADO, MOVIDO, PONTEIRO }

    private static final int LARGURA = 22;
    private static final int ALTURA = 14;

    private final Tipo tipo;
    private final Color cor;

    public Amostra(Tipo tipo) {
        this(tipo, Tema.corDoBloco(1));
    }

    // Cor usada no tipo ALOCADO (a cor do bloco); os demais tipos têm cor fixa.
    public Amostra(Tipo tipo, Color cor) {
        this.tipo = tipo;
        this.cor = cor;
    }

    @Override
    public void paintIcon(Component componente, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(x, y);
        switch (tipo) {
            case ALOCADO -> {
                g.setColor(cor);
                g.fillRect(0, 1, LARGURA, ALTURA - 2);
            }
            case BURACO -> {
                g.setColor(Tema.BURACO);
                g.fillRect(0, 1, LARGURA, ALTURA - 2);
                g.setClip(0, 1, LARGURA, ALTURA - 2);
                g.setColor(Tema.HACHURA);
                for (int i = -ALTURA; i < LARGURA; i += 5) {
                    g.drawLine(i, ALTURA, i + ALTURA, 0);
                }
                g.setClip(null);
                g.setColor(Tema.BORDA);
                g.drawRect(0, 1, LARGURA - 1, ALTURA - 3);
            }
            case EXAMINADO -> contorno(g, Tema.EXAMINADO, true);
            case ESCOLHIDO -> contorno(g, Tema.ESCOLHIDO, false);
            case LIBERADO -> contorno(g, Tema.LIBERADO, false);
            case MOVIDO -> contorno(g, Tema.MOVIDO, false);
            case PONTEIRO -> {
                g.setColor(Tema.PONTEIRO);
                g.fillPolygon(new Polygon(new int[] {LARGURA / 2 - 6, LARGURA / 2 + 6, LARGURA / 2}, new int[] {0, 0, 8}, 3));
                g.setStroke(new BasicStroke(2f));
                g.drawLine(LARGURA / 2, 8, LARGURA / 2, ALTURA);
            }
        }
        g.dispose();
    }

    private static void contorno(Graphics2D g, Color cor, boolean tracejado) {
        g.setColor(cor);
        g.setStroke(tracejado
                ? new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[] {4f, 3f}, 0f)
                : new BasicStroke(2.6f));
        g.drawRoundRect(2, 2, LARGURA - 4, ALTURA - 4, 5, 5);
    }

    @Override
    public int getIconWidth() {
        return LARGURA;
    }

    @Override
    public int getIconHeight() {
        return ALTURA;
    }
}
