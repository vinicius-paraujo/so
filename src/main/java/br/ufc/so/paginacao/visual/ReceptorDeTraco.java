package br.ufc.so.paginacao.visual;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.TransferHandler;

// Recebe um arquivo arrastado para a janela e o abre como o seletor de arquivo faria.
@SuppressWarnings("serial")
public final class ReceptorDeTraco extends TransferHandler {

    // No Linux, os gerenciadores de arquivos costumam entregar só a lista de URIs, e não a lista de arquivos.
    private static final DataFlavor LISTA_DE_URIS = criaSabor("text/uri-list;class=java.lang.String");

    private final transient Consumer<Path> abre;

    public ReceptorDeTraco(Consumer<Path> abre) {
        this.abre = abre;
    }

    private static DataFlavor criaSabor(String tipo) {
        try {
            return new DataFlavor(tipo);
        } catch (ClassNotFoundException erro) {
            throw new IllegalStateException(erro);
        }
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

    @Override
    public boolean importData(TransferSupport suporte) {
        if (!canImport(suporte)) {
            return false;
        }
        Path escolhido = escolhe(arquivosDe(suporte.getTransferable()));
        if (escolhido == null) {
            return false;
        }
        abre.accept(escolhido);
        return true;
    }

    // Entre vários arquivos soltos, prefere o primeiro .trace; sem nenhum, o primeiro arquivo comum.
    // O conteúdo é validado ao abrir, como no seletor, que também aceita "Todos os arquivos".
    static Path escolhe(List<Path> arquivos) {
        Path primeiroComum = null;
        for (Path arquivo : arquivos) {
            if (!Files.isRegularFile(arquivo)) {
                continue;
            }
            if (arquivo.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".trace")) {
                return arquivo;
            }
            if (primeiroComum == null) {
                primeiroComum = arquivo;
            }
        }
        return primeiroComum;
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
                    // Comentários começam com '#'; só endereços de arquivos locais interessam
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
