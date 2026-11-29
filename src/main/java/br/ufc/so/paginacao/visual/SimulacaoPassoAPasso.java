package br.ufc.so.paginacao.visual;

import br.ufc.so.paginacao.nucleo.Passo;
import br.ufc.so.paginacao.nucleo.Resultado;

// Navegação sobre os passos já calculados pelo Simulador: a visual não simula, só escolhe qual passo
// mostrar. A posição vai de 0 (nenhuma referência processada) até o total de referências.
public final class SimulacaoPassoAPasso {

    private final Resultado resultado;
    private int posicao;

    public SimulacaoPassoAPasso(Resultado resultado) {
        this.resultado = resultado;
    }

    public Resultado resultado() {
        return resultado;
    }

    public int total() {
        return resultado.passos().size();
    }

    public int posicao() {
        return posicao;
    }

    public boolean noInicio() {
        return posicao == 0;
    }

    public boolean noFim() {
        return posicao == total();
    }

    public void avanca() {
        irPara(posicao + 1);
    }

    public void volta() {
        irPara(posicao - 1);
    }

    public void reinicia() {
        irPara(0);
    }

    public void vaiParaOFim() {
        irPara(total());
    }

    public void irPara(int novaPosicao) {
        posicao = Math.max(0, Math.min(total(), novaPosicao));
    }

    // Último passo processado, ou null antes da primeira referência.
    public Passo passoAtual() {
        return posicao == 0 ? null : resultado.passos().get(posicao - 1);
    }

    // Métricas parciais, contando só as referências já processadas.
    public int faltas() {
        int faltas = 0;
        for (int i = 0; i < posicao; i++) {
            if (!resultado.passos().get(i).acerto()) {
                faltas++;
            }
        }
        return faltas;
    }

    public int eviccoes() {
        int eviccoes = 0;
        for (int i = 0; i < posicao; i++) {
            if (resultado.passos().get(i).paginaRemovida() != null) {
                eviccoes++;
            }
        }
        return eviccoes;
    }

    public int escritasEmDisco() {
        int escritas = 0;
        for (int i = 0; i < posicao; i++) {
            if (resultado.passos().get(i).escreveuEmDisco()) {
                escritas++;
            }
        }
        return escritas;
    }

    public double taxaDeFaltas() {
        return posicao == 0 ? 0.0 : 100.0 * faltas() / posicao;
    }
}
