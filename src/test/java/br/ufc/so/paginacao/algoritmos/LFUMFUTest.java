package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.Referencias;
import br.ufc.so.paginacao.nucleo.Resultado;
import br.ufc.so.paginacao.nucleo.Simulador;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LFUMFUTest {

    @Test
    void lfuRemoveOMenorContador() {
        // Passo 4: 1 tem 2 acessos e 2 tem 1; sai a 2 (o FIFO tiraria a 1)
        Resultado resultado = Simulador.simula("lfu", 2, Referencias.de("1", "1", "2", "3"));

        assertEquals(2, resultado.passos().get(3).paginaRemovida());
        assertEquals(List.of(1, 3), resultado.framesFinais());
    }

    @Test
    void mfuRemoveOMaiorContador() {
        // Passo 4: 2 tem 2 acessos e 1 tem 1; sai a 2 (o FIFO tiraria a 1)
        Resultado resultado = Simulador.simula("mfu", 2, Referencias.de("1", "2", "2", "3"));

        assertEquals(2, resultado.passos().get(3).paginaRemovida());
        assertEquals(List.of(1, 3), resultado.framesFinais());
    }

    @Test
    void empateDesempataPelaCargaMaisAntiga() {
        // Todos os contadores valem 1. Passo 3: sai a 1; frames [3 2].
        // Passo 4: sai a 2, carregada antes da 3, embora esteja no frame 1
        for (String algoritmo : List.of("lfu", "mfu")) {
            Resultado resultado = Simulador.simula(algoritmo, 2, Referencias.de("1", "2", "3", "4"));

            assertEquals(2, resultado.passos().get(3).paginaRemovida(), algoritmo);
            assertEquals(List.of(3, 4), resultado.framesFinais(), algoritmo);
        }
    }

    @Test
    void contadorVoltaAZeroNaEviccao() {
        // MFU, 2 frames. Passo 4: 1 (2 acessos) sai; frames [3 2].
        // Passo 5: 3 e 2 empatam com 1 acesso; sai a 2 e a 1 volta com contador 1, não 3.
        // Passo 6: 3 e 1 empatam com 1 acesso; sai a 3, carregada antes.
        // Se a 1 herdasse o histórico, teria o maior contador e sairia no passo 6.
        Resultado resultado = Simulador.simula("mfu", 2, Referencias.de("1", "1", "2", "3", "1", "4"));

        assertEquals(1, resultado.passos().get(3).paginaRemovida());
        assertEquals(2, resultado.passos().get(4).paginaRemovida());
        assertEquals(3, resultado.passos().get(5).paginaRemovida());
        assertEquals(List.of(4, 1), resultado.framesFinais());
    }
}
