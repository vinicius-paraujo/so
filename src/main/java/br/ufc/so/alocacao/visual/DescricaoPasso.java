package br.ufc.so.alocacao.visual;

import br.ufc.so.alocacao.comandos.Execucao;
import br.ufc.so.alocacao.nucleo.Bloco;
import br.ufc.so.alocacao.nucleo.Memoria;
import br.ufc.so.alocacao.nucleo.Relato;
import java.util.List;
import java.util.Locale;

// Explica em uma frase o que aconteceu no passo, a partir do relato do núcleo. Não refaz nenhuma busca:
// os buracos examinados e o escolhido vêm prontos do algoritmo.
public final class DescricaoPasso {

    private DescricaoPasso() {
    }

    // Texto vazio quando o passo é um erro de sintaxe ou de argumento, já exibido pela mensagem de erro.
    public static String descreve(String comando, Execucao execucao, Memoria antes, Memoria depois) {
        Relato relato = execucao.relato();
        if (relato == null) {
            return "";
        }
        String[] palavras = comando.strip().toLowerCase(Locale.ROOT).split("\\s+");
        return switch (palavras[0]) {
            case "init" -> relato.sucesso()
                    ? "Memória de " + depois.tamanho() + " bytes inicializada com um único buraco; "
                            + "ids e ponteiro do Next Fit reiniciados."
                    : "";
            case "alloc" -> descreveAlocacao(palavras[2], Integer.parseInt(palavras[1]), relato, antes);
            case "freeid", "freeaddr" -> relato.sucesso() ? descreveLiberacao(relato, depois) : "";
            case "defrag" -> descreveDesfragmentacao(palavras[1], relato);
            default -> "";
        };
    }

    private static String descreveAlocacao(String algoritmo, int tamanho, Relato relato, Memoria antes) {
        List<Bloco> examinados = relato.buracosExaminados();
        int n = examinados.size();
        if (!relato.sucesso()) {
            if (n == 0) {
                return nome(algoritmo) + " não encontrou nenhum buraco: a memória está cheia.";
            }
            return nome(algoritmo) + " examinou " + buracos(n) + "; nenhum comporta " + tamanho + " B.";
        }

        String escolhido = descreve(relato.buracoEscolhido());
        String busca = switch (algoritmo) {
            case "first" -> "First Fit examinou " + buracos(n) + " a partir do endereço 0 e escolheu " + escolhido
                    + ", o primeiro que comporta " + tamanho + " B.";
            case "best" -> "Best Fit examinou " + todos(n) + " e escolheu " + escolhido
                    + ", o menor que comporta " + tamanho + " B.";
            case "worst" -> "Worst Fit examinou " + todos(n) + " e escolheu " + escolhido + ", o maior.";
            default -> "Next Fit começou no ponteiro (@" + antes.ponteiroNextFit() + "), examinou " + buracos(n)
                    + (deuAVolta(examinados) ? ", voltou ao início da memória" : "")
                    + " e escolheu " + escolhido + ", o primeiro que comporta " + tamanho + " B.";
        };
        return busca + " Bloco " + descreve(relato.blocoAfetado()) + " alocado.";
    }

    private static String descreveLiberacao(Relato relato, Memoria depois) {
        Bloco liberado = relato.blocoAfetado();
        String texto = "Bloco " + descreve(liberado) + " liberado.";
        List<Bloco> unidos = relato.buracosUnidos();
        if (unidos.isEmpty()) {
            return texto;
        }
        String vizinhos = unidos.size() == 1
                ? "ao buraco vizinho " + descreve(unidos.get(0))
                : "aos buracos vizinhos " + descreve(unidos.get(0)) + " e " + descreve(unidos.get(1));
        return texto + " Unido " + vizinhos + ", formando o buraco " + descreve(buracoQueContem(depois, liberado.inicio()))
                + ".";
    }

    private static String descreveDesfragmentacao(String opcao, Relato relato) {
        String modo = switch (opcao) {
            case "init" -> "Defrag INIT (espaço livre no início)";
            case "end" -> "Defrag END (espaço livre no fim)";
            default -> "Defrag OPT (um buraco onde se move menos)";
        };
        int movidos = relato.blocosMovidos().size();
        String movimento = movidos == 0
                ? "nenhum bloco precisou ser movido"
                : (movidos == 1 ? "1 bloco movido" : movidos + " blocos movidos") + ", "
                        + relato.bytesMovidos() + " B deslocados";
        return modo + ": " + movimento + "; o ponteiro do Next Fit voltou para @0.";
    }

    // No Next Fit, examinar um buraco de endereço menor que o anterior significa que a busca deu a volta.
    private static boolean deuAVolta(List<Bloco> examinados) {
        for (int i = 1; i < examinados.size(); i++) {
            if (examinados.get(i).inicio() < examinados.get(i - 1).inicio()) {
                return true;
            }
        }
        return false;
    }

    private static Bloco buracoQueContem(Memoria memoria, int endereco) {
        for (Bloco bloco : memoria.blocos()) {
            if (bloco.inicio() <= endereco && endereco < bloco.inicio() + bloco.tamanho()) {
                return bloco;
            }
        }
        throw new IllegalStateException("endereço fora da memória: " + endereco);
    }

    private static String nome(String algoritmo) {
        return switch (algoritmo) {
            case "first" -> "First Fit";
            case "best" -> "Best Fit";
            case "worst" -> "Worst Fit";
            default -> "Next Fit";
        };
    }

    private static String buracos(int n) {
        return n == 1 ? "1 buraco" : n + " buracos";
    }

    private static String todos(int n) {
        return n == 1 ? "o único buraco" : "todos os " + n + " buracos";
    }

    static String descreve(Bloco bloco) {
        String posicao = "@" + bloco.inicio() + " +" + bloco.tamanho() + "B";
        return bloco.estaLivre() ? posicao : "id=" + bloco.id() + " " + posicao;
    }
}
