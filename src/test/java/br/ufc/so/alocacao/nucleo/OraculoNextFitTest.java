package br.ufc.so.alocacao.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

// Tabela do Next Fit do enunciado (memória de 32 bytes), comparada ao First Fit.
class OraculoNextFitTest {

    @Test
    void reproduzATabelaPassoAPassoComOPonteiro() {
        Memoria memoria = new Memoria();

        memoria.inicializa(32);
        assertEquals("buraco @0 +32B", Layout.completo(memoria));
        assertEquals(0, memoria.ponteiroNextFit());

        assertAlocacao("id=1 @0 +8B", memoria.aloca(8, Algoritmo.NEXT_FIT));
        assertEquals(8, memoria.ponteiroNextFit());

        assertAlocacao("id=2 @8 +8B", memoria.aloca(8, Algoritmo.NEXT_FIT));
        assertEquals(16, memoria.ponteiroNextFit());

        assertAlocacao("id=3 @16 +8B", memoria.aloca(8, Algoritmo.NEXT_FIT));
        assertEquals(24, memoria.ponteiroNextFit());

        assertTrue(memoria.liberaPorId(1).sucesso());
        assertEquals("buraco @0 +8B", Layout.descreve(memoria.blocos().get(0)));
        assertEquals(24, memoria.ponteiroNextFit());

        assertAlocacao("id=4 @24 +4B", memoria.aloca(4, Algoritmo.NEXT_FIT));
        assertEquals(28, memoria.ponteiroNextFit());

        assertAlocacao("id=5 @0 +6B", memoria.aloca(6, Algoritmo.NEXT_FIT));
        assertEquals(6, memoria.ponteiroNextFit());

        assertEquals("id=5 @0 +6B, id=2 @8 +8B, id=3 @16 +8B, id=4 @24 +4B", Layout.alocados(memoria));
    }

    // Passo 7: o buraco @28 +4B não comporta 6 bytes, então a busca volta ao início e usa @0 +8B.
    @Test
    void passo7ExaminaOBuracoDoPonteiroAntesDeVoltarAoInicio() {
        Memoria memoria = executaTabelaAtePasso6();

        Relato relato = memoria.aloca(6, Algoritmo.NEXT_FIT);

        assertEquals(List.of("buraco @28 +4B", "buraco @0 +8B"), descreve(relato.buracosExaminados()));
        assertEquals("buraco @0 +8B", Layout.descreve(relato.buracoEscolhido()));
    }

    @Test
    void estatisticasDoEstadoFinal() {
        Memoria memoria = executaTabelaAtePasso6();
        memoria.aloca(6, Algoritmo.NEXT_FIT);

        List<String> esperado = List.of(
                "== Estatísticas ==",
                "Tamanho total: 32 bytes",
                "Ocupado: 26 bytes | Livre: 6 bytes",
                "Buracos (fragmentação externa): 2",
                "Maior buraco livre: 4 bytes",
                "Uso efetivo: 81.25%");

        assertEquals(esperado, memoria.mostraEstatisticas().lines().toList());
    }

    // "o First Fit usaria @0" no passo 6 e "@24" no passo 7.
    @Test
    void firstFitNaMesmaSequenciaUsariaOutrosBuracos() {
        Memoria memoria = new Memoria();
        memoria.inicializa(32);
        memoria.aloca(8, Algoritmo.FIRST_FIT);
        memoria.aloca(8, Algoritmo.FIRST_FIT);
        memoria.aloca(8, Algoritmo.FIRST_FIT);
        memoria.liberaPorId(1);

        assertAlocacao("id=4 @0 +4B", memoria.aloca(4, Algoritmo.FIRST_FIT));
        assertAlocacao("id=5 @24 +6B", memoria.aloca(6, Algoritmo.FIRST_FIT));
    }

    private static Memoria executaTabelaAtePasso6() {
        Memoria memoria = new Memoria();
        memoria.inicializa(32);
        memoria.aloca(8, Algoritmo.NEXT_FIT);
        memoria.aloca(8, Algoritmo.NEXT_FIT);
        memoria.aloca(8, Algoritmo.NEXT_FIT);
        memoria.liberaPorId(1);
        memoria.aloca(4, Algoritmo.NEXT_FIT);
        return memoria;
    }

    private static void assertAlocacao(String esperado, Relato relato) {
        assertTrue(relato.sucesso(), () -> "alocação falhou: " + relato.mensagemErro());
        assertEquals(esperado, Layout.descreve(relato.blocoAfetado()));
    }

    private static List<String> descreve(List<Bloco> blocos) {
        return blocos.stream().map(Layout::descreve).toList();
    }
}
