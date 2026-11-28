package br.ufc.so.alocacao.nucleo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Memoria {
    private int tamanho;
    // Alocados e buracos juntos, ordenados por início, cobrindo [0, tamanho) sem lacunas nem sobreposição.
    private final List<Bloco> blocos = new ArrayList<>();
    // Começa em 1 e nunca diminui, para que ids não sejam reaproveitados.
    int proximoId = 1;
    // Endereço logo após o último bloco alocado.
    private int ponteiroNextFit;

    public Relato inicializa(int tamanho) {
        Relato relato = new Relato();
        if (tamanho <= 0) {
            relato.mensagemErro = "Erro: tamanho da memória deve ser maior que zero (recebido: " + tamanho + ")";
            return relato;
        }
        this.tamanho = tamanho;
        blocos.clear();
        blocos.add(new Bloco(0, tamanho, true, 0));
        proximoId = 1;
        ponteiroNextFit = 0;
        relato.sucesso = true;
        relato.blocoAfetado = blocos.get(0);
        return relato;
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

    // Cópia profunda, para a simulação visual guardar o estado de cada passo (Voltar e Reiniciar).
    public Memoria copia() {
        Memoria copia = new Memoria();
        copia.tamanho = tamanho;
        for (Bloco bloco : blocos) {
            copia.blocos.add(bloco.copia());
        }
        copia.proximoId = proximoId;
        copia.ponteiroNextFit = ponteiroNextFit;
        return copia;
    }

    // 0 antes do primeiro init.
    public int tamanho() {
        return tamanho;
    }

    // Blocos alocados e buracos, em ordem crescente de endereço.
    public List<Bloco> blocos() {
        return Collections.unmodifiableList(blocos);
    }

    public int ponteiroNextFit() {
        return ponteiroNextFit;
    }
}
