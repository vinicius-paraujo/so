package br.ufc.so.paginacao;

import br.ufc.so.paginacao.entrada.LeitorArgumentos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Execução completa pela linha de comando. Nos erros: mensagem em stderr, nada em stdout, código diferente de 0.
class PrincipalTest {

    @TempDir
    Path pasta;

    private final ByteArrayOutputStream saida = new ByteArrayOutputStream();
    private final ByteArrayOutputStream erro = new ByteArrayOutputStream();

    private int executa(String... args) {
        return Principal.executa(args,
                new PrintStream(saida, true, StandardCharsets.UTF_8),
                new PrintStream(erro, true, StandardCharsets.UTF_8));
    }

    private String erro() {
        return erro.toString(StandardCharsets.UTF_8);
    }

    private List<String> linhasDaSaida() {
        return saida.toString(StandardCharsets.UTF_8).lines().toList();
    }

    @Test
    void exemploDoEnunciado() {
        assertEquals(0, executa("--algo", "lru", "--frames", "3", "--trace", "traces/silberschatz2001.trace"));

        assertEquals(List.of(
                "Algoritmo: LRU",
                "Frames: 3",
                "Referências: 20",
                "Faltas de página: 12",
                "Taxa de faltas: 60.00%",
                "Evicções: 9",
                "Escritas em disco: 0",
                "Conjunto residente final:",
                "frame_ids:   0   1   2",
                "page_ids:    1   0   7"), linhasDaSaida());
        assertEquals("", erro());
    }

    @Test
    void verboseImprimeUmaLinhaPorReferenciaAntesDoResumo() {
        assertEquals(0, executa("--algo", "fifo", "--frames", "3", "--trace", "traces/escritas.trace", "--verbose"));

        List<String> linhas = linhasDaSaida();
        assertEquals(10 + 10, linhas.size());
        assertEquals(" 1  ref=1W  [1 . .]  falta", linhas.get(0));
        assertEquals("10  ref=4R  [4 5 1]  acerto", linhas.get(9));
        assertEquals("Algoritmo: FIFO", linhas.get(10));
        assertEquals("Escritas em disco: 3", linhas.get(16));
    }

    @Test
    void semArgumentosMostraUso() {
        assertEquals(Principal.SAIDA_ERRO, executa());
        assertTrue(erro().contains(LeitorArgumentos.USO), erro());
        assertEquals(0, saida.size());
    }

    @Test
    void argumentoInvalidoMostraMensagemEUso() {
        assertEquals(Principal.SAIDA_ERRO, executa("--algo", "fifo", "--frames", "0", "--trace", "t"));
        assertTrue(erro().startsWith("Erro: --frames deve ser um inteiro maior ou igual a 1"), erro());
        assertTrue(erro().contains(LeitorArgumentos.USO), erro());
        assertEquals(0, saida.size());
    }

    @Test
    void traceInexistente() {
        String caminho = pasta.resolve("nao-existe.trace").toString();

        assertEquals(Principal.SAIDA_ERRO, executa("--algo", "fifo", "--frames", "3", "--trace", caminho));
        assertTrue(erro().contains("arquivo não encontrado"), erro());
        assertFalse(erro().contains(LeitorArgumentos.USO), erro());
        assertEquals(0, saida.size());
    }

    @Test
    void linhaInvalidaNoTrace() throws IOException {
        Path trace = Files.writeString(pasta.resolve("ruim.trace"), "7\n0 X\n");

        assertEquals(Principal.SAIDA_ERRO,
                executa("--algo", "fifo", "--frames", "3", "--trace", trace.toString()));
        assertTrue(erro().contains("ruim.trace:2:"), erro());
        assertEquals(0, saida.size());
    }
}
