package br.ufc.so.alocacao.nucleo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Memoria {
    private int tamanho;
    // Alocados e buracos juntos, ordenados por início, cobrindo [0, tamanho) sem lacunas nem sobreposição.
    final List<Bloco> blocos = new ArrayList<>();
    // Começa em 1 e nunca diminui, para que ids não sejam reaproveitados.
    int proximoId = 1;
    // Endereço logo após o último bloco alocado.
    int ponteiroNextFit;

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
        for (Bloco bloco : blocos) {
            if (!bloco.livre && bloco.id == id) {
                return libera(bloco);
            }
        }
        Relato relato = new Relato();
        relato.mensagemErro = "Erro: não existe bloco alocado com id " + id;
        return relato;
    }

    public Relato liberaPorEndereco(int endereco) {
        for (Bloco bloco : blocos) {
            if (!bloco.livre && bloco.inicio == endereco) {
                return libera(bloco);
            }
        }
        Relato relato = new Relato();
        relato.mensagemErro = "Erro: o endereço " + endereco + " não é o início de um bloco alocado";
        return relato;
    }

    // Marca o bloco como livre e o une aos vizinhos livres (coalescência), para nunca haver dois buracos
    // adjacentes. O ponteiro do Next Fit não muda.
    private Relato libera(Bloco bloco) {
        Relato relato = new Relato();
        relato.blocoAfetado = bloco.copia();
        bloco.livre = true;
        bloco.id = 0;

        int indice = blocos.indexOf(bloco);
        Bloco anterior = indice > 0 ? blocos.get(indice - 1) : null;
        Bloco posterior = indice < blocos.size() - 1 ? blocos.get(indice + 1) : null;

        if (anterior != null && anterior.livre) {
            relato.buracosUnidos.add(anterior.copia());
        }
        if (posterior != null && posterior.livre) {
            relato.buracosUnidos.add(posterior.copia());
            bloco.tamanho += posterior.tamanho;
            blocos.remove(posterior);
        }
        if (anterior != null && anterior.livre) {
            anterior.tamanho += bloco.tamanho;
            blocos.remove(bloco);
        }

        relato.sucesso = true;
        return relato;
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
