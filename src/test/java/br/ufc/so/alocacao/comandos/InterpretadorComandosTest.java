package br.ufc.so.alocacao.comandos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class InterpretadorComandosTest {

    private static InterpretadorComandos inicializado(int tamanho) {
        InterpretadorComandos interpretador = new InterpretadorComandos();
        interpretador.executa("init " + tamanho);
        return interpretador;
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "# comentário", "   # comentário com espaços antes"})
    void linhasEmBrancoEComentariosSaoIgnorados(String linha) {
        assertTrue(InterpretadorComandos.ehIgnorada(linha));

        Execucao execucao = new InterpretadorComandos().executa(linha);

        assertEquals("", execucao.saida());
        assertNull(execucao.relato());
    }

    @Test
    void showEStatsSaoExibicao() {
        assertTrue(InterpretadorComandos.ehExibicao("show"));
        assertTrue(InterpretadorComandos.ehExibicao("  stats  "));
        assertFalse(InterpretadorComandos.ehExibicao("alloc 4 first"));
    }

    @Test
    void comandosBemSucedidosNaoImprimemNadaETrazemORelato() {
        InterpretadorComandos interpretador = inicializado(32);

        Execucao execucao = interpretador.executa("alloc 8 next");

        assertEquals("", execucao.saida());
        assertNotNull(execucao.relato());
        assertEquals(1, execucao.relato().blocoAfetado().id());
    }

    @Test
    void cadaComandoChamaAOperacaoCorrespondenteDoNucleo() {
        InterpretadorComandos interpretador = inicializado(64);

        interpretador.executa("alloc 10 first");
        interpretador.executa("alloc 8 best");
        interpretador.executa("alloc 6 worst");
        interpretador.executa("alloc 4 next");
        interpretador.executa("freeid 2");
        interpretador.executa("freeaddr 18");

        assertEquals(14, interpretador.memoria().ocupado());
        assertEquals(2, interpretador.memoria().quantidadeBuracos());
    }

    @Test
    void espacosExtrasEMaiusculasSaoAceitos() {
        InterpretadorComandos interpretador = new InterpretadorComandos();

        interpretador.executa("  INIT   32 ");
        Execucao execucao = interpretador.executa("Alloc\t8   FIRST");

        assertEquals("", execucao.saida());
        assertEquals(8, interpretador.memoria().ocupado());
    }

    @Test
    void showEStatsDevolvemOTextoDoNucleo() {
        InterpretadorComandos interpretador = inicializado(16);

        assertEquals(interpretador.memoria().mostraMapa(), interpretador.executa("show").saida());
        assertEquals(interpretador.memoria().mostraEstatisticas(), interpretador.executa("stats").saida());
    }

    @Test
    void defragInformaBlocosMovidosEMemoriaDeslocada() {
        InterpretadorComandos interpretador = inicializado(64);
        interpretador.executa("alloc 10 first");
        interpretador.executa("alloc 8 first");
        interpretador.executa("alloc 6 first");
        interpretador.executa("freeid 2");

        Execucao execucao = interpretador.executa("defrag init");

        assertEquals("Blocos movidos: 2 | Memória deslocada: 16 B", execucao.saida());
        assertNotNull(execucao.relato());
    }

    @Test
    void errosDoNucleoSaoImpressos() {
        InterpretadorComandos interpretador = inicializado(8);

        assertEquals("Erro: sem espaço contíguo para 9 bytes (livre total: 8, maior buraco: 8)",
                interpretador.executa("alloc 9 first").saida());
        assertEquals("Erro: não existe bloco alocado com id 1", interpretador.executa("freeid 1").saida());
    }

    @ParameterizedTest
    @ValueSource(strings = {"alloc 4 first", "freeid 1", "freeaddr 0", "show", "stats", "defrag end"})
    void comandoAntesDoInitEhErro(String linha) {
        Execucao execucao = new InterpretadorComandos().executa(linha);

        assertEquals("Erro: a memória ainda não foi inicializada; use init <tamanho> primeiro", execucao.saida());
        assertNull(execucao.relato());
    }

    @Test
    void initInvalidoNaoConsideraAMemoriaInicializada() {
        InterpretadorComandos interpretador = new InterpretadorComandos();

        interpretador.executa("init 0");

        assertEquals("Erro: a memória ainda não foi inicializada; use init <tamanho> primeiro",
                interpretador.executa("show").saida());
    }

    @Test
    void comandoDesconhecidoEhErro() {
        assertEquals("Erro: comando desconhecido 'malloc' (comandos: init, alloc, freeid, freeaddr, show, stats, defrag)",
                new InterpretadorComandos().executa("malloc 4").saida());
    }

    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {
        "init                 ; Erro: uso: init <tamanho>",
        "init 32 64           ; Erro: uso: init <tamanho>",
        "alloc 4              ; Erro: uso: alloc <tamanho> <first|best|worst|next>",
        "freeid               ; Erro: uso: freeid <id>",
        "freeaddr 1 2         ; Erro: uso: freeaddr <endereço>",
        "show tudo            ; Erro: uso: show",
        "stats 1              ; Erro: uso: stats",
        "defrag               ; Erro: uso: defrag <init|end|opt>",
        "alloc dez first      ; Erro: 'dez' não é um número inteiro",
        "freeid 1.5           ; Erro: '1.5' não é um número inteiro",
        "alloc 4 fastest      ; Erro: algoritmo desconhecido 'fastest' (use first, best, worst ou next)",
        "defrag middle        ; Erro: opção de defrag desconhecida 'middle' (use init, end ou opt)",
    })
    void argumentosInvalidosSaoErroENaoAlteramAMemoria(String linha, String mensagem) {
        InterpretadorComandos interpretador = inicializado(32);
        interpretador.executa("alloc 8 first");
        String antes = interpretador.memoria().mostraMapa();

        Execucao execucao = interpretador.executa(linha);

        assertEquals(mensagem, execucao.saida());
        assertNull(execucao.relato());
        assertEquals(antes, interpretador.memoria().mostraMapa());
    }
}
