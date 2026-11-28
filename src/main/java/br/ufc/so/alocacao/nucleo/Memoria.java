package br.ufc.so.alocacao.nucleo;

import java.util.List;

public class Memoria {

    public Relato inicializa(int tamanho) {
        throw new UnsupportedOperationException("init ainda não implementado");
    }

    public Relato aloca(int tamanho, Algoritmo algoritmo) {
        throw new UnsupportedOperationException("alloc ainda não implementado");
    }

    public Relato liberaPorId(int id) {
        throw new UnsupportedOperationException("freeid ainda não implementado");
    }

    public Relato liberaPorEndereco(int endereco) {
        throw new UnsupportedOperationException("freeaddr ainda não implementado");
    }

    public Relato desfragmenta(OpcaoDesfragmentacao opcao) {
        throw new UnsupportedOperationException("defrag ainda não implementado");
    }

    // Saída do show: mapa, blocos ativos e estatísticas.
    public String mostraMapa() {
        throw new UnsupportedOperationException("show ainda não implementado");
    }

    // Saída do stats.
    public String mostraEstatisticas() {
        throw new UnsupportedOperationException("stats ainda não implementado");
    }

    // Blocos alocados e buracos, em ordem crescente de endereço.
    public List<Bloco> blocos() {
        throw new UnsupportedOperationException("modelo da memória ainda não implementado");
    }

    public int ponteiroNextFit() {
        throw new UnsupportedOperationException("Next Fit ainda não implementado");
    }
}
