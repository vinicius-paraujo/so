package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Frame;
import br.ufc.so.paginacao.nucleo.Referencia;

import java.util.List;

// Remove a página cujo próximo acesso está mais distante. Só é possível na simulação,
// porque consulta as referências futuras do traço.
public class Otimo implements AlgoritmoSubstituicao {

    // Páginas que nunca mais serão acessadas têm prioridade: o "próximo acesso" delas é o maior possível,
    // e entre várias delas vale o desempate pela carga mais antiga.
    public static final int SEM_ACESSO_FUTURO = Integer.MAX_VALUE;

    private final List<Referencia> referencias;

    public Otimo(List<Referencia> referencias) {
        this.referencias = referencias;
    }

    @Override
    public String nome() {
        return "OPT";
    }

    @Override
    public int escolheVitima(Frame[] frames, int instante) {
        return Escolha.maior(frames, frame -> proximoAcesso(referencias, frame.pagina(), instante));
    }

    // Número da próxima referência à página depois do instante atual.
    public static int proximoAcesso(List<Referencia> referencias, int pagina, int instante) {
        // A referência de número n está na posição n - 1; a busca começa na referência instante + 1
        for (int posicao = instante; posicao < referencias.size(); posicao++) {
            if (referencias.get(posicao).pagina() == pagina) {
                return posicao + 1;
            }
        }
        return SEM_ACESSO_FUTURO;
    }
}
