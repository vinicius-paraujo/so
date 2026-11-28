package br.ufc.so.paginacao.entrada;

import br.ufc.so.paginacao.nucleo.Referencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LeitorTrace {

    // Número da página seguido, opcionalmente, do tipo de acesso: "7", "0 R", "1W"
    private static final Pattern REFERENCIA = Pattern.compile("(\\d+)\\s*([RrWw])?");

    private LeitorTrace() {
    }

    public static List<Referencia> le(Path arquivo) throws ErroDeEntrada {
        List<String> linhas;
        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new ErroDeEntrada("arquivo não encontrado: " + arquivo);
        } catch (IOException e) {
            throw new ErroDeEntrada("não foi possível ler " + arquivo + ": " + e.getMessage());
        }

        List<Referencia> referencias = new ArrayList<>();
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i).strip();
            if (i == 0 && linha.startsWith("﻿")) {
                // Marca de ordem de bytes que alguns editores gravam no início de arquivos UTF-8
                linha = linha.substring(1).strip();
            }
            if (linha.isEmpty() || linha.startsWith("#")) {
                continue;
            }
            referencias.add(interpreta(linha, arquivo + ":" + (i + 1)));
        }

        if (referencias.isEmpty()) {
            throw new ErroDeEntrada(arquivo + ": o arquivo não contém referências");
        }
        return referencias;
    }

    private static Referencia interpreta(String linha, String local) throws ErroDeEntrada {
        Matcher m = REFERENCIA.matcher(linha);
        if (!m.matches()) {
            throw new ErroDeEntrada(local + ": referência inválida '" + linha
                    + "' (esperado: número da página e, opcionalmente, R ou W)");
        }
        int pagina;
        try {
            pagina = Integer.parseInt(m.group(1));
        } catch (NumberFormatException e) {
            throw new ErroDeEntrada(local + ": número de página grande demais '" + m.group(1) + "'");
        }
        boolean escrita = m.group(2) != null && m.group(2).equalsIgnoreCase("W");
        return new Referencia(pagina, escrita);
    }
}
