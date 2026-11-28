package br.ufc.so.paginacao;

import br.ufc.so.paginacao.entrada.Argumentos;
import br.ufc.so.paginacao.entrada.ErroDeEntrada;
import br.ufc.so.paginacao.entrada.LeitorArgumentos;
import br.ufc.so.paginacao.entrada.LeitorTrace;
import br.ufc.so.paginacao.nucleo.Referencia;
import br.ufc.so.paginacao.nucleo.Resultado;
import br.ufc.so.paginacao.nucleo.Simulador;
import br.ufc.so.paginacao.saida.FormatadorSaida;

import java.io.PrintStream;
import java.util.List;

public final class Principal {

    static final int SAIDA_ERRO = 2;

    private Principal() {
    }

    public static void main(String[] args) {
        System.exit(executa(args, System.out, System.err));
    }

    // Separado do main para que os testes verifiquem o código de saída sem encerrar a JVM.
    static int executa(String[] args, PrintStream saida, PrintStream erro) {
        Argumentos argumentos;
        try {
            argumentos = LeitorArgumentos.le(args);
        } catch (ErroDeEntrada e) {
            erro.println("Erro: " + e.getMessage());
            erro.println(LeitorArgumentos.USO);
            return SAIDA_ERRO;
        }

        List<Referencia> referencias;
        try {
            referencias = LeitorTrace.le(argumentos.trace());
        } catch (ErroDeEntrada e) {
            erro.println("Erro: " + e.getMessage());
            return SAIDA_ERRO;
        }

        Resultado resultado = Simulador.simula(argumentos.algoritmo(), argumentos.frames(), referencias);
        if (argumentos.verbose()) {
            FormatadorSaida.verbose(resultado).forEach(saida::println);
        }
        saida.println(FormatadorSaida.resumo(resultado));
        return 0;
    }
}
