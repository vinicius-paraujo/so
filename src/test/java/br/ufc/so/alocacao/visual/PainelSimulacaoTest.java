package br.ufc.so.alocacao.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.KeyEvent;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.TransferHandler.TransferSupport;
import javax.swing.text.JTextComponent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// A tela é montada sem janela (modo headless); os atalhos são disparados pelas mesmas ações do teclado.
class PainelSimulacaoTest {

    private static final List<String> ROTEIRO = List.of("init 32", "alloc 8 next", "alloc 8 next", "freeid 1");

    private static void naInterface(Runnable acao) throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(acao);
    }

    private static void tecla(PainelSimulacao painel, String atalho) {
        painel.getActionMap().get(atalho).actionPerformed(null);
    }

    @Test
    void atalhosAvancamVoltamEReiniciam() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            painel.carrega("teste.cmd", ROTEIRO);

            tecla(painel, "avancar");
            tecla(painel, "avancar");
            tecla(painel, "avancar");
            assertEquals(3, painel.simulacao().passoAtual());

            tecla(painel, "voltar");
            assertEquals(2, painel.simulacao().passoAtual());

            tecla(painel, "reiniciar");
            assertEquals(0, painel.simulacao().passoAtual());
        });
    }

    // Nenhum componente da tela (lista, tabela, rolagem, divisor) pode consumir as teclas dos atalhos antes da
    // janela; só o campo do intervalo, que precisa das setas para editar o texto.
    @Test
    void nenhumComponenteConsomeAsTeclasDosAtalhos() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            List<String> consumidas = new ArrayList<>();
            verificaTeclas(painel, consumidas);
            assertEquals(List.of(), consumidas);
        });
    }

    private static void verificaTeclas(Container conteiner, List<String> consumidas) {
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof JComponent componente && !(filho instanceof JTextComponent)) {
                for (int condicao : new int[] {JComponent.WHEN_FOCUSED, JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT}) {
                    for (int tecla : new int[] {KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_SPACE, KeyEvent.VK_HOME}) {
                        Object ligacao = componente.getInputMap(condicao).get(KeyStroke.getKeyStroke(tecla, 0));
                        if (ligacao != null && componente.getActionMap().get(ligacao) != null) {
                            consumidas.add(filho.getClass().getSimpleName() + " " + KeyEvent.getKeyText(tecla));
                        }
                    }
                }
            }
            if (filho instanceof Container filhoConteiner) {
                verificaTeclas(filhoConteiner, consumidas);
            }
        }
    }

    @Test
    void soAIdaParaOPassoSeguinteEhAnimada() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            painel.carrega("teste.cmd", ROTEIRO);
            assertFalse(painel.mapa().animando());

            tecla(painel, "avancar");
            assertFalse(painel.mapa().animando());
            tecla(painel, "avancar");
            assertTrue(painel.mapa().animando());

            tecla(painel, "voltar");
            assertFalse(painel.mapa().animando());
            tecla(painel, "reiniciar");
            assertFalse(painel.mapa().animando());
        });
    }

    // A animação é só desenho: Voltar logo depois de avançar devolve exatamente o estado anterior.
    @Test
    void voltarDuranteAAnimacaoRestauraOEstadoExato() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            painel.carrega("teste.cmd", ROTEIRO);
            painel.simulacao().vaiPara(2);
            String mapaNoPasso2 = painel.simulacao().memoria().mostraMapa();

            tecla(painel, "avancar");
            tecla(painel, "voltar");

            assertEquals(mapaNoPasso2, painel.simulacao().memoria().mostraMapa());
            assertEquals(8, painel.simulacao().memoria().ponteiroNextFit());
        });
    }

    @Test
    void animacoesPodemSerDesligadas() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            painel.carrega("teste.cmd", ROTEIRO);
            tecla(painel, "avancar");

            painel.defineAnimacoes(false);
            tecla(painel, "avancar");

            assertFalse(painel.mapa().animando());
        });
    }

    @Test
    void soltarUmArquivoNaJanelaCarregaORoteiro(@TempDir Path pasta) throws Exception {
        Path roteiro = pasta.resolve("solto.cmd");
        Files.writeString(roteiro, "# arrastado\ninit 16\nalloc 4 first\nshow\n");
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            painel.carrega("teste.cmd", ROTEIRO);
            tecla(painel, "avancar");

            boolean aceito = painel.getTransferHandler().importData(
                    new TransferSupport(painel, ReceptorDeRoteiroTest.listaDeArquivos(roteiro)));

            assertTrue(aceito);
            assertEquals(List.of("init 16", "alloc 4 first"), painel.simulacao().comandos());
            assertEquals(0, painel.simulacao().passoAtual());
        });
    }

    // Lista e tabela têm receptores próprios, que recusariam o arquivo; o campo do intervalo mantém o seu.
    @Test
    void listaETabelaTambemRecebemORoteiro() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();

            assertTrue(encontra(painel, JList.class).getTransferHandler() instanceof ReceptorDeRoteiro);
            assertTrue(encontra(painel, JTable.class).getTransferHandler() instanceof ReceptorDeRoteiro);
            assertFalse(encontra(painel, JTextField.class).getTransferHandler() instanceof ReceptorDeRoteiro);
        });
    }

    @Test
    void modoComparacaoAcompanhaOPassoDoRoteiro() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            painel.carrega("teste.cmd", ROTEIRO);
            tecla(painel, "avancar");

            painel.defineComparacao(true);
            assertEquals(1, painel.comparacao().colunas().get(3).simulacao().passoAtual());

            tecla(painel, "avancar");
            tecla(painel, "avancar");
            for (SimulacaoComparativa.Coluna coluna : painel.comparacao().colunas()) {
                assertEquals(3, coluna.simulacao().passoAtual());
            }
            assertTrue(painel.painelComparacao().mapas().get(0).animando());

            tecla(painel, "reiniciar");
            assertEquals(0, painel.comparacao().colunas().get(2).simulacao().passoAtual());

            painel.defineComparacao(false);
            assertEquals(null, painel.comparacao());
        });
    }

    @Test
    void carregarOutroRoteiroNoModoComparacaoRefazAsColunas() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            painel.carrega("teste.cmd", ROTEIRO);
            painel.defineComparacao(true);

            painel.carrega("outro.cmd", List.of("init 8", "alloc 2 first"));

            assertEquals(2, painel.comparacao().colunas().get(1).simulacao().totalPassos());
            assertEquals(0, painel.comparacao().colunas().get(1).simulacao().passoAtual());
        });
    }

    // A linha 0 da lista é o estado inicial; a linha i, o estado depois do passo i.
    @Test
    void clicarEmUmPassoDaListaLevaAteEle() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            painel.carrega("teste.cmd", ROTEIRO);
            JList<?> lista = encontra(painel, JList.class);

            lista.setSelectedIndex(3);
            assertEquals(3, painel.simulacao().passoAtual());

            lista.setSelectedIndex(1);
            assertEquals(1, painel.simulacao().passoAtual());
            assertEquals(32, painel.simulacao().memoria().tamanho());
        });
    }

    private static <T> T encontra(Container conteiner, Class<T> tipo) {
        for (Component filho : conteiner.getComponents()) {
            if (tipo.isInstance(filho)) {
                return tipo.cast(filho);
            }
            if (filho instanceof Container filhoConteiner) {
                T achado = encontra(filhoConteiner, tipo);
                if (achado != null) {
                    return achado;
                }
            }
        }
        return null;
    }

    @Test
    void avancarOuVoltarManualmentePausaAReproducao() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            painel.carrega("teste.cmd", ROTEIRO);

            tecla(painel, "reproduzir");
            assertTrue(painel.reproduzindo());
            tecla(painel, "avancar");
            assertFalse(painel.reproduzindo());

            tecla(painel, "reproduzir");
            tecla(painel, "voltar");
            assertFalse(painel.reproduzindo());

            tecla(painel, "reproduzir");
            tecla(painel, "reproduzir");
            assertFalse(painel.reproduzindo());
        });
    }

    @Test
    void reproduzirNoFimDoRoteiroNaoComeca() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            painel.carrega("teste.cmd", ROTEIRO);
            painel.simulacao().vaiPara(ROTEIRO.size());

            tecla(painel, "reproduzir");

            assertFalse(painel.reproduzindo());
        });
    }

    @Test
    void reproducaoAvancaSozinhaEParaNoFim() throws Exception {
        PainelSimulacao[] painel = new PainelSimulacao[1];
        naInterface(() -> {
            painel[0] = new PainelSimulacao();
            painel[0].carrega("teste.cmd", ROTEIRO);
            tecla(painel[0], "reproduzir");
        });

        long limite = System.currentTimeMillis() + 10_000;
        boolean[] terminou = new boolean[1];
        while (!terminou[0] && System.currentTimeMillis() < limite) {
            Thread.sleep(100);
            naInterface(() -> terminou[0] = !painel[0].reproduzindo());
        }

        naInterface(() -> {
            assertFalse(painel[0].reproduzindo());
            assertEquals(ROTEIRO.size(), painel[0].simulacao().passoAtual());
        });
    }

    @Test
    void carregarOutroRoteiroRecomecaDoInicio() throws Exception {
        naInterface(() -> {
            PainelSimulacao painel = new PainelSimulacao();
            painel.carrega("teste.cmd", ROTEIRO);
            tecla(painel, "avancar");

            painel.carrega("outro.cmd", List.of("init 8"));

            assertEquals(0, painel.simulacao().passoAtual());
            assertEquals(1, painel.simulacao().totalPassos());
        });
    }
}
