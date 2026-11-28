package br.ufc.so.alocacao.comandos;

import br.ufc.so.alocacao.nucleo.Algoritmo;
import br.ufc.so.alocacao.nucleo.Memoria;
import br.ufc.so.alocacao.nucleo.OpcaoDesfragmentacao;
import br.ufc.so.alocacao.nucleo.Relato;
import java.util.Locale;

// Transforma uma linha de comando em uma chamada ao núcleo. Usado pela CLI e pela simulação visual,
// para que as duas executem os roteiros exatamente da mesma forma.
public class InterpretadorComandos {
    private Memoria memoria = new Memoria();

    public Memoria memoria() {
        return memoria;
    }

    // Volta a um estado guardado antes (Voltar e Reiniciar da simulação visual).
    public void restaura(Memoria estado) {
        memoria = estado;
    }

    // Linhas em branco e comentários iniciados por '#' não são comandos.
    public static boolean ehIgnorada(String linha) {
        String texto = linha.strip();
        return texto.isEmpty() || texto.startsWith("#");
    }

    // show e stats só exibem o estado; a simulação visual os ignora, pois já mostra mapa e estatísticas.
    public static boolean ehExibicao(String linha) {
        String comando = palavras(linha)[0].toLowerCase(Locale.ROOT);
        return comando.equals("show") || comando.equals("stats");
    }

    public Execucao executa(String linha) {
        if (ehIgnorada(linha)) {
            return new Execucao("", null);
        }
        try {
            return interpreta(palavras(linha));
        } catch (ComandoInvalido erro) {
            return new Execucao(erro.getMessage(), null);
        }
    }

    private Execucao interpreta(String[] palavras) {
        String comando = palavras[0].toLowerCase(Locale.ROOT);
        if (!comando.equals("init") && ehComandoConhecido(comando) && memoria.tamanho() == 0) {
            throw new ComandoInvalido("Erro: a memória ainda não foi inicializada; use init <tamanho> primeiro");
        }

        switch (comando) {
            case "init" -> {
                exigeArgumentos(palavras, 1, "init <tamanho>");
                return deRelato(memoria.inicializa(inteiro(palavras[1])));
            }
            case "alloc" -> {
                exigeArgumentos(palavras, 2, "alloc <tamanho> <first|best|worst|next>");
                int tamanho = inteiro(palavras[1]);
                return deRelato(memoria.aloca(tamanho, algoritmo(palavras[2])));
            }
            case "freeid" -> {
                exigeArgumentos(palavras, 1, "freeid <id>");
                return deRelato(memoria.liberaPorId(inteiro(palavras[1])));
            }
            case "freeaddr" -> {
                exigeArgumentos(palavras, 1, "freeaddr <endereço>");
                return deRelato(memoria.liberaPorEndereco(inteiro(palavras[1])));
            }
            case "show" -> {
                exigeArgumentos(palavras, 0, "show");
                return new Execucao(memoria.mostraMapa(), null);
            }
            case "stats" -> {
                exigeArgumentos(palavras, 0, "stats");
                return new Execucao(memoria.mostraEstatisticas(), null);
            }
            case "defrag" -> {
                exigeArgumentos(palavras, 1, "defrag <init|end|opt>");
                Relato relato = memoria.desfragmenta(opcao(palavras[1]));
                String saida = "Blocos movidos: " + relato.blocosMovidos().size()
                        + " | Memória deslocada: " + relato.bytesMovidos() + " B";
                return new Execucao(saida, relato);
            }
            default -> throw new ComandoInvalido("Erro: comando desconhecido '" + palavras[0]
                    + "' (comandos: init, alloc, freeid, freeaddr, show, stats, defrag)");
        }
    }

    // Comandos bem-sucedidos não imprimem nada; só show, stats, defrag e erros têm saída.
    private static Execucao deRelato(Relato relato) {
        return new Execucao(relato.sucesso() ? "" : relato.mensagemErro(), relato);
    }

    private static boolean ehComandoConhecido(String comando) {
        return switch (comando) {
            case "init", "alloc", "freeid", "freeaddr", "show", "stats", "defrag" -> true;
            default -> false;
        };
    }

    private static void exigeArgumentos(String[] palavras, int quantidade, String uso) {
        if (palavras.length - 1 != quantidade) {
            throw new ComandoInvalido("Erro: uso: " + uso);
        }
    }

    private static int inteiro(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException erro) {
            throw new ComandoInvalido("Erro: '" + texto + "' não é um número inteiro");
        }
    }

    private static Algoritmo algoritmo(String texto) {
        return switch (texto.toLowerCase(Locale.ROOT)) {
            case "first" -> Algoritmo.FIRST_FIT;
            case "best" -> Algoritmo.BEST_FIT;
            case "worst" -> Algoritmo.WORST_FIT;
            case "next" -> Algoritmo.NEXT_FIT;
            default -> throw new ComandoInvalido(
                    "Erro: algoritmo desconhecido '" + texto + "' (use first, best, worst ou next)");
        };
    }

    private static OpcaoDesfragmentacao opcao(String texto) {
        return switch (texto.toLowerCase(Locale.ROOT)) {
            case "init" -> OpcaoDesfragmentacao.INIT;
            case "end" -> OpcaoDesfragmentacao.END;
            case "opt" -> OpcaoDesfragmentacao.OPT;
            default -> throw new ComandoInvalido(
                    "Erro: opção de defrag desconhecida '" + texto + "' (use init, end ou opt)");
        };
    }

    private static String[] palavras(String linha) {
        return linha.strip().split("\\s+");
    }

    // Erro na linha digitada (sintaxe ou argumentos), detectado antes de chegar ao núcleo.
    private static class ComandoInvalido extends RuntimeException {
        private static final long serialVersionUID = 1L;

        ComandoInvalido(String mensagem) {
            super(mensagem);
        }
    }
}
