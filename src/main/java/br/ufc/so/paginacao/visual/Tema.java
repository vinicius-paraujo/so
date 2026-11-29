package br.ufc.so.paginacao.visual;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;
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
    public static final Color TEXTO_FUTURO = new Color(0xB6C0CF);
    public static final Color ACENTO = new Color(0x2563EB);
    public static final Color ACENTO_CLARO = new Color(0xDBE7FE);
    public static final Color COLUNA_ATUAL = new Color(0xEEF4FF);
    public static final Color BARRA_SUPERIOR = new Color(0x0F172A);

    public static final Color ACERTO = new Color(0x16A34A);
    public static final Color ACERTO_FUNDO = new Color(0xDCFCE7);
    public static final Color FALTA = new Color(0xDC2626);
    public static final Color FALTA_FUNDO = new Color(0xFEE2E2);
    public static final Color ENTROU = new Color(0x2563EB);
    public static final Color ENTROU_FUNDO = new Color(0xDBEAFE);
    public static final Color SAIU = new Color(0xEA580C);
    public static final Color ESCRITA_EM_DISCO = new Color(0x9333EA);
    public static final Color PONTEIRO = new Color(0x0F172A);

    private Tema() {
    }

    // Fontes embutidas no projeto (licença SIL OFL 1.1): as fontes lógicas do Java (SansSerif, Monospaced)
    // viram fontes diferentes em cada sistema operacional, e a interface deixaria de ter a mesma aparência.
    private static final Font SEM_SERIFA = carrega("Inter-Regular.otf", Font.SANS_SERIF, Font.PLAIN);
    private static final Font SEM_SERIFA_NEGRITO = carrega("Inter-SemiBold.otf", Font.SANS_SERIF, Font.BOLD);
    private static final Font MONOESPACADA = carrega("JetBrainsMono-Regular.ttf", Font.MONOSPACED, Font.PLAIN);
    private static final Font MONOESPACADA_NEGRITO = carrega("JetBrainsMono-Bold.ttf", Font.MONOSPACED, Font.BOLD);

    // Se o arquivo não puder ser lido, usa a fonte lógica equivalente, para que a janela abra de qualquer forma.
    private static Font carrega(String arquivo, String alternativa, int estilo) {
        try (InputStream entrada = Tema.class.getResourceAsStream("/fontes/" + arquivo)) {
            if (entrada != null) {
                return Font.createFont(Font.TRUETYPE_FONT, entrada);
            }
        } catch (IOException | FontFormatException erro) {
            // segue para a alternativa
        }
        return new Font(alternativa, estilo, 12);
    }

    public static Font fonte(float tamanho, boolean negrito) {
        return (negrito ? SEM_SERIFA_NEGRITO : SEM_SERIFA).deriveFont(tamanho);
    }

    public static Font fonteMonoespacada(float tamanho, boolean negrito) {
        return (negrito ? MONOESPACADA_NEGRITO : MONOESPACADA).deriveFont(tamanho);
    }

    public static void aplica() {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException erro) {
            // O tema multiplataforma sempre existe no JDK; se falhar, segue com o padrão.
        }
        FontUIResource normal = new FontUIResource(fonte(13f, false));
        for (String componente : new String[]{
            "Label", "Button", "List", "TextField", "TextArea", "ToolTip", "OptionPane", "FileChooser",
            "ComboBox", "Spinner", "FormattedTextField", "Slider",
        }) {
            UIManager.put(componente + ".font", normal);
        }
        UIManager.put("Panel.background", new ColorUIResource(FUNDO));
        UIManager.put("Label.foreground", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.background", new ColorUIResource(BARRA_SUPERIOR));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 8, 6, 8));
        UIManager.put("ComboBox.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(ACENTO_CLARO));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("ScrollPane.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("Slider.background", new ColorUIResource(SUPERFICIE));
    }
}
