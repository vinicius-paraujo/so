package br.ufc.so.paginacao.nucleo;

import br.ufc.so.paginacao.algoritmos.AlgoritmoSubstituicao;
import br.ufc.so.paginacao.algoritmos.Algoritmos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class Simulador {

    private Simulador() {
    }

    // algoritmo: valor de --algo (fifo, lru, opt, clock, nru, lfu, mfu)
    public static Resultado simula(String algoritmo, int numeroFrames, List<Referencia> referencias) {
        return simula(Algoritmos.cria(algoritmo, referencias), numeroFrames, referencias);
    }

    // Laço comum a todos os algoritmos: acerto, falta, evicção e métricas.
    public static Resultado simula(AlgoritmoSubstituicao algoritmo, int numeroFrames,
                                   List<Referencia> referencias) {
        if (numeroFrames < 1) {
            throw new IllegalArgumentException("numeroFrames deve ser maior ou igual a 1: " + numeroFrames);
        }
        Frame[] frames = new Frame[numeroFrames];
        for (int i = 0; i < numeroFrames; i++) {
            frames[i] = new Frame();
        }

        int faltas = 0;
        int eviccoes = 0;
        int escritas = 0;
        List<Passo> passos = new ArrayList<>(referencias.size());

        for (int instante = 1; instante <= referencias.size(); instante++) {
            Referencia referencia = referencias.get(instante - 1);
            List<EstadoFrame> antes = estados(frames);
            Integer ponteiroAntes = algoritmo.ponteiro();
            int indice = procura(frames, referencia.pagina());
            boolean acerto = indice >= 0;
            Integer removida = null;
            boolean escreveuEmDisco = false;

            if (acerto) {
                frames[indice].registraAcesso(instante, referencia.escrita());
            } else {
                faltas++;
                indice = menorFrameLivre(frames);
                if (indice < 0) {
                    indice = algoritmo.escolheVitima(frames, instante);
                    removida = frames[indice].pagina();
                    eviccoes++;
                    // Página modificada precisa ser gravada em disco antes de sair da memória
                    if (frames[indice].bitM()) {
                        escritas++;
                        escreveuEmDisco = true;
                    }
                }
                frames[indice].carrega(referencia.pagina(), instante, referencia.escrita());
            }
            algoritmo.aposReferencia(frames, instante);

            passos.add(new Passo(instante, referencia, acerto, indice, antes, estados(frames), removida,
                    escreveuEmDisco, ponteiroAntes, algoritmo.ponteiro()));
        }

        return new Resultado(algoritmo.nome(), numeroFrames, referencias.size(), faltas, eviccoes, escritas,
                paginas(frames), Collections.unmodifiableList(passos));
    }

    private static int procura(Frame[] frames, int pagina) {
        for (int i = 0; i < frames.length; i++) {
            if (!frames[i].vazio() && frames[i].pagina() == pagina) {
                return i;
            }
        }
        return -1;
    }

    private static int menorFrameLivre(Frame[] frames) {
        for (int i = 0; i < frames.length; i++) {
            if (frames[i].vazio()) {
                return i;
            }
        }
        return -1;
    }

    private static List<EstadoFrame> estados(Frame[] frames) {
        List<EstadoFrame> estados = new ArrayList<>(frames.length);
        for (Frame frame : frames) {
            estados.add(EstadoFrame.de(frame));
        }
        return Collections.unmodifiableList(estados);
    }

    // Página de cada frame, null nos vazios.
    private static List<Integer> paginas(Frame[] frames) {
        Integer[] paginas = new Integer[frames.length];
        for (int i = 0; i < frames.length; i++) {
            paginas[i] = frames[i].pagina();
        }
        return Collections.unmodifiableList(Arrays.asList(paginas));
    }
}
