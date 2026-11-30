package br.ufc.so.alocacao.visual;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.TransferHandler;

// Recebe um arquivo de roteiro arrastado para a janela e o carrega como o seletor de arquivo faria.
@SuppressWarnings("serial")
public final class ReceptorDeRoteiro extends TransferHandler {
    // No Linux, os gerenciadores de arquivos costumam entregar só a lista de URIs, e não a lista de arquivos.
    private static final DataFlavor LISTA_DE_URIS = criaSabor("text/uri-list;class=java.lang.String");

    private final transient Consumer<Path> carrega;

    public ReceptorDeRoteiro(Consumer<Path> carrega) {
        this.carrega = carrega;
    }

    private static DataFlavor criaSabor(String tipo) {
        try {
            return new DataFlavor(tipo);
        } catch (ClassNotFoundException erro) {
            throw new IllegalStateException(erro);
        }
    }

    // Mesmas extensões aceitas pelo seletor de arquivo.
    static boolean ehRoteiro(Path caminho) {
        String nome = caminho.getFileName().toString().toLowerCase(Locale.ROOT);
        return nome.endsWith(".cmd") || nome.endsWith(".txt");
    }

    @Override
    public boolean canImport(TransferSupport suporte) {
        boolean temArquivos = suporte.isDataFlavorSupported(DataFlavor.javaFileListFlavor)
                || suporte.isDataFlavorSupported(LISTA_DE_URIS);
        if (temArquivos && suporte.isDrop() && (suporte.getSourceDropActions() & COPY) != 0) {
            suporte.setDropAction(COPY);
        }
        return temArquivos;
    }

    // Carrega o primeiro roteiro entre os arquivos soltos; recusa a soltura se nenhum for roteiro.
    @Override
    public boolean importData(TransferSupport suporte) {
        if (!canImport(suporte)) {
            return false;
        }
        for (Path arquivo : arquivosDe(suporte.getTransferable())) {
            if (ehRoteiro(arquivo)) {
                carrega.accept(arquivo);
                return true;
            }
        }
        return false;
    }

    static List<Path> arquivosDe(Transferable transferivel) {
        List<Path> arquivos = new ArrayList<>();
        try {
            if (transferivel.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                for (Object arquivo : (List<?>) transferivel.getTransferData(DataFlavor.javaFileListFlavor)) {
                    arquivos.add(((File) arquivo).toPath());
                }
            } else if (transferivel.isDataFlavorSupported(LISTA_DE_URIS)) {
                String lista = (String) transferivel.getTransferData(LISTA_DE_URIS);
                for (String linha : lista.split("\r?\n")) {
                    // Comentários começam com '#'; só endereços de arquivos locais interessam.
                    if (linha.startsWith("file:")) {
                        arquivos.add(Path.of(URI.create(linha.strip())));
                    }
                }
            }
        } catch (UnsupportedFlavorException | IOException | IllegalArgumentException erro) {
            return List.of();
        }
        return arquivos;
    }
}
