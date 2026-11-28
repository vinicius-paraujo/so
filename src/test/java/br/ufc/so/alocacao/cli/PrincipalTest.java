package br.ufc.so.alocacao.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PrincipalTest {

    private static final List<String> SAIDA_DO_SHOW_DO_ENUNCIADO = List.of(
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

    @TempDir
    Path pasta;

    private final ByteArrayOutputStream bytesDaSaida = new ByteArrayOutputStream();
    private final PrintStream saida = new PrintStream(bytesDaSaida, true, StandardCharsets.UTF_8);

    private List<String> linhasDaSaida() {
        return bytesDaSaida.toString(StandardCharsets.UTF_8).lines().toList();
    }

    private static InputStream teclado(String texto) {
        return new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8));
    }

    // A entrada digitada não aparece na saída; só os prompts, um por linha lida, e o que o show imprime.
    @Test
    void sessaoInterativaDoEnunciado() throws IOException {
        String digitado = "init 64\nalloc 10 first\nalloc 8 first\nfreeid 2\nalloc 6 best\nshow\n";

        int codigo = Principal.executa(new String[0], teclado(digitado), saida);

        List<String> esperado = new ArrayList<>(SAIDA_DO_SHOW_DO_ENUNCIADO);
        esperado.set(0, "> ".repeat(6) + esperado.get(0));
        esperado.add("> ");
        assertEquals(0, codigo);
        assertEquals(esperado, linhasDaSaida());
    }

    @Test
    void sessaoInterativaImprimeErros() throws IOException {
        Principal.executa(new String[0], teclado("alloc 4 first\ninit 8\nalloc 9 first\n"), saida);

        assertEquals(List.of(
                "> Erro: a memória ainda não foi inicializada; use init <tamanho> primeiro",
                "> > Erro: sem espaço contíguo para 9 bytes (livre total: 8, maior buraco: 8)",
                "> "), linhasDaSaida());
    }

    @Test
    void roteiroEcoaCadaComandoEIgnoraComentariosELinhasVazias() throws IOException {
        Path roteiro = pasta.resolve("sessao.cmd");
        Files.writeString(roteiro, """
                # sessão de exemplo do enunciado
                init 64
                alloc 10 first
                alloc 8 first

                freeid 2
                alloc 6 best
                show
                """);

        int codigo = Principal.executa(new String[] {roteiro.toString()}, teclado(""), saida);

        List<String> esperado = new ArrayList<>(List.of(
                "> init 64", "> alloc 10 first", "> alloc 8 first", "> freeid 2", "> alloc 6 best", "> show"));
        esperado.addAll(SAIDA_DO_SHOW_DO_ENUNCIADO);
        assertEquals(0, codigo);
        assertEquals(esperado, linhasDaSaida());
    }

    @Test
    void roteiroDoNextFitDoEnunciado() throws IOException {
        Path roteiro = pasta.resolve("exemplo-nextfit.cmd");
        Files.writeString(roteiro, """
                # exemplo do Next Fit
                init 32
                alloc 8 next
                alloc 8 next
                alloc 8 next
                freeid 1
                alloc 4 next
                alloc 6 next
                stats
                """);

        Principal.executa(new String[] {roteiro.toString()}, teclado(""), saida);

        List<String> linhas = linhasDaSaida();
        assertEquals(List.of(
                "> stats",
                "== Estatísticas ==",
                "Tamanho total: 32 bytes",
                "Ocupado: 26 bytes | Livre: 6 bytes",
                "Buracos (fragmentação externa): 2",
                "Maior buraco livre: 4 bytes",
                "Uso efetivo: 81.25%"), linhas.subList(linhas.size() - 7, linhas.size()));
    }

    @Test
    void roteiroInexistenteEhErro() throws IOException {
        String caminho = pasta.resolve("nao-existe.cmd").toString();

        int codigo = Principal.executa(new String[] {caminho}, teclado(""), saida);

        assertEquals(1, codigo);
        assertEquals(List.of("Erro: não foi possível ler o roteiro '" + caminho + "'"), linhasDaSaida());
    }

    @Test
    void maisDeUmArgumentoMostraOUso() throws IOException {
        int codigo = Principal.executa(new String[] {"a.cmd", "b.cmd"}, teclado(""), saida);

        assertEquals(2, codigo);
        assertEquals(List.of("Uso: simulador-alocacao [roteiro.cmd]"), linhasDaSaida());
    }
}
