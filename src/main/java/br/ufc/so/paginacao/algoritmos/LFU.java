package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Frame;

// Remove a página com o menor contador de acessos. O contador conta só os acessos desde a carga:
// o frame o reinicia a cada página carregada, então uma página que volta não herda o histórico.
public class LFU implements AlgoritmoSubstituicao {

    @Override
    public String nome() {
        return "LFU";
    }

    @Override
    public int escolheVitima(Frame[] frames, int instante) {
        return Escolha.menor(frames, Frame::contadorAcessos);
    }
}
