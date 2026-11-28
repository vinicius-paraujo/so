package br.ufc.so.alocacao.visual;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;

// Tabela única de cores e fontes da interface. Usa o tema multiplataforma do Swing com as cores do projeto,
// para que a janela tenha a mesma aparência em qualquer sistema operacional.
public final class Tema {
    public static final Color FUNDO = new Color(0xF3F5F9);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color BORDA = new Color(0xD8DEE8);
    public static final Color TEXTO = new Color(0x1E293B);
    public static final Color TEXTO_SUAVE = new Color(0x64748B);
    public static final Color ACENTO = new Color(0x2563EB);
    public static final Color ACENTO_CLARO = new Color(0xDBE7FE);
    public static final Color BARRA_SUPERIOR = new Color(0x0F172A);

    public static final Color BURACO = new Color(0xEEF2F6);
    public static final Color HACHURA = new Color(0xC5CEDA);
    public static final Color EXAMINADO = new Color(0xF59E0B);
    public static final Color ESCOLHIDO = new Color(0x16A34A);
    public static final Color LIBERADO = new Color(0x0D9488);
    public static final Color MOVIDO = new Color(0x9333EA);
    public static final Color PONTEIRO = new Color(0xDC2626);
    public static final Color ERRO = new Color(0xB91C1C);
    public static final Color ERRO_FUNDO = new Color(0xFEE2E2);

    // Cores dos blocos alocados, repetidas em ciclo pelo id.
    private static final Color[] CORES_DOS_BLOCOS = {
        new Color(0x2563EB), new Color(0xE11D48), new Color(0x059669), new Color(0xD97706),
        new Color(0x7C3AED), new Color(0x0891B2), new Color(0xDB2777), new Color(0x65A30D),
        new Color(0x4F46E5), new Color(0xEA580C),
    };

    private Tema() {
    }

    public static Color corDoBloco(int id) {
        return CORES_DOS_BLOCOS[(id - 1) % CORES_DOS_BLOCOS.length];
    }

    // Branco sobre cores escuras e texto escuro sobre cores claras, pela luminância percebida.
    public static Color textoSobre(Color fundo) {
        double luminancia = 0.299 * fundo.getRed() + 0.587 * fundo.getGreen() + 0.114 * fundo.getBlue();
        return luminancia < 150 ? Color.WHITE : TEXTO;
    }

    public static Font fonte(float tamanho, boolean negrito) {
        return new Font(Font.SANS_SERIF, negrito ? Font.BOLD : Font.PLAIN, 12).deriveFont(tamanho);
    }

    public static Font fonteMonoespacada(float tamanho, boolean negrito) {
        return new Font(Font.MONOSPACED, negrito ? Font.BOLD : Font.PLAIN, 12).deriveFont(tamanho);
    }

    public static void aplica() {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException erro) {
            // O tema multiplataforma sempre existe no JDK; se falhar, segue com o padrão.
        }
        FontUIResource normal = new FontUIResource(fonte(13f, false));
        for (String componente : new String[] {
            "Label", "Button", "List", "Table", "TableHeader", "TextField", "TextArea", "ToolTip",
            "OptionPane", "FileChooser", "ComboBox", "CheckBox",
        }) {
            UIManager.put(componente + ".font", normal);
        }
        UIManager.put("Panel.background", new ColorUIResource(FUNDO));
        UIManager.put("Label.foreground", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.background", new ColorUIResource(BARRA_SUPERIOR));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 8, 6, 8));
        UIManager.put("Table.gridColor", new ColorUIResource(BORDA));
        UIManager.put("List.selectionBackground", new ColorUIResource(ACENTO_CLARO));
        UIManager.put("List.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("Table.selectionBackground", new ColorUIResource(ACENTO_CLARO));
        UIManager.put("Table.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("SplitPane.background", new ColorUIResource(FUNDO));
        UIManager.put("ScrollPane.background", new ColorUIResource(SUPERFICIE));
    }
}
