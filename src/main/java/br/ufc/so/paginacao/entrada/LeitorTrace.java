package br.ufc.so.paginacao.entrada;

import br.ufc.so.paginacao.nucleo.Referencia;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public final class LeitorTrace {

    private LeitorTrace() {
    }

    public static List<Referencia> le(Path arquivo) throws IOException {
        throw new UnsupportedOperationException("Leitura do .trace ainda não implementada");
    }
}
