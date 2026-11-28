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
        Relato relato = new Relato();
        if (tamanho <= 0) {
            relato.mensagemErro = "Erro: tamanho do bloco deve ser maior que zero (recebido: " + tamanho + ")";
            return relato;
        }

        Bloco buraco = switch (algoritmo) {
            case FIRST_FIT -> firstFit(tamanho, relato);
            case BEST_FIT -> bestFit(tamanho, relato);
            case WORST_FIT -> worstFit(tamanho, relato);
            case NEXT_FIT -> nextFit(tamanho, relato);
        };

        // Falha não consome id nem move o ponteiro.
        if (buraco == null) {
            relato.mensagemErro = "Erro: sem espaço contíguo para " + tamanho + " bytes (livre total: "
                    + livreTotal() + ", maior buraco: " + maiorBuraco() + ")";
            return relato;
        }

        relato.buracoEscolhido = buraco.copia();
        Bloco novo = ocupaInicioDoBuraco(buraco, tamanho);
        ponteiroNextFit = novo.inicio + novo.tamanho;
        relato.sucesso = true;
        relato.blocoAfetado = novo.copia();
        return relato;
    }

    // Primeiro buraco, em ordem crescente de endereço, em que o bloco caiba.
    private Bloco firstFit(int tamanho, Relato relato) {
        for (Bloco buraco : buracos()) {
            relato.buracosExaminados.add(buraco.copia());
            if (buraco.tamanho >= tamanho) {
                return buraco;
            }
        }
        return null;
    }

    // Menor buraco em que o bloco caiba; no empate, o de menor endereço (o primeiro encontrado).
    private Bloco bestFit(int tamanho, Relato relato) {
        Bloco escolhido = null;
        for (Bloco buraco : buracos()) {
            relato.buracosExaminados.add(buraco.copia());
            if (buraco.tamanho >= tamanho && (escolhido == null || buraco.tamanho < escolhido.tamanho)) {
                escolhido = buraco;
            }
        }
        return escolhido;
    }

    // Maior buraco; no empate, o de menor endereço. Se nem o maior comporta o bloco, a alocação falha.
    private Bloco worstFit(int tamanho, Relato relato) {
        Bloco maior = null;
        for (Bloco buraco : buracos()) {
            relato.buracosExaminados.add(buraco.copia());
            if (maior == null || buraco.tamanho > maior.tamanho) {
                maior = buraco;
            }
        }
        return maior != null && maior.tamanho >= tamanho ? maior : null;
    }

    // Começa no primeiro buraco cujo fim passa do ponteiro (o buraco que contém o ponteiro é examinado
    // inteiro), segue em ordem crescente e, ao chegar ao fim da memória, volta ao endereço 0 até esgotar
    // os buracos.
    private Bloco nextFit(int tamanho, Relato relato) {
        List<Bloco> buracos = buracos();
        int primeiro = 0;
        for (int i = 0; i < buracos.size(); i++) {
            Bloco buraco = buracos.get(i);
            if (buraco.inicio + buraco.tamanho > ponteiroNextFit) {
                primeiro = i;
                break;
            }
        }

        for (int passo = 0; passo < buracos.size(); passo++) {
            Bloco buraco = buracos.get((primeiro + passo) % buracos.size());
            relato.buracosExaminados.add(buraco.copia());
            if (buraco.tamanho >= tamanho) {
                return buraco;
            }
        }
        return null;
    }

    // O bloco fica no início do buraco; a sobra, se houver, continua livre logo depois dele.
    private Bloco ocupaInicioDoBuraco(Bloco buraco, int tamanho) {
        int indice = blocos.indexOf(buraco);
        Bloco novo = new Bloco(buraco.inicio, tamanho, false, proximoId);
        proximoId++;
        blocos.set(indice, novo);
        int sobra = buraco.tamanho - tamanho;
        if (sobra > 0) {
            blocos.add(indice + 1, new Bloco(buraco.inicio + tamanho, sobra, true, 0));
        }
        return novo;
    }

    private List<Bloco> buracos() {
        List<Bloco> buracos = new ArrayList<>();
        for (Bloco bloco : blocos) {
            if (bloco.livre) {
                buracos.add(bloco);
            }
        }
        return buracos;
    }

    private int livreTotal() {
        int livre = 0;
        for (Bloco buraco : buracos()) {
            livre += buraco.tamanho;
        }
        return livre;
    }

    private int maiorBuraco() {
        int maior = 0;
        for (Bloco buraco : buracos()) {
            maior = Math.max(maior, buraco.tamanho);
        }
        return maior;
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
