package br.ufc.so.alocacao.visual;

import br.ufc.so.alocacao.comandos.InterpretadorComandos;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// O mesmo roteiro executado quatro vezes, uma por algoritmo: em cada cópia, todo alloc usa o algoritmo
// da coluna, qualquer que seja o escrito no roteiro. As quatro avançam e voltam juntas.
public class SimulacaoComparativa {

    public record Coluna(String nome, SimulacaoPassoAPasso simulacao) {
    }

    private static final String[][] ALGORITMOS = {
        {"First Fit", "first"}, {"Best Fit", "best"}, {"Worst Fit", "worst"}, {"Next Fit", "next"},
    };

    private final List<Coluna> colunas = new ArrayList<>();

    public SimulacaoComparativa(List<String> linhasDoRoteiro) {
        for (String[] algoritmo : ALGORITMOS) {
            colunas.add(new Coluna(algoritmo[0], new SimulacaoPassoAPasso(comAlgoritmo(linhasDoRoteiro, algoritmo[1]))));
        }
    }

    // Troca o algoritmo de cada "alloc <tamanho> <algoritmo>"; as demais linhas ficam como estão, inclusive
    // allocs mal escritos, para que deem o mesmo erro nas quatro colunas.
    static List<String> comAlgoritmo(List<String> linhas, String algoritmo) {
        List<String> resultado = new ArrayList<>();
        for (String linha : linhas) {
            String[] palavras = linha.strip().split("\\s+");
            boolean ehAlloc = !InterpretadorComandos.ehIgnorada(linha) && palavras.length == 3
                    && palavras[0].toLowerCase(Locale.ROOT).equals("alloc");
            resultado.add(ehAlloc ? palavras[0] + " " + palavras[1] + " " + algoritmo : linha);
        }
        return resultado;
    }

    public List<Coluna> colunas() {
        return colunas;
    }

    public void vaiPara(int passo) {
        for (Coluna coluna : colunas) {
            coluna.simulacao().vaiPara(passo);
        }
    }
}
