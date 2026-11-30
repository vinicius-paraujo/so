package br.ufc.so.alocacao.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalInt;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class IntervaloTest {

    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {"0,5; 500", "0.5; 500", "1; 1000", " 2,25 ; 2250", "0,001; 1", "3600; 3600000"})
    void aceitaSegundosComVirgulaOuPonto(String texto, int milissegundos) {
        assertEquals(OptionalInt.of(milissegundos), Intervalo.emMilissegundos(texto));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "0", "-1", "0,5s", "1,2,3", "NaN", "Infinity", "3601"})
    void recusaOQueNaoEhUmIntervaloValido(String texto) {
        assertTrue(Intervalo.emMilissegundos(texto).isEmpty());
    }
}
