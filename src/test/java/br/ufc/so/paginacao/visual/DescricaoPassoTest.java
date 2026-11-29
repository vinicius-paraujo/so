package br.ufc.so.paginacao.visual;

import br.ufc.so.paginacao.Referencias;
import br.ufc.so.paginacao.nucleo.Resultado;
import br.ufc.so.paginacao.nucleo.Simulador;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DescricaoPassoTest {

    private static final String[] SILBERSCHATZ = {
        "7", "0", "1", "2", "0", "3", "0", "4", "2", "3", "0", "3", "2", "1", "2", "0", "1", "7", "0", "1"};

    private static final String[] ESCRITAS = {"1W", "2", "3W", "1", "4", "2W", "5", "3", "1W", "4"};

    // Texto do passo de número informado (a partir de 1)
    private static String descreve(String algoritmo, int frames, int numero, String... referencias) {
        Resultado resultado = Simulador.simula(algoritmo, frames, Referencias.de(referencias));
        return DescricaoPasso.descreve(resultado, resultado.passos().get(numero - 1));
    }

    @Test
    void faltaComFrameLivre() {
        assertEquals("Falta: a página 7 é carregada no frame 0, o menor frame livre.",
                descreve("fifo", 3, 1, SILBERSCHATZ));
    }

    @Test
    void fifo() {
        assertEquals("Falta com todos os frames ocupados. FIFO compara o momento da carga: 7 → passo 1, "
                        + "0 → passo 2, 1 → passo 3. Sai a página 7 (residente há mais tempo). "
                        + "A página 2 entra no frame 0.",
                descreve("fifo", 3, 4, SILBERSCHATZ));
    }

    @Test
    void lru() {
        assertEquals("Falta com todos os frames ocupados. LRU compara o último acesso: 7 → passo 1, "
                        + "0 → passo 2, 1 → passo 3. Sai a página 7 (o acesso mais antigo). "
                        + "A página 2 entra no frame 0.",
                descreve("lru", 3, 4, SILBERSCHATZ));
        assertEquals("Acerto: a página 0 já está no frame 1. O último acesso passa a ser o passo 5.",
                descreve("lru", 3, 5, SILBERSCHATZ));
    }

    @Test
    void otimo() {
        assertEquals("Falta com todos os frames ocupados. OPT compara o próximo acesso: 7 → passo 18, "
                        + "0 → passo 5, 1 → passo 14. Sai a página 7 (o próximo acesso mais distante). "
                        + "A página 2 entra no frame 0.",
                descreve("opt", 3, 4, SILBERSCHATZ));
    }

    @Test
    void otimoComEmpateEntrePaginasSemAcessoFuturo() {
        assertEquals("Falta com todos os frames ocupados. OPT compara o próximo acesso: 1 → nunca mais, "
                        + "2 → nunca mais. Empate entre as páginas 1 e 2: vale a carregada há mais tempo. "
                        + "Sai a página 1 (não será mais acessada). A página 3 entra no frame 0.",
                descreve("opt", 2, 3, "1", "2", "3"));
    }

    @Test
    void clockComSegundaChance() {
        assertEquals("Falta com todos os frames ocupados. Clock: o ponteiro está no frame 2. A página 5 tem "
                        + "R = 1: ganha segunda chance (R volta a 0) e o ponteiro avança. A página 4, no frame 0, "
                        + "tem R = 0 e sai. O ponteiro segue para o frame 1. A página 1 entra no frame 0. "
                        + "Por ser uma escrita, a página entra modificada (M = 1).",
                descreve("clock", 3, 9, ESCRITAS));
    }

    @Test
    void clockComVoltaCompleta() {
        assertEquals("Falta com todos os frames ocupados. Clock: o ponteiro está no frame 0. As páginas 1, 2 "
                        + "e 3 têm R = 1: ganham segunda chance (R volta a 0) e o ponteiro avança. Após uma volta "
                        + "completa, a página 1, no frame 0, tem R = 0 e sai. O ponteiro segue para o frame 1. "
                        + "A página 4 entra no frame 0.",
                descreve("clock", 3, 4, "1", "2", "3", "4"));
    }

    @Test
    void clockAcerto() {
        assertEquals("Acerto: a página 1 já está no frame 0. O bit R passa a 1; o ponteiro não se move.",
                descreve("clock", 2, 3, "1", "2", "1"));
    }

    @Test
    void nruComEmpateEZeragem() {
        assertEquals("Falta com todos os frames ocupados. NRU compara as classes 2·R + M: 1 → classe 2, "
                        + "2 → classe 2, 3 → classe 2. Empate entre as páginas 1, 2 e 3: vale a carregada há "
                        + "mais tempo. Sai a página 1 (a menor classe). A página 4 entra no frame 0. "
                        + "Fim da 4ª referência: o NRU zera o bit R de todas as páginas.",
                descreve("nru", 3, 4, "1", "2", "3", "4"));
    }

    @Test
    void lfuEMfu() {
        assertEquals("Falta com todos os frames ocupados. LFU compara os contadores de acesso: 1 → 2 acessos, "
                        + "2 → 1 acesso. Sai a página 2 (o menor contador). A página 3 entra no frame 1.",
                descreve("lfu", 2, 4, "1", "1", "2", "3"));
        assertEquals("Falta com todos os frames ocupados. MFU compara os contadores de acesso: 1 → 2 acessos, "
                        + "2 → 1 acesso. Sai a página 1 (o maior contador). A página 3 entra no frame 0.",
                descreve("mfu", 2, 4, "1", "1", "2", "3"));
        assertEquals("Acerto: a página 1 já está no frame 0. O contador de acessos passa a 2.",
                descreve("lfu", 2, 2, "1", "1"));
    }

    @Test
    void escritaEmDiscoNaEviccao() {
        assertEquals("Falta com todos os frames ocupados. FIFO compara o momento da carga: 1 → passo 1, "
                        + "2 → passo 2, 3 → passo 3. Sai a página 1 (residente há mais tempo). "
                        + "A página 4 entra no frame 0. Como a página 1 estava modificada (M = 1), "
                        + "ela é gravada em disco antes de sair.",
                descreve("fifo", 3, 5, ESCRITAS));
    }

    @Test
    void escritaNumAcerto() {
        assertEquals("Acerto: a página 2 já está no frame 1. Por ser uma escrita, a página passa a "
                        + "modificada (M = 1).",
                descreve("fifo", 3, 6, ESCRITAS));
    }
}
