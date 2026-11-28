package br.ufc.so.alocacao.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Exemplo de sessão interativa do enunciado: init 64; alloc 10 first; alloc 8 first; freeid 2; alloc 6 best; show
class OraculoSessaoInterativaTest {

    private Memoria memoria;

    @BeforeEach
    void executaSessao() {
        memoria = new Memoria();
        memoria.inicializa(64);
        memoria.aloca(10, Algoritmo.FIRST_FIT);
        memoria.aloca(8, Algoritmo.FIRST_FIT);
        memoria.liberaPorId(2);
        memoria.aloca(6, Algoritmo.BEST_FIT);
    }

    @Test
    void blocoDoBestFitOcupaOBuracoDeixadoPeloIdLiberadoEGanhaId3() {
        assertEquals("id=1 @0 +10B, id=3 @10 +6B, buraco @16 +48B", Layout.completo(memoria));
    }

    @Test
    void showReproduzASaidaEsperadaDoEnunciado() {
        List<String> esperado = List.of(
                "Mapa de Memória (64 bytes)",
                "-".repeat(66),
                "[" + "#".repeat(16) + ".".repeat(48) + "]",
                "[" + "1".repeat(10) + "3".repeat(6) + ".".repeat(48) + "]",
                "-".repeat(66),
                "Blocos ativos: [id=1] @0 +10B (usado=10B) | [id=3] @10 +6B (usado=6B)",
                "== Estatísticas ==",
                "Tamanho total: 64 bytes",
                "Ocupado: 16 bytes | Livre: 48 bytes",
                "Buracos (fragmentação externa): 1",
                "Maior buraco livre: 48 bytes",
                "Uso efetivo: 25.00%");

        assertEquals(esperado, memoria.mostraMapa().lines().toList());
    }
}
