package br.ufc.so.alocacao.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.TransferHandler.TransferSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReceptorDeRoteiroTest {

    // Arquivos como o gerenciador de arquivos do Windows ou do macOS os entrega.
    static Transferable listaDeArquivos(Path... caminhos) {
        List<File> arquivos = new ArrayList<>();
        for (Path caminho : caminhos) {
            arquivos.add(caminho.toFile());
        }
        return new Transferable() {
            @Override
            public DataFlavor[] getTransferDataFlavors() {
                return new DataFlavor[] {DataFlavor.javaFileListFlavor};
            }

            @Override
            public boolean isDataFlavorSupported(DataFlavor sabor) {
                return DataFlavor.javaFileListFlavor.equals(sabor);
            }

            @Override
            public Object getTransferData(DataFlavor sabor) throws UnsupportedFlavorException {
                if (!isDataFlavorSupported(sabor)) {
                    throw new UnsupportedFlavorException(sabor);
                }
                return arquivos;
            }
        };
    }

    // Arquivos como os gerenciadores de arquivos do Linux os entregam: uma lista de URIs em texto.
    private static Transferable listaDeUris(String texto) throws ClassNotFoundException {
        DataFlavor uris = new DataFlavor("text/uri-list;class=java.lang.String");
        return new Transferable() {
            @Override
            public DataFlavor[] getTransferDataFlavors() {
                return new DataFlavor[] {uris};
            }

            @Override
            public boolean isDataFlavorSupported(DataFlavor sabor) {
                return uris.equals(sabor);
            }

            @Override
            public Object getTransferData(DataFlavor sabor) {
                return texto;
            }
        };
    }

    @ParameterizedTest
    @CsvSource({"exemplo.cmd, true", "EXEMPLO.CMD, true", "notas.txt, true", "mapa.png, false", "cmd, false"})
    void aceitaAsMesmasExtensoesDoSeletorDeArquivo(String nome, boolean roteiro) {
        assertEquals(roteiro, ReceptorDeRoteiro.ehRoteiro(Path.of("/tmp", nome)));
    }

    @Test
    void leAListaDeUrisDoLinux() throws Exception {
        Transferable soltos = listaDeUris("# arrastado do gerenciador\r\nfile:///home/aluno/meus%20roteiros/a.cmd\r\n"
                + "file:///home/aluno/b.txt\r\nhttps://exemplo.com/c.cmd\r\n");

        assertEquals(List.of(Path.of("/home/aluno/meus roteiros/a.cmd"), Path.of("/home/aluno/b.txt")),
                ReceptorDeRoteiro.arquivosDe(soltos));
    }

    @Test
    void carregaOPrimeiroRoteiroEntreOsArquivosSoltos() {
        List<Path> carregados = new ArrayList<>();
        ReceptorDeRoteiro receptor = new ReceptorDeRoteiro(carregados::add);
        Transferable soltos = listaDeArquivos(Path.of("/tmp/foto.png"), Path.of("/tmp/a.cmd"), Path.of("/tmp/b.cmd"));

        assertTrue(receptor.importData(new TransferSupport(new JPanel(), soltos)));
        assertEquals(List.of(Path.of("/tmp/a.cmd")), carregados);
    }

    @Test
    void recusaQuandoNenhumArquivoEhRoteiro() {
        List<Path> carregados = new ArrayList<>();
        ReceptorDeRoteiro receptor = new ReceptorDeRoteiro(carregados::add);

        assertFalse(receptor.importData(new TransferSupport(new JPanel(), listaDeArquivos(Path.of("/tmp/foto.png")))));
        assertTrue(carregados.isEmpty());
    }

    @Test
    void recusaTextoQueNaoEhArquivo() {
        ReceptorDeRoteiro receptor = new ReceptorDeRoteiro(caminho -> { });

        assertFalse(receptor.canImport(new TransferSupport(new JPanel(), new StringSelection("init 32"))));
    }
}
