package br.ufc.so.alocacao.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Propriedades que a lista de blocos deve manter depois de qualquer operação.
final class Invariantes {

    private Invariantes() {
    }

    static void verifica(Memoria memoria) {
        List<Bloco> blocos = memoria.blocos();
        String layout = Layout.completo(memoria);

        int esperadoInicio = 0;
        for (Bloco bloco : blocos) {
            assertEquals(esperadoInicio, bloco.inicio(), () -> "lacuna ou sobreposição em: " + layout);
            assertTrue(bloco.tamanho() > 0, () -> "bloco vazio em: " + layout);
            esperadoInicio += bloco.tamanho();
        }
        assertEquals(memoria.tamanho(), esperadoInicio, () -> "blocos não cobrem a memória: " + layout);

        for (int i = 1; i < blocos.size(); i++) {
            boolean doisLivres = blocos.get(i - 1).estaLivre() && blocos.get(i).estaLivre();
            assertFalse(doisLivres, () -> "buracos adjacentes sem coalescência em: " + layout);
        }

        Set<Integer> ids = new HashSet<>();
        for (Bloco bloco : blocos) {
            if (bloco.estaLivre()) {
                assertEquals(0, bloco.id(), () -> "buraco com id em: " + layout);
            } else {
                assertTrue(bloco.id() >= 1 && bloco.id() < memoria.proximoId,
                        () -> "id fora da faixa já distribuída em: " + layout);
                assertTrue(ids.add(bloco.id()), () -> "id repetido em: " + layout);
            }
        }
    }
}
