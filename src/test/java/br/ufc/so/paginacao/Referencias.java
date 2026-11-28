package br.ufc.so.paginacao;

import br.ufc.so.paginacao.nucleo.Referencia;

import java.util.Arrays;
import java.util.List;

public final class Referencias {

    private Referencias() {
    }

    // "7", "1W": mesmo formato do .trace, para cadeias curtas escritas no próprio teste
    public static List<Referencia> de(String... linhas) {
        return Arrays.stream(linhas)
                .map(l -> new Referencia(Integer.parseInt(l.replace("W", "")), l.endsWith("W")))
                .toList();
    }
}
