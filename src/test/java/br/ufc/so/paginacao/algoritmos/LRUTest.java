package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.Referencias;
import br.ufc.so.paginacao.nucleo.Resultado;
import br.ufc.so.paginacao.nucleo.Simulador;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LRUTest {

    @Test
    void removeOAcessoMaisAntigoENaoACargaMaisAntiga() {
        // A página 1 foi carregada primeiro, mas reacessada no passo 3; sai a 2 (FIFO tiraria a 1)
        Resultado resultado = Simulador.simula("lru", 2, Referencias.de("1", "2", "1", "3"));

        assertEquals(2, resultado.passos().get(3).paginaRemovida());
        assertEquals(List.of(1, 3), resultado.framesFinais());
    }

    @Test
    void conjuntoResidenteFinalDoEnunciado() {
        Resultado resultado = Simulador.simula("lru", 3, Referencias.de(
                "7", "0", "1", "2", "0", "3", "0", "4", "2", "3", "0", "3", "2", "1", "2", "0", "1", "7", "0", "1"));

        assertEquals("LRU", resultado.algoritmo());
        assertEquals(List.of(1, 0, 7), resultado.framesFinais());
    }
}
