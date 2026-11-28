package br.ufc.so.alocacao.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.ufc.so.alocacao.comandos.InterpretadorComandos;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class SimulacaoPassoAPassoTest {

    private static final List<String> EXEMPLO_NEXT_FIT = List.of(
            "# exemplo do Next Fit",
            "init 32",
            "alloc 8 next",
            "alloc 8 next",
            "alloc 8 next",
            "freeid 1",
            "alloc 4 next",
            "alloc 6 next");

    @Test
    void cadaComandoExecutavelEhUmPasso() {
        List<String> roteiro = List.of("# comentário", "", "init 16", "show", "  alloc 4 first  ", "stats", "freeid 1");

        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(roteiro);

        assertEquals(List.of("init 16", "alloc 4 first", "freeid 1"), simulacao.comandos());
        assertEquals(3, simulacao.totalPassos());
        assertEquals(0, simulacao.passoAtual());
    }

    @Test
    void antesDoPrimeiroPassoNaoHaComandoNemMemoria() {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(EXEMPLO_NEXT_FIT);

        assertNull(simulacao.comandoAtual());
        assertNull(simulacao.execucaoAtual());
        assertNull(simulacao.memoriaAntesDoPasso());
        assertEquals(0, simulacao.memoria().tamanho());
        assertFalse(simulacao.podeVoltar());
    }

    @Test
    void avancarExecutaOProximoComando() {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(EXEMPLO_NEXT_FIT);

        simulacao.avanca();
        simulacao.avanca();

        assertEquals(2, simulacao.passoAtual());
        assertEquals("alloc 8 next", simulacao.comandoAtual());
        assertEquals(8, simulacao.memoria().ponteiroNextFit());
        assertEquals(32, simulacao.memoriaAntesDoPasso().tamanho());
    }

    // Voltar do passo 7 para o 6 devolve o ponteiro a @28 e o próximo id a 5.
    @Test
    void voltarRestauraExatamenteOEstadoAnteriorComIdsEPonteiro() {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(EXEMPLO_NEXT_FIT);
        simulacao.vaiPara(6);
        String mapaNoPasso6 = simulacao.memoria().mostraMapa();
        simulacao.avanca();

        simulacao.volta();

        assertEquals(6, simulacao.passoAtual());
        assertEquals(mapaNoPasso6, simulacao.memoria().mostraMapa());
        assertEquals(28, simulacao.memoria().ponteiroNextFit());
        simulacao.avanca();
        assertEquals(5, simulacao.execucaoAtual().relato().blocoAfetado().id());
        assertEquals(6, simulacao.memoria().ponteiroNextFit());
    }

    @Test
    void voltarVariasVezesEAvancarDeNovoReproduzOMesmoResultado() {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(EXEMPLO_NEXT_FIT);
        simulacao.vaiPara(7);
        String mapaFinal = simulacao.memoria().mostraMapa();

        simulacao.vaiPara(2);
        simulacao.vaiPara(7);

        assertEquals(mapaFinal, simulacao.memoria().mostraMapa());
    }

    @Test
    void reiniciarVoltaAoEstadoAnteriorAoPrimeiroComando() {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(EXEMPLO_NEXT_FIT);
        simulacao.vaiPara(5);

        simulacao.reinicia();

        assertEquals(0, simulacao.passoAtual());
        assertEquals(0, simulacao.memoria().tamanho());
        simulacao.avanca();
        simulacao.avanca();
        assertEquals(1, simulacao.execucaoAtual().relato().blocoAfetado().id());
    }

    @Test
    void naoPassaDosLimitesDoRoteiro() {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(EXEMPLO_NEXT_FIT);

        simulacao.volta();
        assertEquals(0, simulacao.passoAtual());

        simulacao.vaiPara(99);
        assertEquals(7, simulacao.passoAtual());
        assertFalse(simulacao.podeAvancar());
        simulacao.avanca();
        assertEquals(7, simulacao.passoAtual());
    }

    @Test
    void passoComErroContaComoPassoEInformaAFalha() {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(List.of("init 8", "alloc 9 first", "alloc 4 first"));

        simulacao.vaiPara(2);

        assertTrue(simulacao.passoAtualFalhou());
        assertEquals("Erro: sem espaço contíguo para 9 bytes (livre total: 8, maior buraco: 8)",
                simulacao.execucaoAtual().saida());
        simulacao.avanca();
        assertFalse(simulacao.passoAtualFalhou());
    }

    @Test
    void marcaDoPonteiroSoQuandoORoteiroUsaNextFit() {
        assertTrue(new SimulacaoPassoAPasso(EXEMPLO_NEXT_FIT).usaNextFit());
        assertFalse(new SimulacaoPassoAPasso(List.of("init 8", "alloc 4 first", "alloc 2 NEXTFIT")).usaNextFit());
        assertTrue(new SimulacaoPassoAPasso(List.of("init 8", "ALLOC 4 NEXT")).usaNextFit());
    }

    // Mesmo roteiro, mesmo estado final na CLI e na simulação visual.
    @Test
    void terminaNoMesmoEstadoQueACli() throws IOException {
        List<String> linhas = Files.readAllLines(Path.of("roteiros", "comparativo.cmd"), StandardCharsets.UTF_8);
        InterpretadorComandos cli = new InterpretadorComandos();
        linhas.forEach(cli::executa);

        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(linhas);
        simulacao.vaiPara(simulacao.totalPassos());

        assertEquals(cli.memoria().mostraMapa(), simulacao.memoria().mostraMapa());
        assertEquals(cli.memoria().ponteiroNextFit(), simulacao.memoria().ponteiroNextFit());
    }
}
