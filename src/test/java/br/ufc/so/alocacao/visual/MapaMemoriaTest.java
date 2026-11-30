package br.ufc.so.alocacao.visual;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.ufc.so.alocacao.nucleo.Bloco;
import br.ufc.so.alocacao.nucleo.Memoria;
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

    // Estado antes e depois do último comando da lista.
    private static Memoria[] antesEDepois(List<String> comandos) {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(comandos);
        simulacao.vaiPara(simulacao.totalPassos());
        return new Memoria[] {simulacao.memoriaAntesDoPasso(), simulacao.memoria()};
    }

    private static MapaMemoria.Peca peca(List<MapaMemoria.Peca> pecas, int id) {
        return pecas.stream().filter(peca -> peca.bloco().id() == id).findFirst().orElseThrow();
    }

    @Test
    void suavizacaoComecaETerminaNosExtremos() {
        assertEquals(0.0, MapaMemoria.suaviza(0));
        assertEquals(0.5, MapaMemoria.suaviza(0.5), 1e-9);
        assertEquals(1.0, MapaMemoria.suaviza(1));
        assertTrue(MapaMemoria.suaviza(0.25) < 0.25);
        assertTrue(MapaMemoria.suaviza(0.75) > 0.75);
    }

    // defrag init: id=1 vai de @0 para @48 e id=3 de @18 para @58, sem sumir no caminho.
    @Test
    void noDefragOsBlocosDeslizamDaPosicaoAntigaParaANova() {
        Memoria[] estados = antesEDepois(List.of(
                "init 64", "alloc 10 first", "alloc 8 first", "alloc 6 first", "freeid 2", "defrag init"));

        List<MapaMemoria.Peca> inicio = MapaMemoria.pecasDaTransicao(estados[0], estados[1], 0);
        List<MapaMemoria.Peca> meio = MapaMemoria.pecasDaTransicao(estados[0], estados[1], 0.5);
        List<MapaMemoria.Peca> fim = MapaMemoria.pecasDaTransicao(estados[0], estados[1], 1);

        assertEquals(0.0, peca(inicio, 1).inicio());
        assertEquals(24.0, peca(meio, 1).inicio());
        assertEquals(48.0, peca(fim, 1).inicio());
        assertEquals(38.0, peca(meio, 3).inicio());
        assertEquals(58.0, peca(fim, 3).inicio());
        assertEquals(1.0, peca(meio, 3).opacidade());
        assertEquals(10.0, peca(meio, 1).tamanho());
    }

    @Test
    void blocoAlocadoCresceEApareceNoInicioDoBuraco() {
        Memoria[] estados = antesEDepois(List.of("init 32", "alloc 8 first", "alloc 10 first"));

        MapaMemoria.Peca novo = peca(MapaMemoria.pecasDaTransicao(estados[0], estados[1], 0.5), 2);
        MapaMemoria.Peca antigo = peca(MapaMemoria.pecasDaTransicao(estados[0], estados[1], 0.5), 1);

        assertEquals(8.0, novo.inicio());
        assertEquals(5.0, novo.tamanho());
        assertEquals(0.5, novo.opacidade());
        assertEquals(1.0, antigo.opacidade());
    }

    @Test
    void blocoLiberadoDesaparece() {
        Memoria[] estados = antesEDepois(List.of("init 32", "alloc 8 first", "alloc 8 first", "freeid 1"));

        List<MapaMemoria.Peca> meio = MapaMemoria.pecasDaTransicao(estados[0], estados[1], 0.5);
        List<MapaMemoria.Peca> fim = MapaMemoria.pecasDaTransicao(estados[0], estados[1], 1);

        assertEquals(0.5, peca(meio, 1).opacidade());
        assertEquals(0.0, peca(fim, 1).opacidade());
        assertEquals(1.0, peca(fim, 2).opacidade());
    }

    @Test
    void initOuMemoriaDeOutroTamanhoNaoSaoAnimados() {
        Memoria[] init = antesEDepois(List.of("init 32"));
        Memoria[] reinicio = antesEDepois(List.of("init 32", "alloc 8 first", "init 64"));
        MapaMemoria mapa = new MapaMemoria();

        mapa.mostra(init[1], "init 32", null, false, init[0]);
        assertFalse(mapa.animando());
        mapa.mostra(reinicio[1], "init 64", null, false, reinicio[0]);
        assertFalse(mapa.animando());
    }

    // Desenha quadros intermediários de cada tipo de transição sem erros.
    @Test
    void desenhaQuadrosDaTransicao() throws InterruptedException {
        List<String> roteiro = List.of("init 64", "alloc 10 first", "alloc 8 next", "alloc 6 best", "freeid 2",
                "alloc 3 worst", "freeaddr 0", "defrag opt", "defrag init", "alloc 90 first");
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(roteiro);
        MapaMemoria mapa = new MapaMemoria();
        mapa.setSize(680, 220);
        BufferedImage imagem = new BufferedImage(680, 220, BufferedImage.TYPE_INT_RGB);
        simulacao.avanca();
        while (simulacao.podeAvancar()) {
            simulacao.avanca();
            mapa.mostra(simulacao.memoria(), simulacao.comandoAtual(), simulacao.execucaoAtual(), true,
                    simulacao.memoriaAntesDoPasso());
            assertTrue(mapa.animando());
            Thread.sleep(MapaMemoria.DURACAO_DA_ANIMACAO_MS / 3);
            Graphics2D g = imagem.createGraphics();
            assertDoesNotThrow(() -> mapa.paint(g));
            g.dispose();
        }
    }

    // O mapa compacto do modo comparação desenha com pouca altura (sem escala) e com bastante altura.
    @ParameterizedTest
    @ValueSource(ints = {30, 60, 140})
    void mapaCompactoDesenhaEmQualquerAltura(int altura) {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(List.of("init 32", "alloc 8 next", "alloc 4 next"));
        simulacao.vaiPara(3);
        MapaMemoria mapa = new MapaMemoria(true);
        mapa.setSize(680, altura);
        mapa.mostra(simulacao.memoria(), simulacao.comandoAtual(), simulacao.execucaoAtual(), true);
        BufferedImage imagem = new BufferedImage(680, altura, BufferedImage.TYPE_INT_RGB);

        Graphics2D g = imagem.createGraphics();
        assertDoesNotThrow(() -> mapa.paint(g));
        g.dispose();
        assertEquals(2, MapaMemoria.blocoNaPosicao(simulacao.memoria(), 200, 680).id());
    }
}
