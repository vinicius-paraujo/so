package br.ufc.so.paginacao.saida;

import br.ufc.so.paginacao.Referencias;
import br.ufc.so.paginacao.nucleo.Resultado;
import br.ufc.so.paginacao.nucleo.Simulador;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Layout exato escolhido pela equipe; os testes de oráculo comparam o conteúdo com o enunciado.
class FormatadorSaidaTest {

    private static final List<String> SILBERSCHATZ = List.of(
            "7", "0", "1", "2", "0", "3", "0", "4", "2", "3", "0", "3", "2", "1", "2", "0", "1", "7", "0", "1");

    private static final List<String> ESCRITAS = List.of(
            "1W", "2", "3W", "1", "4", "2W", "5", "3", "1W", "4");

    private static Resultado simula(String algoritmo, int frames, List<String> referencias) {
        return Simulador.simula(algoritmo, frames, Referencias.de(referencias.toArray(String[]::new)));
    }

    private static String linhas(String... linhas) {
        return String.join(System.lineSeparator(), linhas);
    }

    @Test
    void resumoLruComOAlinhamentoDoEnunciado() {
        assertEquals(linhas(
                        "Algoritmo: LRU",
                        "Frames: 3",
                        "Referências: 20",
                        "Faltas de página: 12",
                        "Taxa de faltas: 60.00%",
                        "Evicções: 9",
                        "Escritas em disco: 0",
                        "Conjunto residente final:",
                        "frame_ids:   0   1   2",
                        "page_ids:    1   0   7"),
                FormatadorSaida.resumo(simula("lru", 3, SILBERSCHATZ)));
    }

    @Test
    void nomeDoOtimoNoResumo() {
        assertEquals("Algoritmo: OPT", FormatadorSaida.resumo(simula("opt", 3, SILBERSCHATZ)).lines().findFirst().orElseThrow());
    }

    @Test
    void taxaUsaPontoDecimalEmQualquerIdioma() {
        Locale anterior = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("pt-BR"));
            String resumo = FormatadorSaida.resumo(simula("fifo", 3, List.of("1", "2", "1")));

            assertEquals("Taxa de faltas: 66.67%", resumo.lines().toList().get(4));
        } finally {
            Locale.setDefault(anterior);
        }
    }

    @Test
    void framesVaziosNoConjuntoFinalAparecemComoPonto() {
        String resumo = FormatadorSaida.resumo(simula("fifo", 4, List.of("5", "6")));

        assertEquals(List.of("frame_ids:   0   1   2   3", "page_ids:    5   6   .   ."),
                resumo.lines().skip(8).toList());
    }

    @Test
    void colunasDoResumoAlargamParaPaginasGrandes() {
        String resumo = FormatadorSaida.resumo(simula("fifo", 2, List.of("12345", "7")));

        // Colunas de 6 caracteres: 1 espaço + o maior número (5 dígitos)
        assertEquals(List.of("frame_ids:     0     1", "page_ids:  12345     7"),
                resumo.lines().skip(8).toList());
    }

    @Test
    void verboseComEscritasEmDisco() {
        assertEquals(List.of(
                        " 1  ref=1W  [1 . .]  falta",
                        " 2  ref=2R  [1 2 .]  falta",
                        " 3  ref=3W  [1 2 3]  falta",
                        " 4  ref=1R  [1 2 3]  acerto",
                        " 5  ref=4R  [4 2 3]  falta (remove 1, escrita em disco)",
                        " 6  ref=2W  [4 2 3]  acerto",
                        " 7  ref=5R  [4 5 3]  falta (remove 2, escrita em disco)",
                        " 8  ref=3R  [4 5 3]  acerto",
                        " 9  ref=1W  [4 5 1]  falta (remove 3, escrita em disco)",
                        "10  ref=4R  [4 5 1]  acerto"),
                FormatadorSaida.verbose(simula("fifo", 3, ESCRITAS)));
    }

    @Test
    void verboseSemEscritaNaoMencionaDisco() {
        List<String> linhas = FormatadorSaida.verbose(simula("lru", 3, SILBERSCHATZ));

        assertEquals(" 4  ref=2R  [2 0 1]  falta (remove 7)", linhas.get(3));
    }

    @Test
    void verboseAlinhaPaginasComTamanhosDiferentes() {
        assertEquals(List.of(
                        "1  ref=7R   [ 7  .]  falta",
                        "2  ref=10R  [ 7 10]  falta",
                        "3  ref=7R   [ 7 10]  acerto"),
                FormatadorSaida.verbose(simula("fifo", 2, List.of("7", "10", "7"))));
    }
}
