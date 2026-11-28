package br.ufc.so.paginacao;

import br.ufc.so.paginacao.entrada.ErroDeEntrada;
import br.ufc.so.paginacao.entrada.LeitorTrace;
import br.ufc.so.paginacao.nucleo.Resultado;
import br.ufc.so.paginacao.nucleo.Simulador;

import java.nio.file.Path;

// Executa a simulação sobre os traços do enunciado, lidos de traces/ como na linha de comando.
final class Traces {

    static final String SILBERSCHATZ = "silberschatz2001.trace";
    static final String BELADY = "belady.trace";
    static final String ESCRITAS = "escritas.trace";

    private Traces() {
    }

    static Resultado simula(String algoritmo, int frames, String trace) throws ErroDeEntrada {
        return Simulador.simula(algoritmo, frames, LeitorTrace.le(Path.of("traces", trace)));
    }

    // O alinhamento exato das colunas não é recuperável do PDF; compara-se o conteúdo.
    static String normalizaEspacos(String linha) {
        return linha.trim().replaceAll("\\s+", " ");
    }
}
