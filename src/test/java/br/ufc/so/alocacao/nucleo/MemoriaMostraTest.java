package br.ufc.so.alocacao.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

// show e stats além do exemplo do enunciado.
class MemoriaMostraTest {

    @ParameterizedTest
    @CsvSource({"1, 1", "9, 9", "10, A", "11, B", "35, Z", "36, *", "100, *"})
    void caractereDoIdNoMapa(int id, char esperado) {
        assertEquals(esperado, Memoria.caractereDoId(id));
    }

    @Test
    void idsComMaisDeUmDigitoOcupamUmCaracterePorByte() {
        Memoria memoria = new Montagem(8).alocado(10, 4).alocado(36, 2).buraco(2).memoria();

        List<String> linhas = memoria.mostraMapa().lines().toList();

        assertEquals("[######..]", linhas.get(2));
        assertEquals("[AAAA**..]", linhas.get(3));
        assertEquals("Blocos ativos: [id=10] @0 +4B (usado=4B) | [id=36] @4 +2B (usado=2B)", linhas.get(5));
    }

    @Test
    void memoriaVaziaNaoTemBlocosAtivos() {
        Memoria memoria = new Memoria();
        memoria.inicializa(4);

        List<String> esperado = List.of(
                "Mapa de Memória (4 bytes)",
                "------",
                "[....]",
                "[....]",
                "------",
                "Blocos ativos: nenhum",
                "== Estatísticas ==",
                "Tamanho total: 4 bytes",
                "Ocupado: 0 bytes | Livre: 4 bytes",
                "Buracos (fragmentação externa): 1",
                "Maior buraco livre: 4 bytes",
                "Uso efetivo: 0.00%");

        assertEquals(esperado, memoria.mostraMapa().lines().toList());
    }

    @Test
    void memoriaCheiaNaoTemBuracos() {
        Memoria memoria = new Montagem(4).alocado(1, 4).memoria();

        List<String> linhas = memoria.mostraEstatisticas().lines().toList();

        assertEquals("Buracos (fragmentação externa): 0", linhas.get(3));
        assertEquals("Maior buraco livre: 0 bytes", linhas.get(4));
        assertEquals("Uso efetivo: 100.00%", linhas.get(5));
    }

    @Test
    void usoEfetivoArredondaParaDuasCasasComPonto() {
        Memoria umTerco = new Montagem(3).alocado(1, 1).buraco(2).memoria();
        Memoria doisTercos = new Montagem(3).alocado(1, 2).buraco(1).memoria();

        assertEquals("Uso efetivo: 33.33%", umTerco.mostraEstatisticas().lines().toList().get(5));
        assertEquals("Uso efetivo: 66.67%", doisTercos.mostraEstatisticas().lines().toList().get(5));
    }

    @Test
    void estatisticasNumericasParaASimulacaoVisual() {
        Memoria memoria = new Montagem(64).alocado(1, 10).buraco(8).alocado(3, 6).buraco(40).memoria();

        assertEquals(16, memoria.ocupado());
        assertEquals(48, memoria.livre());
        assertEquals(2, memoria.quantidadeBuracos());
        assertEquals(40, memoria.maiorBuraco());
        assertEquals(25.0, memoria.usoEfetivo());
    }
}
