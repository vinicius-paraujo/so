package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.Referencias;
import br.ufc.so.paginacao.nucleo.Frame;
import br.ufc.so.paginacao.nucleo.Resultado;
import br.ufc.so.paginacao.nucleo.Simulador;
import org.junit.jupiter.api.Test;

import java.util.List;

import static br.ufc.so.paginacao.nucleo.FramesDeTeste.carregado;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NRUTest {

    @Test
    void classeEhDuasVezesRMaisM() {
        Frame leitura = carregado(1, 1, false);
        Frame escrita = carregado(2, 2, true);
        assertEquals(2, NRU.classe(leitura));
        assertEquals(3, NRU.classe(escrita));

        leitura.zeraBitR();
        escrita.zeraBitR();
        assertEquals(0, NRU.classe(leitura));
        assertEquals(1, NRU.classe(escrita));
    }

    @Test
    void zeraOBitRSoApos4a8aReferencias() {
        NRU nru = new NRU();

        Frame[] frames = {carregado(1, 1), carregado(2, 2)};
        for (int instante = 1; instante <= 3; instante++) {
            nru.aposReferencia(frames, instante);
            assertTrue(frames[0].bitR() && frames[1].bitR(), "instante " + instante);
        }
        nru.aposReferencia(frames, 4);
        assertFalse(frames[0].bitR() || frames[1].bitR());

        frames = new Frame[]{carregado(1, 5), carregado(2, 6)};
        for (int instante = 5; instante <= 7; instante++) {
            nru.aposReferencia(frames, instante);
            assertTrue(frames[0].bitR() && frames[1].bitR(), "instante " + instante);
        }
        nru.aposReferencia(frames, 8);
        assertFalse(frames[0].bitR() || frames[1].bitR());
    }

    @Test
    void zeragemIncluiAPaginaCarregadaNa4aReferencia() {
        // Passo 4: 1 e 2 estão na classe 3; sai a 1 (carga mais antiga) e entra a 3 só lida.
        // Após o passo 4 os R são zerados: 3 fica na classe 0 e 2 na classe 1, então no passo 5 sai a 3.
        // Se a 3 escapasse da zeragem (classe 2), sairia a 2.
        Resultado resultado = Simulador.simula("nru", 2, Referencias.de("1W", "2W", "1", "3", "4"));

        assertEquals(1, resultado.passos().get(3).paginaRemovida());
        assertEquals(3, resultado.passos().get(4).paginaRemovida());
        assertEquals(List.of(4, 2), resultado.framesFinais());
    }

    @Test
    void paginaModificadaFicaNumaClasseMaior() {
        // Passo 3: 1 (R = 1, M = 1) está na classe 3 e 2 (R = 1, M = 0) na classe 2; sai a 2,
        // embora a 1 tenha sido carregada antes
        Resultado resultado = Simulador.simula("nru", 2, Referencias.de("1W", "2", "3"));

        assertEquals(2, resultado.passos().get(2).paginaRemovida());
    }

    @Test
    void paginaReferenciadaAposZeragemSobreviveEEmpateVaiParaACargaMaisAntiga() {
        // Após o passo 4: frames [4 2 3], todos com R = 0. Passo 5: acerto na 2 (classe 2).
        // Passo 6: 4 e 3 empatam na classe 0; sai a 3, carregada antes da 4.
        Resultado resultado = Simulador.simula("nru", 3, Referencias.de("1", "2", "3", "4", "2", "5"));

        assertEquals(1, resultado.passos().get(3).paginaRemovida());
        assertEquals(3, resultado.passos().get(5).paginaRemovida());
        assertEquals(List.of(4, 2, 5), resultado.framesFinais());
    }
}
