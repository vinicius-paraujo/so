package br.ufc.so.alocacao.nucleo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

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
                    + livre() + ", maior buraco: " + maiorBuraco() + ")";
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

    // Sem alinhamento nem fragmentação interna: o usado de cada bloco é o seu tamanho.
    public int ocupado() {
        return tamanho - livre();
    }

    public int livre() {
        int livre = 0;
        for (Bloco buraco : buracos()) {
            livre += buraco.tamanho;
        }
        return livre;
    }

    // Número de blocos livres, que mede a fragmentação externa.
    public int quantidadeBuracos() {
        return buracos().size();
    }

    public int maiorBuraco() {
        int maior = 0;
        for (Bloco buraco : buracos()) {
            maior = Math.max(maior, buraco.tamanho);
        }
        return maior;
    }

    // Percentual de 0 a 100; 0 antes do primeiro init, para não dividir por zero.
    public double usoEfetivo() {
        return tamanho == 0 ? 0 : ocupado() * 100.0 / tamanho;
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

    // Os k primeiros blocos alocados ficam colados no início e os demais colados no fim, com um único
    // buraco entre eles. END é k = n, INIT é k = 0 e OPT escolhe o k que move menos bytes.
    public Relato desfragmenta(OpcaoDesfragmentacao opcao) {
        List<Bloco> alocados = new ArrayList<>();
        for (Bloco bloco : blocos) {
            if (!bloco.livre) {
                alocados.add(bloco);
            }
        }

        int k = switch (opcao) {
            case INIT -> 0;
            case END -> alocados.size();
            case OPT -> melhorK(alocados);
        };

        Relato relato = new Relato();
        int[] destinos = destinos(alocados, k);
        for (int i = 0; i < alocados.size(); i++) {
            Bloco bloco = alocados.get(i);
            if (bloco.inicio != destinos[i]) {
                bloco.inicio = destinos[i];
                // Guardado já na posição nova; a anterior está no estado antes do passo.
                relato.blocosMovidos.add(bloco.copia());
                relato.bytesMovidos += bloco.tamanho;
            }
        }

        int livre = livre();
        blocos.clear();
        blocos.addAll(alocados.subList(0, k));
        if (livre > 0) {
            int inicioDoBuraco = k == 0 ? 0 : destinos[k - 1] + alocados.get(k - 1).tamanho;
            blocos.add(new Bloco(inicioDoBuraco, livre, true, 0));
        }
        blocos.addAll(alocados.subList(k, alocados.size()));

        ponteiroNextFit = 0;
        relato.sucesso = true;
        return relato;
    }

    // Endereço final de cada bloco alocado quando os k primeiros vão para o início e os demais para o fim.
    private int[] destinos(List<Bloco> alocados, int k) {
        int[] destinos = new int[alocados.size()];
        int endereco = 0;
        for (int i = 0; i < k; i++) {
            destinos[i] = endereco;
            endereco += alocados.get(i).tamanho;
        }
        endereco = tamanho;
        for (int i = alocados.size() - 1; i >= k; i--) {
            endereco -= alocados.get(i).tamanho;
            destinos[i] = endereco;
        }
        return destinos;
    }

    // Custo de um k: soma dos tamanhos dos blocos cujo início muda. No empate, vale o maior k.
    private int melhorK(List<Bloco> alocados) {
        int melhorK = 0;
        int menorCusto = Integer.MAX_VALUE;
        for (int k = 0; k <= alocados.size(); k++) {
            int[] destinos = destinos(alocados, k);
            int custo = 0;
            for (int i = 0; i < alocados.size(); i++) {
                if (alocados.get(i).inicio != destinos[i]) {
                    custo += alocados.get(i).tamanho;
                }
            }
            if (custo <= menorCusto) {
                menorCusto = custo;
                melhorK = k;
            }
        }
        return melhorK;
    }

    // Saída do show: mapa, blocos ativos e estatísticas. O mapa tem um caractere por byte, nas duas linhas.
    public String mostraMapa() {
        StringBuilder uso = new StringBuilder();
        StringBuilder ids = new StringBuilder();
        List<String> ativos = new ArrayList<>();
        for (Bloco bloco : blocos) {
            char marcaUso = bloco.livre ? '.' : '#';
            char marcaId = bloco.livre ? '.' : caractereDoId(bloco.id);
            uso.append(String.valueOf(marcaUso).repeat(bloco.tamanho));
            ids.append(String.valueOf(marcaId).repeat(bloco.tamanho));
            if (!bloco.livre) {
                ativos.add("[id=" + bloco.id + "] @" + bloco.inicio + " +" + bloco.tamanho + "B (usado="
                        + bloco.tamanho + "B)");
            }
        }

        String traco = "-".repeat(tamanho + 2);
        return "Mapa de Memória (" + tamanho + " bytes)\n"
                + traco + "\n"
                + "[" + uso + "]\n"
                + "[" + ids + "]\n"
                + traco + "\n"
                + "Blocos ativos: " + (ativos.isEmpty() ? "nenhum" : String.join(" | ", ativos)) + "\n"
                + mostraEstatisticas();
    }

    // Saída do stats.
    public String mostraEstatisticas() {
        return "== Estatísticas ==\n"
                + "Tamanho total: " + tamanho + " bytes\n"
                + "Ocupado: " + ocupado() + " bytes | Livre: " + livre() + " bytes\n"
                + "Buracos (fragmentação externa): " + quantidadeBuracos() + "\n"
                + "Maior buraco livre: " + maiorBuraco() + " bytes\n"
                + "Uso efetivo: " + String.format(Locale.ROOT, "%.2f", usoEfetivo()) + "%\n";
    }

    // Cada byte do mapa tem um caractere só: ids de 1 a 9 aparecem como dígito, de 10 a 35 como letra
    // (A = 10 ... Z = 35) e, acima disso, como '*'. A linha de blocos ativos mostra o id por extenso.
    static char caractereDoId(int id) {
        if (id <= 9) {
            return (char) ('0' + id);
        }
        if (id <= 35) {
            return (char) ('A' + id - 10);
        }
        return '*';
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
