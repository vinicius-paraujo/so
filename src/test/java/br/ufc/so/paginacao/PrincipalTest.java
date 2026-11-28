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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Tratamento de erros da linha de comando: mensagem em stderr, nada em stdout, código diferente de 0.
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
