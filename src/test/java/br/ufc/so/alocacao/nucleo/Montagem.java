package br.ufc.so.alocacao.nucleo;

// Monta diretamente um estado da memória, bloco a bloco a partir do endereço 0, para testar uma
// operação isolada sem depender das outras.
final class Montagem {
    private final Memoria memoria = new Memoria();
    private int proximoInicio;

    Montagem(int tamanho) {
        memoria.inicializa(tamanho);
        memoria.blocos.clear();
    }

    Montagem alocado(int id, int tamanho) {
        memoria.blocos.add(new Bloco(proximoInicio, tamanho, false, id));
        memoria.proximoId = Math.max(memoria.proximoId, id + 1);
        proximoInicio += tamanho;
        return this;
    }

    Montagem buraco(int tamanho) {
        memoria.blocos.add(new Bloco(proximoInicio, tamanho, true, 0));
        proximoInicio += tamanho;
        return this;
    }

    Montagem ponteiro(int endereco) {
        memoria.ponteiroNextFit = endereco;
        return this;
    }

    Memoria memoria() {
        Invariantes.verifica(memoria);
        return memoria;
    }
}
