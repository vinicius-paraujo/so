package br.ufc.so.alocacao.comandos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

// Os roteiros de demonstração entregues junto com o simulador executam sem erros e mostram o que
// os seus comentários prometem.
class RoteirosTest {

    private static final Path PASTA = Path.of("roteiros");

    static Stream<Path> roteiros() throws IOException {
        return Files.list(PASTA).filter(caminho -> caminho.toString().endsWith(".cmd")).sorted();
    }

    private static List<String> linhas(String nome) throws IOException {
        return Files.readAllLines(PASTA.resolve(nome), StandardCharsets.UTF_8);
    }

    @ParameterizedTest
    @MethodSource("roteiros")
    void executaSemErros(Path roteiro) throws IOException {
        InterpretadorComandos interpretador = new InterpretadorComandos();
        for (String linha : Files.readAllLines(roteiro, StandardCharsets.UTF_8)) {
            String saida = interpretador.executa(linha).saida();
            assertFalse(saida.startsWith("Erro"), () -> roteiro + ": '" + linha + "' -> " + saida);
        }
    }

    @Test
    void exemploNextFitTerminaNoEstadoDoEnunciado() throws IOException {
        InterpretadorComandos interpretador = new InterpretadorComandos();
        linhas("exemplo-nextfit.cmd").forEach(interpretador::executa);

        assertEquals(26, interpretador.memoria().ocupado());
        assertEquals(2, interpretador.memoria().quantidadeBuracos());
        assertEquals(6, interpretador.memoria().ponteiroNextFit());
    }

    @Test
    void roteirosDeDefragReproduzemATabelaDoEnunciado() throws IOException {
        assertEquals("Blocos movidos: 2 | Memória deslocada: 16 B", saidaDoDefrag("defrag-init.cmd"));
        assertEquals("Blocos movidos: 1 | Memória deslocada: 6 B", saidaDoDefrag("defrag-end.cmd"));
        assertEquals("Blocos movidos: 1 | Memória deslocada: 6 B", saidaDoDefrag("defrag-opt.cmd"));
    }

    @Test
    void comparativoColocaOUltimoBlocoEmUmLugarDiferenteParaCadaAlgoritmo() throws IOException {
        InterpretadorComandos interpretador = new InterpretadorComandos();
        List<Integer> enderecosDoId7 = new ArrayList<>();
        for (String linha : linhas("comparativo.cmd")) {
            Execucao execucao = interpretador.executa(linha);
            if (execucao.relato() != null && execucao.relato().blocoAfetado() != null
                    && linha.startsWith("alloc") && execucao.relato().blocoAfetado().id() == 7) {
                enderecosDoId7.add(execucao.relato().blocoAfetado().inicio());
            }
        }

        assertEquals(List.of(0, 36, 12, 48), enderecosDoId7);
    }

    private static String saidaDoDefrag(String nome) throws IOException {
        InterpretadorComandos interpretador = new InterpretadorComandos();
        String saida = "";
        for (String linha : linhas(nome)) {
            Execucao execucao = interpretador.executa(linha);
            if (linha.startsWith("defrag")) {
                saida = execucao.saida();
            }
        }
        return saida;
    }
}
