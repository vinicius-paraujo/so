package br.ufc.so.paginacao.visual;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.Component;
import java.awt.Container;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.TransferHandler;
import javax.swing.TransferHandler.TransferSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReceptorDeTracoTest {

    private static final DataFlavor LISTA_DE_URIS = sabor("text/uri-list;class=java.lang.String");

    @TempDir
    Path pasta;

    private static DataFlavor sabor(String tipo) {
        try {
            return new DataFlavor(tipo);
        } catch (ClassNotFoundException erro) {
            throw new IllegalStateException(erro);
        }
    }

    // Arquivos como o gerenciador de arquivos os entrega: lista de arquivos (Windows/macOS) ou de URIs (Linux)
    private static Transferable listaDeArquivos(Path... arquivos) {
        List<File> lista = new ArrayList<>();
        for (Path arquivo : arquivos) {
            lista.add(arquivo.toFile());
        }
        return transferivel(DataFlavor.javaFileListFlavor, lista);
    }

    private static Transferable listaDeUris(String texto) {
        return transferivel(LISTA_DE_URIS, texto);
    }

    private static Transferable transferivel(DataFlavor sabor, Object dado) {
        return new Transferable() {
            @Override
            public DataFlavor[] getTransferDataFlavors() {
                return new DataFlavor[]{sabor};
            }

            @Override
            public boolean isDataFlavorSupported(DataFlavor outro) {
                return sabor.equals(outro);
            }

            @Override
            public Object getTransferData(DataFlavor outro) {
                return dado;
            }
        };
    }

    private Path arquivo(String nome, String conteudo) throws IOException {
        return Files.writeString(pasta.resolve(nome), conteudo);
    }

    @Test
    void preferePrimeiroTraceEntreVariosArquivos() throws IOException {
        Path notas = arquivo("notas.txt", "x");
        Path primeiro = arquivo("a.trace", "1\n");
        Path segundo = arquivo("b.TRACE", "2\n");

        assertEquals(primeiro, ReceptorDeTraco.escolhe(List.of(notas, primeiro, segundo)));
    }

    @Test
    void semTraceUsaOPrimeiroArquivoComum() throws IOException {
        Path referencias = arquivo("referencias.txt", "1\n");

        assertEquals(referencias, ReceptorDeTraco.escolhe(List.of(pasta, referencias)));
        assertNull(ReceptorDeTraco.escolhe(List.of(pasta, pasta.resolve("nao-existe.trace"))));
    }

    @Test
    void leListaDeArquivos() throws IOException {
        Path traco = arquivo("t.trace", "1\n");

        assertEquals(List.of(traco), ReceptorDeTraco.arquivosDe(listaDeArquivos(traco)));
    }

    @Test
    void leListaDeUrisIgnorandoComentariosEOutrosEnderecos() throws IOException {
        Path traco = arquivo("com espaço.trace", "1\n");
        String lista = "# comentário\r\n" + traco.toUri() + "\r\nhttps://exemplo.com/x.trace\r\n";

        assertEquals(List.of(traco), ReceptorDeTraco.arquivosDe(listaDeUris(lista)));
    }

    @Test
    void conteudoQueNaoEhArquivoNaoEhAceito() {
        ReceptorDeTraco receptor = new ReceptorDeTraco(caminho -> { });
        TransferSupport texto = new TransferSupport(new JPanel(), new StringSelection("7\n0\n"));

        assertFalse(receptor.canImport(texto));
        assertFalse(receptor.importData(texto));
        assertEquals(List.of(), ReceptorDeTraco.arquivosDe(listaDeUris("file:%%%invalido")));
    }

    @Test
    void soltarUmTraceNoPainelCarregaOArquivo() throws IOException {
        PainelSimulacao painel = new PainelSimulacao();
        Path traco = arquivo("soltura.trace", "1\n2\n3\n1\n");

        assertTrue(painel.getTransferHandler().importData(new TransferSupport(painel, listaDeArquivos(traco))));

        assertEquals(4, painel.simulacao().total());
    }

    @Test
    void soltarUmArquivoInvalidoAvisaEMantemOTracoAtual() throws Exception {
        PainelSimulacao painel = new PainelSimulacao();
        painel.carrega(Path.of("traces", "belady.trace"));
        SimulacaoPassoAPasso anterior = painel.simulacao();
        List<String> avisos = new ArrayList<>();
        painel.defineAvisoDeErro(avisos::add);
        Path ruim = arquivo("ruim.trace", "1\nX\n");

        painel.getTransferHandler().importData(new TransferSupport(painel, listaDeArquivos(ruim)));

        assertEquals(1, avisos.size());
        assertTrue(avisos.get(0).contains("ruim.trace:2"), avisos.get(0));
        assertSame(anterior, painel.simulacao());
    }

    @Test
    void todaParteDaJanelaQueAceitaSolturaUsaOMesmoReceptor() {
        PainelSimulacao painel = new PainelSimulacao();
        TransferHandler receptor = painel.getTransferHandler();

        assertTrue(receptor instanceof ReceptorDeTraco);
        for (JComponent componente : componentes(painel)) {
            if (componente.getTransferHandler() != null) {
                assertSame(receptor, componente.getTransferHandler(), componente.getClass().getName());
            }
        }
    }

    private static List<JComponent> componentes(Container conteiner) {
        List<JComponent> encontrados = new ArrayList<>();
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof JComponent componente) {
                encontrados.add(componente);
            }
            if (filho instanceof Container filhoConteiner) {
                encontrados.addAll(componentes(filhoConteiner));
            }
        }
        return encontrados;
    }
}
