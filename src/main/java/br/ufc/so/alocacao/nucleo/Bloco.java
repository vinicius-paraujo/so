package br.ufc.so.alocacao.nucleo;

public class Bloco {
    int inicio;
    int tamanho;
    boolean livre;
    // 0 nos buracos; 1, 2, 3... nos blocos alocados
    int id;

    Bloco(int inicio, int tamanho, boolean livre, int id) {
        this.inicio = inicio;
        this.tamanho = tamanho;
        this.livre = livre;
        this.id = id;
    }

    Bloco copia() {
        return new Bloco(inicio, tamanho, livre, id);
    }

    public int inicio() {
        return inicio;
    }

    public int tamanho() {
        return tamanho;
    }

    public boolean estaLivre() {
        return livre;
    }

    public int id() {
        return id;
    }
}
