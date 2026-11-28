package br.ufc.so.paginacao.entrada;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public final class LeitorArgumentos {

    public static final String USO =
            "Uso: pager --algo <fifo|lru|opt|clock|nru|lfu|mfu> --frames <N> --trace <arquivo> [--verbose]";

    private static final List<String> ALGORITMOS = List.of("fifo", "lru", "opt", "clock", "nru", "lfu", "mfu");

    private LeitorArgumentos() {
    }

    public static Argumentos le(String[] args) throws ErroDeEntrada {
        String algoritmo = null;
        Integer frames = null;
        Path trace = null;
        boolean verbose = false;

        for (int i = 0; i < args.length; i++) {
            String opcao = args[i];
            switch (opcao) {
                case "--algo" -> {
                    rejeitaRepetida(opcao, algoritmo != null);
                    algoritmo = leAlgoritmo(valorDe(args, ++i, opcao));
                }
                case "--frames" -> {
                    rejeitaRepetida(opcao, frames != null);
                    frames = leFrames(valorDe(args, ++i, opcao));
                }
                case "--trace" -> {
                    rejeitaRepetida(opcao, trace != null);
                    trace = Path.of(valorDe(args, ++i, opcao));
                }
                case "--verbose" -> {
                    rejeitaRepetida(opcao, verbose);
                    verbose = true;
                }
                default -> throw new ErroDeEntrada("opção desconhecida: " + opcao);
            }
        }

        if (algoritmo == null) {
            throw new ErroDeEntrada("falta a opção --algo");
        }
        if (frames == null) {
            throw new ErroDeEntrada("falta a opção --frames");
        }
        if (trace == null) {
            throw new ErroDeEntrada("falta a opção --trace");
        }
        return new Argumentos(algoritmo, frames, trace, verbose);
    }

    private static String valorDe(String[] args, int indice, String opcao) throws ErroDeEntrada {
        // "--algo --frames 3": a próxima opção não é tomada como valor
        if (indice >= args.length || args[indice].startsWith("--")) {
            throw new ErroDeEntrada("falta o valor de " + opcao);
        }
        return args[indice];
    }

    private static void rejeitaRepetida(String opcao, boolean jaInformada) throws ErroDeEntrada {
        if (jaInformada) {
            throw new ErroDeEntrada("opção repetida: " + opcao);
        }
    }

    private static String leAlgoritmo(String valor) throws ErroDeEntrada {
        String algoritmo = valor.toLowerCase(Locale.ROOT);
        if (!ALGORITMOS.contains(algoritmo)) {
            throw new ErroDeEntrada("algoritmo desconhecido: " + valor
                    + " (use " + String.join(", ", ALGORITMOS) + ")");
        }
        return algoritmo;
    }

    private static int leFrames(String valor) throws ErroDeEntrada {
        int frames;
        try {
            frames = Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            frames = 0;
        }
        if (frames < 1) {
            throw new ErroDeEntrada("--frames deve ser um inteiro maior ou igual a 1: " + valor);
        }
        return frames;
    }
}
