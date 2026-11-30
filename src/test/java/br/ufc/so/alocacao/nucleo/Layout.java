package br.ufc.so.alocacao.nucleo;

import java.util.ArrayList;
import java.util.List;

// Descreve a memória no formato das tabelas do enunciado ("id=1 @0 +10B"), para comparar com elas.
final class Layout {

    private Layout() {
    }

    static String alocados(Memoria memoria) {
        List<String> partes = new ArrayList<>();
        for (Bloco bloco : memoria.blocos()) {
            if (!bloco.estaLivre()) {
                partes.add(descreve(bloco));
            }
        }
        return String.join(", ", partes);
    }

    static String completo(Memoria memoria) {
        List<String> partes = new ArrayList<>();
        for (Bloco bloco : memoria.blocos()) {
            partes.add(descreve(bloco));
        }
        return String.join(", ", partes);
    }

    static String descreve(Bloco bloco) {
        if (bloco.estaLivre()) {
            return "buraco @" + bloco.inicio() + " +" + bloco.tamanho() + "B";
        }
        return "id=" + bloco.id() + " @" + bloco.inicio() + " +" + bloco.tamanho() + "B";
    }
}
