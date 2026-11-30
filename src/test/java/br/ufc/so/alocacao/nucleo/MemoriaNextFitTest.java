package br.ufc.so.alocacao.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.Test;

class MemoriaNextFitTest {

    // O ponteiro em 12 está dentro do buraco @8 +8B, que é examinado inteiro, desde o seu início.
    @Test
    void buracoQueContemOPonteiroEhExaminadoInteiro() {
        Memoria memoria = new Montagem(32).alocado(1, 8).buraco(8).alocado(2, 8).buraco(8).ponteiro(12).memoria();

        Relato relato = memoria.aloca(8, Algoritmo.NEXT_FIT);

        assertEquals("id=3 @8 +8B", Layout.descreve(relato.blocoAfetado()));
        assertEquals(List.of("buraco @8 +8B"), descreve(relato.buracosExaminados()));
        assertEquals(16, memoria.ponteiroNextFit());
        Invariantes.verifica(memoria);
    }

    // O buraco @8 +8B termina em 16, que não passa do ponteiro; a busca começa em @24 mesmo cabendo em @8.
    @Test
    void buracoQueTerminaNoPonteiroFicaParaAVolta() {
        Memoria memoria = new Montagem(32).alocado(1, 8).buraco(8).alocado(2, 8).buraco(8).ponteiro(16).memoria();

        Relato relato = memoria.aloca(4, Algoritmo.NEXT_FIT);

        assertEquals("id=3 @24 +4B", Layout.descreve(relato.blocoAfetado()));
        assertEquals(List.of("buraco @24 +8B"), descreve(relato.buracosExaminados()));
        assertEquals(28, memoria.ponteiroNextFit());
    }

    @Test
    void ponteiroNoFimDaMemoriaRecomecaDoEndereco0() {
        Memoria memoria = new Montagem(32).buraco(8).alocado(1, 24).ponteiro(32).memoria();

        Relato relato = memoria.aloca(8, Algoritmo.NEXT_FIT);

        assertEquals("id=2 @0 +8B", Layout.descreve(relato.blocoAfetado()));
        assertEquals(8, memoria.ponteiroNextFit());
        Invariantes.verifica(memoria);
    }

    // Começa em @12, segue para @20, volta ao início em @4 e para ao esgotar os buracos.
    @Test
    void falhaDepoisDeDarAVoltaENaoMoveOPonteiro() {
        Memoria memoria = new Montagem(32)
                .alocado(1, 4).buraco(4)
                .alocado(2, 4).buraco(4)
                .alocado(3, 4).buraco(4)
                .alocado(4, 8)
                .ponteiro(14)
                .memoria();

        Relato relato = memoria.aloca(5, Algoritmo.NEXT_FIT);

        assertFalse(relato.sucesso());
        assertEquals(List.of("buraco @12 +4B", "buraco @20 +4B", "buraco @4 +4B"),
                descreve(relato.buracosExaminados()));
        assertEquals(14, memoria.ponteiroNextFit());
        assertEquals(5, memoria.proximoId);
    }

    // Com o mesmo estado, o First Fit recomeça do endereço 0 e o Next Fit parte do ponteiro.
    @Test
    void diferenteDoFirstFitNaoRecomecaDoInicio() {
        Memoria memoriaNext = new Montagem(32).buraco(8).alocado(1, 8).buraco(16).ponteiro(16).memoria();
        Memoria memoriaFirst = memoriaNext.copia();

        assertEquals(16, memoriaNext.aloca(4, Algoritmo.NEXT_FIT).blocoAfetado().inicio());
        assertEquals(0, memoriaFirst.aloca(4, Algoritmo.FIRST_FIT).blocoAfetado().inicio());
    }

    private static List<String> descreve(List<Bloco> blocos) {
        return blocos.stream().map(Layout::descreve).toList();
    }
}
