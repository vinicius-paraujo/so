package br.ufc.so.paginacao.entrada;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeitorArgumentosTest {

    private static Argumentos le(String linha) throws ErroDeEntrada {
        return LeitorArgumentos.le(linha.isEmpty() ? new String[0] : linha.split(" "));
    }

    private static String erro(String linha) {
        return assertThrows(ErroDeEntrada.class, () -> le(linha)).getMessage();
    }

    @Test
    void exemploDoEnunciado() throws ErroDeEntrada {
        Argumentos argumentos = le("--algo lru --frames 3 --trace silberschatz2001.trace");

        assertEquals(new Argumentos("lru", 3, Path.of("silberschatz2001.trace"), false), argumentos);
    }

    @Test
    void verboseEmQualquerPosicao() throws ErroDeEntrada {
        Argumentos argumentos = le("--verbose --trace belady.trace --frames 4 --algo fifo");

        assertEquals(new Argumentos("fifo", 4, Path.of("belady.trace"), true), argumentos);
    }

    @ParameterizedTest
    @ValueSource(strings = {"fifo", "lru", "opt", "clock", "nru", "lfu", "mfu"})
    void todosOsAlgoritmos(String algoritmo) throws ErroDeEntrada {
        assertEquals(algoritmo, le("--algo " + algoritmo + " --frames 1 --trace t").algoritmo());
    }

    @Test
    void algoritmoSemDistincaoDeMaiusculas() throws ErroDeEntrada {
        assertEquals("lru", le("--algo LRU --frames 3 --trace t").algoritmo());
        assertEquals("clock", le("--algo Clock --frames 3 --trace t").algoritmo());
    }

    @Test
    void algoritmoDesconhecido() {
        assertTrue(erro("--algo otimo --frames 3 --trace t").contains("algoritmo desconhecido"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "tres", "3.5", ""})
    void framesInvalidos(String frames) {
        String mensagem = erro("--algo fifo --trace t --frames " + frames);
        // Com valor vazio, split descarta o argumento e a mensagem é a de valor ausente
        assertTrue(mensagem.contains("--frames"), mensagem);
    }

    @Test
    void opcoesObrigatorias() {
        assertTrue(erro("").contains("falta a opção --algo"));
        assertTrue(erro("--frames 3 --trace t").contains("falta a opção --algo"));
        assertTrue(erro("--algo fifo --trace t").contains("falta a opção --frames"));
        assertTrue(erro("--algo fifo --frames 3").contains("falta a opção --trace"));
    }

    @Test
    void valorAusente() {
        assertTrue(erro("--algo fifo --frames 3 --trace").contains("falta o valor de --trace"));
        assertTrue(erro("--algo --frames 3 --trace t").contains("falta o valor de --algo"));
    }

    @Test
    void opcaoDesconhecidaOuRepetida() {
        assertTrue(erro("--algo fifo --frames 3 --trace t --cor").contains("opção desconhecida: --cor"));
        assertTrue(erro("--algo fifo --frames 3 --trace t extra").contains("opção desconhecida: extra"));
        assertTrue(erro("--algo fifo --algo lru --frames 3 --trace t").contains("opção repetida: --algo"));
        assertTrue(erro("--algo fifo --frames 3 --trace t --verbose --verbose").contains("opção repetida"));
    }
}
