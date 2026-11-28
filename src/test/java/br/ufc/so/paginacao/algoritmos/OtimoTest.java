package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.Referencias;
import br.ufc.so.paginacao.nucleo.Resultado;
import br.ufc.so.paginacao.nucleo.Simulador;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OtimoTest {

    @Test
    void removeAPaginaComProximoAcessoMaisDistante() {
        // No passo 4, a página 1 volta no passo 6 e a 2 no passo 5: sai a 1
        Resultado resultado = Simulador.simula("opt", 2, Referencias.de("1", "2", "1", "3", "2", "1"));

        assertEquals(1, resultado.passos().get(3).paginaRemovida());
    }

    @Test
    void paginaSemAcessoFuturoTemPrioridade() {
        // No passo 3, a página 2 nunca mais é acessada e sai, embora a 1 tenha sido carregada antes
        Resultado resultado = Simulador.simula("opt", 2, Referencias.de("1", "2", "3", "1"));

        assertEquals(2, resultado.passos().get(2).paginaRemovida());
        assertEquals(List.of(1, 3), resultado.framesFinais());
    }

    @Test
    void variasSemAcessoFuturoDesempataPelaCargaMaisAntiga() {
        // Passo 3: sai a 1 (sem acesso futuro); frames [3, 2], com a 2 carregada antes da 3.
        // Passo 5: nem 3 nem 2 voltam; sai a 2, que está no frame 1, e não a do frame 0
        Resultado resultado = Simulador.simula("opt", 2, Referencias.de("1", "2", "3", "2", "4"));

        assertEquals(1, resultado.passos().get(2).paginaRemovida());
        assertEquals(2, resultado.passos().get(4).paginaRemovida());
        assertEquals(List.of(3, 4), resultado.framesFinais());
    }

    @Test
    void aReferenciaSeguinteJaContaComoAcessoFuturo() {
        // No passo 3, a busca começa no passo 4: a 1 volta logo no passo 4 e a 2 no passo 5, então sai a 2
        Resultado resultado = Simulador.simula("opt", 2, Referencias.de("1", "2", "3", "1", "2"));

        assertEquals(2, resultado.passos().get(2).paginaRemovida());
    }
}
