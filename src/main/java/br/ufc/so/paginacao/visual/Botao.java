package br.ufc.so.paginacao.visual;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;

// Botão plano com cantos arredondados, desenhado pelo próprio programa para não depender do tema do sistema.
// Não recebe foco, para que espaço e setas sempre cheguem aos atalhos da janela.
@SuppressWarnings("serial")
public final class Botao extends JButton {

    private final boolean principal;

    public Botao(String texto, boolean principal) {
        super(texto);
        this.principal = principal;
        setUI(new BasicButtonUI());
        setContentAreaFilled(false);
        setFocusPainted(false);
        setFocusable(false);
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        setFont(Tema.fonte(13.5f, true));
        setForeground(principal ? Color.WHITE : Tema.TEXTO);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ButtonModel modelo = getModel();
        Color fundo;
        if (!isEnabled()) {
            fundo = principal ? new Color(0xA8BCE8) : new Color(0xF1F4F8);
        } else if (modelo.isPressed()) {
            fundo = principal ? Tema.ACENTO.darker() : new Color(0xE2E8F0);
        } else if (modelo.isRollover()) {
            fundo = principal ? new Color(0x1D4ED8) : new Color(0xF1F5F9);
        } else {
            fundo = principal ? Tema.ACENTO : Tema.SUPERFICIE;
        }
        g.setColor(fundo);
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        if (!principal) {
            g.setColor(Tema.BORDA);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        }
        g.dispose();
        super.paintComponent(graphics);
    }

    @Override
    public void setEnabled(boolean habilitado) {
        super.setEnabled(habilitado);
        setForeground(habilitado ? (principal ? Color.WHITE : Tema.TEXTO) : Tema.TEXTO_SUAVE);
    }
}
