package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Frame;

// Remove a página com o acesso mais antigo. Cada referência acessa uma única página,
// então dois frames nunca têm o mesmo último acesso.
public class LRU implements AlgoritmoSubstituicao {

    @Override
    public String nome() {
        return "LRU";
    }

    @Override
    public int escolheVitima(Frame[] frames, int instante) {
        return Escolha.menor(frames, Frame::ultimoAcesso);
    }
}
