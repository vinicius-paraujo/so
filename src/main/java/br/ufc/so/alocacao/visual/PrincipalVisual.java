package br.ufc.so.alocacao.visual;

import java.awt.Dimension;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

// Abre a simulação visual. Com o caminho de um roteiro como argumento, já o carrega; sem argumento,
// carrega o exemplo do Next Fit quando ele está em roteiros/ e, senão, espera o usuário abrir um roteiro.
public final class PrincipalVisual {
    private static final Path EXEMPLO = Path.of("roteiros", "exemplo-nextfit.cmd");

    private PrincipalVisual() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.aplica();
            PainelSimulacao painel = new PainelSimulacao();
            if (args.length > 0) {
                painel.carrega(Path.of(args[0]));
            } else if (Files.isRegularFile(EXEMPLO)) {
                painel.carrega(EXEMPLO);
            }

            JFrame janela = new JFrame("Simulador de Alocação de Memória");
            janela.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            janela.setContentPane(painel);
            janela.setMinimumSize(new Dimension(1000, 700));
            janela.setSize(1280, 780);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
    }
}
