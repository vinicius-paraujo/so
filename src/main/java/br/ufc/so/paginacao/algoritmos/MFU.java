package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Frame;

// Remove a página com o maior contador de acessos, supondo que a mais usada já cumpriu seu papel.
// Mesmo contador do LFU, reiniciado a cada carga.
public class MFU implements AlgoritmoSubstituicao {

    @Override
    public String nome() {
        return "MFU";
    }

    @Override
    public int escolheVitima(Frame[] frames, int instante) {
        return Escolha.maior(frames, Frame::contadorAcessos);
    }
}
