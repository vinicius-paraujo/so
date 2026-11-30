package br.ufc.so.alocacao.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

// Alloc sem buraco que comporte o pedido: mensagem do enunciado e memória inalterada.
class OraculoErroSemEspacoTest {

    // Estado final da tabela do Next Fit: 6 bytes livres no total, mas o maior buraco tem 4.
    private static Memoria memoriaComBuracosPequenos() {
        Memoria memoria = new Memoria();
        memoria.inicializa(32);
        memoria.aloca(8, Algoritmo.NEXT_FIT);
        memoria.aloca(8, Algoritmo.NEXT_FIT);
        memoria.aloca(8, Algoritmo.NEXT_FIT);
        memoria.liberaPorId(1);
        memoria.aloca(4, Algoritmo.NEXT_FIT);
        memoria.aloca(6, Algoritmo.NEXT_FIT);
        return memoria;
    }

    @ParameterizedTest
    @EnumSource(Algoritmo.class)
    void imprimeAMensagemDoEnunciado(Algoritmo algoritmo) {
        Memoria memoria = memoriaComBuracosPequenos();

        Relato relato = memoria.aloca(5, algoritmo);

        assertFalse(relato.sucesso());
        assertEquals("Erro: sem espaço contíguo para 5 bytes (livre total: 6, maior buraco: 4)",
                relato.mensagemErro());
    }

    @ParameterizedTest
    @EnumSource(Algoritmo.class)
    void naoAlteraMemoriaNemPonteiro(Algoritmo algoritmo) {
        Memoria memoria = memoriaComBuracosPequenos();
        String antes = Layout.completo(memoria);
        int ponteiroAntes = memoria.ponteiroNextFit();

        memoria.aloca(5, algoritmo);

        assertEquals(antes, Layout.completo(memoria));
        assertEquals(ponteiroAntes, memoria.ponteiroNextFit());
    }

    // Os ids 1 a 5 já foram usados; a falha não consome o 6.
    @ParameterizedTest
    @EnumSource(Algoritmo.class)
    void naoConsomeId(Algoritmo algoritmo) {
        Memoria memoria = memoriaComBuracosPequenos();

        memoria.aloca(5, algoritmo);
        Relato relato = memoria.aloca(4, algoritmo);

        assertTrue(relato.sucesso());
        assertEquals(6, relato.blocoAfetado().id());
    }
}
