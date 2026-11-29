package br.ufc.so.paginacao.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TemaTest {

    // Se o recurso não fosse encontrado, o Tema cairia silenciosamente nas fontes lógicas do sistema.
    @Test
    void fontesVemDosArquivosDoProjeto() {
        assertEquals("Inter", Tema.fonte(13f, false).getFamily());
        assertEquals("JetBrains Mono", Tema.fonteMonoespacada(13f, false).getFamily());
    }

    // Símbolos ausentes da fonte aparecem como um caractere genérico no lugar do ícone.
    @Test
    void simbolosDosBotoesExistemNaFonte() {
        for (String texto : new String[] {"↺ Reiniciar", "◀ Voltar", "Avançar ▶", "▶ Reproduzir", "‖ Pausar", "Ir ao fim ⇥"}) {
            assertEquals(-1, Tema.fonte(13f, true).canDisplayUpTo(texto), texto);
        }
    }
}
