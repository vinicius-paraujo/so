package br.ufc.so.alocacao.visual;

import br.ufc.so.alocacao.comandos.Execucao;
import br.ufc.so.alocacao.comandos.InterpretadorComandos;
import br.ufc.so.alocacao.nucleo.Memoria;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Executa um roteiro um comando por vez. Antes de cada passo guarda uma cópia completa da memória
// (padrão Memento), para que Voltar e Reiniciar restaurem exatamente o estado anterior, com ids e
// ponteiro do Next Fit. Não contém regras de alocação: tudo passa pelo mesmo interpretador da CLI.
public class SimulacaoPassoAPasso {
    private final List<String> comandos;
    private final InterpretadorComandos interpretador = new InterpretadorComandos();
    // estados.get(i): memória depois de i passos; estados.get(0) é o estado anterior ao primeiro comando.
    private final List<Memoria> estados = new ArrayList<>();
    // execucoes.get(i): resultado do passo i + 1.
    private final List<Execucao> execucoes = new ArrayList<>();

    public SimulacaoPassoAPasso(List<String> linhasDoRoteiro) {
        comandos = passosDoRoteiro(linhasDoRoteiro);
        estados.add(interpretador.memoria().copia());
    }

    // Cada comando executável é um passo; linhas em branco, comentários, show e stats não contam.
    public static List<String> passosDoRoteiro(List<String> linhas) {
        List<String> passos = new ArrayList<>();
        for (String linha : linhas) {
            if (!InterpretadorComandos.ehIgnorada(linha) && !InterpretadorComandos.ehExibicao(linha)) {
                passos.add(linha.strip());
            }
        }
        return passos;
    }

    public List<String> comandos() {
        return comandos;
    }

    public int totalPassos() {
        return comandos.size();
    }

    // 0 antes do primeiro comando; totalPassos() depois do último.
    public int passoAtual() {
        return execucoes.size();
    }

    public boolean podeAvancar() {
        return passoAtual() < totalPassos();
    }

    public boolean podeVoltar() {
        return passoAtual() > 0;
    }

    public void avanca() {
        if (!podeAvancar()) {
            return;
        }
        execucoes.add(interpretador.executa(comandos.get(passoAtual())));
        estados.add(interpretador.memoria().copia());
    }

    public void volta() {
        if (!podeVoltar()) {
            return;
        }
        execucoes.remove(execucoes.size() - 1);
        estados.remove(estados.size() - 1);
        // Restaura uma cópia, para que o estado guardado continue intacto se o usuário avançar de novo.
        interpretador.restaura(estados.get(estados.size() - 1).copia());
    }

    public void reinicia() {
        vaiPara(0);
    }

    public void vaiPara(int passo) {
        int destino = Math.max(0, Math.min(passo, totalPassos()));
        while (passoAtual() > destino) {
            volta();
        }
        while (passoAtual() < destino) {
            avanca();
        }
    }

    public Memoria memoria() {
        return interpretador.memoria();
    }

    // Memória como estava antes do passo atual; null antes do primeiro passo.
    public Memoria memoriaAntesDoPasso() {
        return podeVoltar() ? estados.get(passoAtual() - 1) : null;
    }

    // Comando do passo atual; null antes do primeiro passo.
    public String comandoAtual() {
        return podeVoltar() ? comandos.get(passoAtual() - 1) : null;
    }

    public Execucao execucaoAtual() {
        return podeVoltar() ? execucoes.get(passoAtual() - 1) : null;
    }

    public boolean passoAtualFalhou() {
        Execucao execucao = execucaoAtual();
        return execucao != null && execucao.saida().startsWith("Erro");
    }

    // A marca do ponteiro só interessa quando o roteiro usa o Next Fit.
    public boolean usaNextFit() {
        for (String comando : comandos) {
            String[] palavras = comando.toLowerCase(Locale.ROOT).split("\\s+");
            if (palavras[0].equals("alloc") && palavras[palavras.length - 1].equals("next")) {
                return true;
            }
        }
        return false;
    }
}
