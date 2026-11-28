package br.ufc.so.paginacao.entrada;

import br.ufc.so.paginacao.nucleo.Referencia;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeitorTraceTest {

    @TempDir
    Path pasta;

    private Path arquivo(String conteudo) throws IOException {
        return Files.writeString(pasta.resolve("teste.trace"), conteudo, StandardCharsets.UTF_8);
    }

    private static Referencia leitura(int pagina) {
        return new Referencia(pagina, false);
    }

    private static Referencia escrita(int pagina) {
        return new Referencia(pagina, true);
    }

    @Test
    void formatosDoEnunciado() throws Exception {
        Path trace = arquivo("7\n0 R\n1 W\n");

        assertEquals(List.of(leitura(7), leitura(0), escrita(1)), LeitorTrace.le(trace));
    }

    @Test
    void letraColadaAoNumeroEMinuscula() throws Exception {
        Path trace = arquivo("0R\n1W\n2r\n3w\n4  W\n");

        assertEquals(List.of(leitura(0), escrita(1), leitura(2), escrita(3), escrita(4)),
                LeitorTrace.le(trace));
    }

    @Test
    void ignoraComentariosLinhasVaziasEEspacos() throws Exception {
        Path trace = arquivo("# cabeçalho\n\n   7  \n\t\n  # recuado\r\n0 R\r\n\n");

        assertEquals(List.of(leitura(7), leitura(0)), LeitorTrace.le(trace));
    }

    @Test
    void aceitaMarcaDeOrdemDeBytes() throws Exception {
        Path trace = arquivo("﻿7\n0\n");

        assertEquals(List.of(leitura(7), leitura(0)), LeitorTrace.le(trace));
    }

    @Test
    void tracesDoEnunciado() throws Exception {
        List<Referencia> silberschatz = LeitorTrace.le(Path.of("traces", "silberschatz2001.trace"));
        assertEquals(20, silberschatz.size());
        assertEquals(List.of(7, 0, 1, 2, 0, 3, 0, 4, 2, 3, 0, 3, 2, 1, 2, 0, 1, 7, 0, 1),
                silberschatz.stream().map(Referencia::pagina).toList());
        assertTrue(silberschatz.stream().noneMatch(Referencia::escrita));

        assertEquals(12, LeitorTrace.le(Path.of("traces", "belady.trace")).size());

        assertEquals(List.of(escrita(1), leitura(2), escrita(3), leitura(1), leitura(4),
                        escrita(2), leitura(5), leitura(3), escrita(1), leitura(4)),
                LeitorTrace.le(Path.of("traces", "escritas.trace")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1 X", "-1", "abc", "1 R W", "1W2", "R", "1 # comentário", "99999999999"})
    void linhaInvalidaInformaONumeroDaLinha(String linhaInvalida) throws Exception {
        Path trace = arquivo("# ok\n7\n" + linhaInvalida + "\n0\n");

        ErroDeEntrada erro = assertThrows(ErroDeEntrada.class, () -> LeitorTrace.le(trace));
        assertTrue(erro.getMessage().contains("teste.trace:3:"), erro.getMessage());
    }

    @Test
    void arquivoInexistente() {
        Path trace = pasta.resolve("nao-existe.trace");

        ErroDeEntrada erro = assertThrows(ErroDeEntrada.class, () -> LeitorTrace.le(trace));
        assertTrue(erro.getMessage().contains("arquivo não encontrado"), erro.getMessage());
    }

    @Test
    void diretorioNoLugarDoArquivo() {
        assertThrows(ErroDeEntrada.class, () -> LeitorTrace.le(pasta));
    }

    @Test
    void arquivoSemReferencias() throws Exception {
        Path trace = arquivo("# só comentários\n\n");

        ErroDeEntrada erro = assertThrows(ErroDeEntrada.class, () -> LeitorTrace.le(trace));
        assertTrue(erro.getMessage().contains("não contém referências"), erro.getMessage());
    }
}
