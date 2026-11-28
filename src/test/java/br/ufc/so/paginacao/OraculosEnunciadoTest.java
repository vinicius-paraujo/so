package br.ufc.so.paginacao;

import br.ufc.so.paginacao.entrada.ErroDeEntrada;
import br.ufc.so.paginacao.nucleo.Resultado;
import br.ufc.so.paginacao.saida.FormatadorSaida;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Valores de referência dados explicitamente no enunciado.
class OraculosEnunciadoTest {

    @ParameterizedTest(name = "{0} com {1} frames: {2} faltas")
    @CsvSource({
            "fifo,  3, 15", "fifo,  4, 10",
            "lru,   3, 12", "lru,   4,  8",
            "opt,   3,  9", "opt,   4,  8",
            "clock, 3, 14", "clock, 4,  9",
            "nru,   3, 10", "nru,   4,  9",
            "lfu,   3, 13", "lfu,   4,  9",
            "mfu,   3, 15", "mfu,   4, 12",
    })
    void faltasSilberschatz(String algoritmo, int frames, int faltas) throws ErroDeEntrada {
        Resultado resultado = Traces.simula(algoritmo, frames, Traces.SILBERSCHATZ);

        assertEquals(20, resultado.referencias());
        assertEquals(faltas, resultado.faltasDePagina());
        // Só há evicção com todos os frames ocupados
        assertEquals(Math.max(0, faltas - frames), resultado.eviccoes());
        assertEquals(0, resultado.escritasEmDisco());
    }

    @ParameterizedTest(name = "{0} com {1} frames: {2} faltas")
    @CsvSource({
            "fifo, 3,  9", "fifo, 4, 10",
            "lru,  3, 10", "lru,  4,  8",
            "opt,  3,  7", "opt,  4,  6",
    })
    void faltasBelady(String algoritmo, int frames, int faltas) throws ErroDeEntrada {
        Resultado resultado = Traces.simula(algoritmo, frames, Traces.BELADY);

        assertEquals(12, resultado.referencias());
        assertEquals(faltas, resultado.faltasDePagina());
        assertEquals(Math.max(0, faltas - frames), resultado.eviccoes());
    }

    @ParameterizedTest(name = "{0}: {1} faltas, {2} evicções, {3} escritas")
    @CsvSource({
            "fifo,  6, 3, 3",
            "lru,   9, 6, 3",
            "clock, 8, 5, 3",
            "nru,   9, 6, 2",
    })
    void escritasCom3Frames(String algoritmo, int faltas, int eviccoes, int escritas) throws ErroDeEntrada {
        Resultado resultado = Traces.simula(algoritmo, 3, Traces.ESCRITAS);

        assertEquals(10, resultado.referencias());
        assertEquals(faltas, resultado.faltasDePagina());
        assertEquals(eviccoes, resultado.eviccoes());
        assertEquals(escritas, resultado.escritasEmDisco());
    }

    @Test
    void resumoLruCom3Frames() throws ErroDeEntrada {
        Resultado resultado = Traces.simula("lru", 3, Traces.SILBERSCHATZ);

        assertEquals(List.of(1, 0, 7), resultado.framesFinais());

        List<String> esperado = List.of(
                "Algoritmo: LRU",
                "Frames: 3",
                "Referências: 20",
                "Faltas de página: 12",
                "Taxa de faltas: 60.00%",
                "Evicções: 9",
                "Escritas em disco: 0",
                "Conjunto residente final:",
                "frame_ids: 0 1 2",
                "page_ids: 1 0 7");
        List<String> obtido = Arrays.stream(FormatadorSaida.resumo(resultado).split("\\R"))
                .map(Traces::normalizaEspacos)
                .toList();
        assertEquals(esperado, obtido);
    }

    @Test
    void verboseLruCom3FramesDezPrimeirosPassos() throws ErroDeEntrada {
        Resultado resultado = Traces.simula("lru", 3, Traces.SILBERSCHATZ);

        List<String> esperado = List.of(
                "1 ref=7 [7 . .] falta",
                "2 ref=0 [7 0 .] falta",
                "3 ref=1 [7 0 1] falta",
                "4 ref=2 [2 0 1] falta (remove 7)",
                "5 ref=0 [2 0 1] acerto",
                "6 ref=3 [2 0 3] falta (remove 1)",
                "7 ref=0 [2 0 3] acerto",
                "8 ref=4 [4 0 3] falta (remove 2)",
                "9 ref=2 [4 0 2] falta (remove 3)",
                "10 ref=3 [4 3 2] falta (remove 0)");
        List<String> linhas = FormatadorSaida.verbose(resultado);

        assertEquals(20, linhas.size());
        for (int i = 0; i < esperado.size(); i++) {
            String linha = Traces.normalizaEspacos(linhas.get(i));
            // A equipe acrescenta o tipo de acesso à página (ref=7R); fora isso, igual ao enunciado
            assertTrue(linha.matches(".*ref=\\d+R .*"), linha);
            assertEquals(esperado.get(i), linha.replaceFirst("ref=(\\d+)[RW]", "ref=$1"));
        }
    }
}
