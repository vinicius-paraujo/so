package br.ufc.so.paginacao.saida;

import br.ufc.so.paginacao.nucleo.Resultado;

import java.util.List;

public final class FormatadorSaida {

    private FormatadorSaida() {
    }

    public static String resumo(Resultado resultado) {
        throw new UnsupportedOperationException("Resumo ainda não implementado");
    }

    // Uma linha por referência, na ordem do traço.
    public static List<String> verbose(Resultado resultado) {
        throw new UnsupportedOperationException("Verbose ainda não implementado");
    }
}
