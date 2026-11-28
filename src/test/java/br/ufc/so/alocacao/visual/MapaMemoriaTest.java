package br.ufc.so.alocacao.visual;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import br.ufc.so.alocacao.nucleo.Bloco;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class MapaMemoriaTest {

    // Largura 680: a barra vai de x=20 a x=660 (640 px úteis); com 32 bytes, cada byte tem 20 px.
    @ParameterizedTest
    @CsvSource({"20, 0", "39, 0", "40, 1", "659, 31", "19, -1", "660, -1"})
    void enderecoNaPosicao(int x, int endereco) {
        assertEquals(endereco, MapaMemoria.enderecoNaPosicao(x, 32, 680));
    }

    @Test
    void oFimDaMemoriaCoincideComABordaDaBarra() {
        assertEquals(20.0, MapaMemoria.xDoEndereco(0, 1000, 680));
        assertEquals(660.0, MapaMemoria.xDoEndereco(1000, 1000, 680));
    }

    // Com marcas a pelo menos 56 px: 32 bytes em 640 px dá 20 px por byte, então de 5 em 5.
    @ParameterizedTest
    @CsvSource({"32, 640, 5", "64, 640, 10", "1000, 640, 100", "1000, 300, 200", "8, 640, 1", "3, 20, 5"})
    void passoDaEscalaSeAjustaAoTamanhoDaMemoria(int tamanho, int largura, int passo) {
        assertEquals(passo, MapaMemoria.passoDaEscala(tamanho, largura));
    }

    @Test
    void blocoSobOMouse() {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(List.of("init 32", "alloc 8 first", "alloc 4 first"));
        simulacao.vaiPara(3);

        Bloco bloco = MapaMemoria.blocoNaPosicao(simulacao.memoria(), 200, 680);
        Bloco buraco = MapaMemoria.blocoNaPosicao(simulacao.memoria(), 300, 680);

        assertEquals(2, bloco.id());
        assertEquals("<html><b>Bloco id=2</b><br>@8 até @11 · 4 bytes</html>", MapaMemoria.dicaDoBloco(bloco));
        assertEquals("<html><b>Buraco</b><br>@12 até @31 · 20 bytes</html>", MapaMemoria.dicaDoBloco(buraco));
        assertNull(MapaMemoria.blocoNaPosicao(simulacao.memoria(), 5, 680));
    }

    // Desenha cada passo dos roteiros em larguras diferentes, inclusive estreitas, sem erros.
    @ParameterizedTest
    @ValueSource(ints = {200, 680, 1400})
    void desenhaTodosOsTiposDePasso(int largura) {
        List<String> roteiro = List.of("init 1000", "alloc 120 first", "alloc 3 best", "alloc 250 worst",
                "alloc 40 next", "alloc 7 next", "freeid 2", "freeaddr 373", "alloc 900 first", "defrag opt",
                "defrag init", "comando invalido");
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(roteiro);
        MapaMemoria mapa = new MapaMemoria();
        mapa.setSize(largura, 220);
        BufferedImage imagem = new BufferedImage(largura, 220, BufferedImage.TYPE_INT_RGB);

        for (int passo = 0; passo <= simulacao.totalPassos(); passo++) {
            simulacao.vaiPara(passo);
            mapa.mostra(simulacao.memoria(), simulacao.comandoAtual(), simulacao.execucaoAtual(), true);
            Graphics2D g = imagem.createGraphics();
            assertDoesNotThrow(() -> mapa.paint(g));
            g.dispose();
        }
    }
}
