package br.ufc.so.paginacao.visual;

import br.ufc.so.paginacao.entrada.Argumentos;
import br.ufc.so.paginacao.entrada.ErroDeEntrada;
import br.ufc.so.paginacao.entrada.LeitorArgumentos;

import java.awt.Dimension;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

// Abre a simulação visual. Aceita os mesmos argumentos da linha de comando (--algo, --frames, --trace)
// para já abrir com uma configuração; sem argumentos, abre o traço oficial com FIFO e 3 frames,
// se ele estiver em traces/, ou espera o usuário abrir um traço.
public final class PrincipalVisual {

    private static final Path TRACO_PADRAO = Path.of("traces", "silberschatz2001.trace");

    private PrincipalVisual() {
    }

    public static void main(String[] args) {
        // No Windows, o Java copia a janela para a tela pelo Direct3D, e alguns drivers de vídeo (AMD, por exemplo)
        // seguram essa cópia: a tela só se atualiza segundos depois, ou vários passos de uma vez. Pelo GDI a
        // cópia é imediata. Precisa vir antes de qualquer uso do AWT; nos outros sistemas a opção é ignorada.
        System.setProperty("sun.java2d.d3d", "false");
        Argumentos argumentos = null;
        if (args.length > 0) {
            try {
                argumentos = LeitorArgumentos.le(args);
            } catch (ErroDeEntrada erro) {
                System.err.println("Erro: " + erro.getMessage());
                System.err.println(LeitorArgumentos.USO.replace("pager", "pager-visual"));
                System.exit(2);
            }
        }
        Argumentos configuracao = argumentos;

        SwingUtilities.invokeLater(() -> {
            Tema.aplica();
            PainelSimulacao painel = new PainelSimulacao();
            Path traco = configuracao != null ? configuracao.trace() : TRACO_PADRAO;
            if (configuracao != null) {
                painel.defineAlgoritmo(configuracao.algoritmo());
                painel.defineFrames(configuracao.frames());
            }

            JFrame janela = new JFrame("Simulador de Paginação");
            janela.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            janela.setContentPane(painel);
            janela.setMinimumSize(new Dimension(1000, 640));
            janela.setSize(1320, 780);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
            painel.requestFocusInWindow();

            if (configuracao != null || Files.isRegularFile(TRACO_PADRAO)) {
                try {
                    painel.carrega(traco);
                } catch (ErroDeEntrada erro) {
                    JOptionPane.showMessageDialog(janela, erro.getMessage(), "Arquivo .trace inválido",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
