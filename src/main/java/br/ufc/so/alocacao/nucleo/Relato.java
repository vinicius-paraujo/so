package br.ufc.so.alocacao.nucleo;

import java.util.ArrayList;
import java.util.List;

// O que aconteceu em uma operação do núcleo; a simulação visual usa para destacar as mudanças do passo.
public class Relato {
    boolean sucesso;
    String mensagemErro;
    Bloco blocoAfetado;
    final List<Bloco> buracosExaminados = new ArrayList<>();
    Bloco buracoEscolhido;
    final List<Bloco> buracosUnidos = new ArrayList<>();
    final List<Bloco> blocosMovidos = new ArrayList<>();
    int bytesMovidos;

    public boolean sucesso() {
        return sucesso;
    }

    public String mensagemErro() {
        return mensagemErro;
    }

    public Bloco blocoAfetado() {
        return blocoAfetado;
    }

    public List<Bloco> buracosExaminados() {
        return buracosExaminados;
    }

    public Bloco buracoEscolhido() {
        return buracoEscolhido;
    }

    public List<Bloco> buracosUnidos() {
        return buracosUnidos;
    }

    public List<Bloco> blocosMovidos() {
        return blocosMovidos;
    }

    public int bytesMovidos() {
        return bytesMovidos;
    }
}
