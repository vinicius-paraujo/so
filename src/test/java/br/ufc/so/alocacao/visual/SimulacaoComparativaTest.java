package br.ufc.so.alocacao.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SimulacaoComparativaTest {

    // Buracos @0 +8B, @12 +20B, @36 +6B e @48 +16B, ponteiro em @48; o último pedido é de 5 bytes.
    private static final List<String> CENARIO = List.of(
            "init 64", "alloc 8 first", "alloc 4 first", "alloc 20 first", "alloc 4 first", "alloc 6 first",
            "alloc 6 first", "freeid 1", "freeid 3", "freeid 5", "alloc 5 first");

    @Test
    void trocaSoOAlgoritmoDosAllocs() {
        List<String> roteiro = List.of("# alloc 4 first", "init 32", "  ALLOC   8   Best ", "alloc 4", "freeid 1",
                "show", "");

        assertEquals(List.of("# alloc 4 first", "init 32", "ALLOC 8 worst", "alloc 4", "freeid 1", "show", ""),
                SimulacaoComparativa.comAlgoritmo(roteiro, "worst"));
    }

    @Test
    void umaColunaPorAlgoritmoComOMesmoNumeroDePassos() {
        SimulacaoComparativa comparacao = new SimulacaoComparativa(CENARIO);

        List<String> nomes = new ArrayList<>();
        for (SimulacaoComparativa.Coluna coluna : comparacao.colunas()) {
            nomes.add(coluna.nome());
            assertEquals(CENARIO.size(), coluna.simulacao().totalPassos());
        }
        assertEquals(List.of("First Fit", "Best Fit", "Worst Fit", "Next Fit"), nomes);
    }

    @Test
    void cadaAlgoritmoColocaOUltimoBlocoEmUmLugarDiferente() {
        SimulacaoComparativa comparacao = new SimulacaoComparativa(CENARIO);

        comparacao.vaiPara(CENARIO.size());

        List<Integer> enderecos = new ArrayList<>();
        for (SimulacaoComparativa.Coluna coluna : comparacao.colunas()) {
            enderecos.add(coluna.simulacao().execucaoAtual().relato().blocoAfetado().inicio());
        }
        assertEquals(List.of(0, 36, 12, 48), enderecos);
    }

    @Test
    void asColunasAvancamEVoltamJuntas() {
        SimulacaoComparativa comparacao = new SimulacaoComparativa(CENARIO);

        comparacao.vaiPara(7);
        comparacao.vaiPara(3);

        for (SimulacaoComparativa.Coluna coluna : comparacao.colunas()) {
            assertEquals(3, coluna.simulacao().passoAtual());
            assertEquals(12, coluna.simulacao().memoria().ponteiroNextFit());
        }
    }

    @Test
    void resultadoDoPassoNoTituloDeCadaMapa() {
        SimulacaoComparativa comparacao = new SimulacaoComparativa(List.of("init 16", "alloc 10 first", "alloc 8 first"));

        comparacao.vaiPara(2);
        SimulacaoPassoAPasso first = comparacao.colunas().get(0).simulacao();
        assertEquals("  ·  id=1 @0 +10B no buraco @0 +16B",
                PainelComparacao.resultadoDoPasso(first.comandoAtual(), first.execucaoAtual()));
        assertEquals("uso 62.50%  ·  1 buraco  ·  maior 6 B", PainelComparacao.resumo(first.memoria()));

        comparacao.vaiPara(3);
        assertEquals("  ·  sem espaço contíguo",
                PainelComparacao.resultadoDoPasso(first.comandoAtual(), first.execucaoAtual()));

        comparacao.vaiPara(0);
        assertEquals("", PainelComparacao.resultadoDoPasso(first.comandoAtual(), first.execucaoAtual()));
        assertEquals("memória não inicializada", PainelComparacao.resumo(first.memoria()));
    }
}
