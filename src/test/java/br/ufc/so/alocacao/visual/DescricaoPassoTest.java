package br.ufc.so.alocacao.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DescricaoPassoTest {

    // Buracos @0 +8B, @12 +20B, @36 +6B e @48 +16B, ponteiro em @48 (cenário do roteiro comparativo).
    private static final List<String> CENARIO = List.of(
            "init 64", "alloc 8 first", "alloc 4 first", "alloc 20 first", "alloc 4 first", "alloc 6 first",
            "alloc 6 first", "freeid 1", "freeid 3", "freeid 5");

    // Descrição do último comando, executado depois dos anteriores.
    private static String descricaoDoUltimo(List<String> comandos) {
        SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(comandos);
        simulacao.vaiPara(simulacao.totalPassos());
        return DescricaoPasso.descreve(simulacao.comandoAtual(), simulacao.execucaoAtual(),
                simulacao.memoriaAntesDoPasso(), simulacao.memoria());
    }

    private static List<String> cenarioMais(String comando) {
        List<String> comandos = new ArrayList<>(CENARIO);
        comandos.add(comando);
        return comandos;
    }

    @Test
    void init() {
        assertEquals("Memória de 32 bytes inicializada com um único buraco; ids e ponteiro do Next Fit reiniciados.",
                descricaoDoUltimo(List.of("init 32")));
    }

    @Test
    void firstFit() {
        assertEquals("First Fit examinou 1 buraco a partir do endereço 0 e escolheu @0 +8B, o primeiro que comporta "
                + "5 B. Bloco id=7 @0 +5B alocado.", descricaoDoUltimo(cenarioMais("alloc 5 first")));
    }

    @Test
    void bestFit() {
        assertEquals("Best Fit examinou todos os 4 buracos e escolheu @36 +6B, o menor que comporta 5 B. "
                + "Bloco id=7 @36 +5B alocado.", descricaoDoUltimo(cenarioMais("alloc 5 best")));
    }

    @Test
    void worstFit() {
        assertEquals("Worst Fit examinou todos os 4 buracos e escolheu @12 +20B, o maior. Bloco id=7 @12 +5B alocado.",
                descricaoDoUltimo(cenarioMais("alloc 5 worst")));
    }

    @Test
    void nextFitSemDarAVolta() {
        assertEquals("Next Fit começou no ponteiro (@48), examinou 1 buraco e escolheu @48 +16B, o primeiro que "
                + "comporta 5 B. Bloco id=7 @48 +5B alocado.", descricaoDoUltimo(cenarioMais("alloc 5 next")));
    }

    @Test
    void nextFitDandoAVolta() {
        assertEquals("Next Fit começou no ponteiro (@28), examinou 2 buracos, voltou ao início da memória e escolheu "
                + "@0 +8B, o primeiro que comporta 6 B. Bloco id=5 @0 +6B alocado.",
                descricaoDoUltimo(List.of("init 32", "alloc 8 next", "alloc 8 next", "alloc 8 next", "freeid 1",
                        "alloc 4 next", "alloc 6 next")));
    }

    @Test
    void alocacaoQueFalha() {
        assertEquals("Best Fit examinou 4 buracos; nenhum comporta 30 B.",
                descricaoDoUltimo(cenarioMais("alloc 30 best")));
    }

    @Test
    void alocacaoComAMemoriaCheia() {
        assertEquals("First Fit não encontrou nenhum buraco: a memória está cheia.",
                descricaoDoUltimo(List.of("init 4", "alloc 4 first", "alloc 1 first")));
    }

    @Test
    void liberacaoSemCoalescencia() {
        assertEquals("Bloco id=5 @36 +6B liberado.", descricaoDoUltimo(CENARIO));
    }

    @Test
    void liberacaoUnindoOsDoisVizinhos() {
        assertEquals("Bloco id=2 @8 +4B liberado. Unido aos buracos vizinhos @0 +8B e @12 +20B, formando o buraco "
                + "@0 +32B.", descricaoDoUltimo(cenarioMais("freeid 2")));
    }

    @Test
    void liberacaoUnindoUmVizinho() {
        assertEquals("Bloco id=2 @8 +8B liberado. Unido ao buraco vizinho @16 +16B, formando o buraco @8 +24B.",
                descricaoDoUltimo(List.of("init 32", "alloc 8 first", "alloc 8 first", "freeaddr 8")));
    }

    @Test
    void defrag() {
        assertEquals("Defrag END (espaço livre no fim): 3 blocos movidos, 14 B deslocados; o ponteiro do Next Fit "
                + "voltou para @0.", descricaoDoUltimo(cenarioMais("defrag end")));
    }

    @Test
    void defragSemMovimento() {
        assertEquals("Defrag OPT (um buraco onde se move menos): nenhum bloco precisou ser movido; o ponteiro do "
                + "Next Fit voltou para @0.", descricaoDoUltimo(List.of("init 8", "alloc 8 first", "defrag opt")));
    }

    @Test
    void errosDeSintaxeNaoTemDescricao() {
        assertEquals("", descricaoDoUltimo(List.of("init 8", "alloc dez first")));
        assertEquals("", descricaoDoUltimo(List.of("init 8", "freeid 3")));
    }
}
