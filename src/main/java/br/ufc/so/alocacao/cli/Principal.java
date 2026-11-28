package br.ufc.so.alocacao.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Sem argumentos, abre a sessão interativa; com o caminho de um roteiro, executa o roteiro e termina.
public class Principal {

    public static void main(String[] args) throws IOException {
        int codigo = executa(args, System.in, System.out);
        if (codigo != 0) {
            System.exit(codigo);
        }
    }

    static int executa(String[] args, InputStream entrada, PrintStream saida) throws IOException {
        Cli cli = new Cli(saida);
        if (args.length == 0) {
            cli.executaInterativo(new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8)));
            return 0;
        }
        if (args.length > 1) {
            saida.println("Uso: simulador-alocacao [roteiro.cmd]");
            return 2;
        }

        List<String> linhas;
        try {
            linhas = Files.readAllLines(Path.of(args[0]), StandardCharsets.UTF_8);
        } catch (IOException erro) {
            saida.println("Erro: não foi possível ler o roteiro '" + args[0] + "'");
            return 1;
        }
        cli.executaRoteiro(linhas);
        return 0;
    }
}
