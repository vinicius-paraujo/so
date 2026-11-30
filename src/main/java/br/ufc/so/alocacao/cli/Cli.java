package br.ufc.so.alocacao.cli;

import br.ufc.so.alocacao.comandos.Execucao;
import br.ufc.so.alocacao.comandos.InterpretadorComandos;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;

// Simulador de linha de comando: lê comandos do teclado ou de um roteiro e imprime as saídas.
public class Cli {
    private final InterpretadorComandos interpretador = new InterpretadorComandos();
    private final PrintStream saida;

    public Cli(PrintStream saida) {
        this.saida = saida;
    }

    // Lê até o fim da entrada (Ctrl+D no terminal), mostrando o prompt antes de cada comando.
    public void executaInterativo(BufferedReader entrada) throws IOException {
        while (true) {
            saida.print("> ");
            saida.flush();
            String linha = entrada.readLine();
            if (linha == null) {
                saida.println();
                return;
            }
            imprime(interpretador.executa(linha));
        }
    }

    // Cada comando é ecoado com o prompt, para a saída ficar igual a uma sessão digitada.
    public void executaRoteiro(List<String> linhas) {
        for (String linha : linhas) {
            if (InterpretadorComandos.ehIgnorada(linha)) {
                continue;
            }
            saida.println("> " + linha.strip());
            imprime(interpretador.executa(linha));
        }
    }

    private void imprime(Execucao execucao) {
        String texto = execucao.saida();
        if (texto.isEmpty()) {
            return;
        }
        if (texto.endsWith("\n")) {
            saida.print(texto);
        } else {
            saida.println(texto);
        }
    }
}
