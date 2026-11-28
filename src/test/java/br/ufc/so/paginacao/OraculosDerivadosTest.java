package br.ufc.so.paginacao;

import br.ufc.so.paginacao.entrada.ErroDeEntrada;
import br.ufc.so.paginacao.nucleo.Resultado;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Valores que o enunciado não dá, calculados pela equipe aplicando as regras de simulação
// do enunciado. Uma divergência deve ser investigada nas regras antes de se mudar o código.
class OraculosDerivadosTest {

    @ParameterizedTest(name = "{0} com {1} frames: {2} faltas")
    @CsvSource({
            "clock, 3,  9", "clock, 4, 10",
            "nru,   3, 10", "nru,   4,  6",
            "lfu,   3, 10", "lfu,   4,  8",
            "mfu,   3,  9", "mfu,   4, 10",
    })
    void faltasBelady(String algoritmo, int frames, int faltas) throws ErroDeEntrada {
        Resultado resultado = Traces.simula(algoritmo, frames, Traces.BELADY);

        assertEquals(faltas, resultado.faltasDePagina());
        assertEquals(Math.max(0, faltas - frames), resultado.eviccoes());
    }

    @ParameterizedTest(name = "{0}: {1} faltas, {2} evicções, {3} escritas")
    @CsvSource({
            "opt, 6, 3, 3",
            "lfu, 8, 5, 2",
            "mfu, 6, 3, 3",
    })
    void escritasCom3Frames(String algoritmo, int faltas, int eviccoes, int escritas) throws ErroDeEntrada {
        Resultado resultado = Traces.simula(algoritmo, 3, Traces.ESCRITAS);

        assertEquals(faltas, resultado.faltasDePagina());
        assertEquals(eviccoes, resultado.eviccoes());
        assertEquals(escritas, resultado.escritasEmDisco());
    }
}
