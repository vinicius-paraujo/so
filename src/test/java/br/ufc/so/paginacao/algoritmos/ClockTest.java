package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.Referencias;
import br.ufc.so.paginacao.nucleo.Resultado;
import br.ufc.so.paginacao.nucleo.Simulador;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClockTest {

    @Test
    void todosComRUmDaoUmaVoltaESaiAPaginaDoPonteiro() {
        // Passo 4: frames [1 2 3], todos com R = 1 e ponteiro no frame 0.
        // O ponteiro zera os três, volta ao frame 0 e a página 1 sai; o ponteiro vai para o frame 1.
        // Passo 5: a página 2 (frame 1) está com R = 0 e sai.
        Resultado resultado = Simulador.simula("clock", 3, Referencias.de("1", "2", "3", "4", "5"));

        assertEquals(1, resultado.passos().get(3).paginaRemovida());
        assertEquals(2, resultado.passos().get(4).paginaRemovida());
        assertEquals(List.of(4, 5, 3), resultado.framesFinais());
    }

    @Test
    void paginaReferenciadaGanhaSegundaChance() {
        // Depois do passo 4: frames [4 2 3], ponteiro no frame 1, R de 2 e 3 zerados.
        // Passo 5: acerto na 2 (R = 1). Passo 6: a 2 ganha a segunda chance e sai a 3.
        // O FIFO tiraria a 2, carregada antes da 3.
        Resultado resultado = Simulador.simula("clock", 3, Referencias.de("1", "2", "3", "4", "2", "5"));

        assertEquals(3, resultado.passos().get(5).paginaRemovida());
        assertEquals(List.of(4, 2, 5), resultado.framesFinais());
    }

    @Test
    void ponteiroNaoSeMoveEmAcertos() {
        // O acerto no passo 3 não move o ponteiro: na primeira evicção ele ainda está no frame 0
        // e, com todos os R = 1, a página 1 sai, embora tenha sido a mais recentemente usada.
        Resultado resultado = Simulador.simula("clock", 3, Referencias.de("1", "2", "1", "3", "4"));

        assertEquals(1, resultado.passos().get(4).paginaRemovida());
    }

    @Test
    void cadaSimulacaoComecaComOPonteiroNoFrame0() {
        Resultado primeira = Simulador.simula("clock", 2, Referencias.de("1", "2", "3"));
        Resultado segunda = Simulador.simula("clock", 2, Referencias.de("1", "2", "3"));

        assertEquals(primeira.framesFinais(), segunda.framesFinais());
        assertEquals(List.of(3, 2), segunda.framesFinais());
    }
}
