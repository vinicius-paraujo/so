package br.ufc.so.paginacao.entrada;

import java.nio.file.Path;

// algoritmo: sempre em minúsculas (fifo, lru, opt, clock, nru, lfu, mfu)
public record Argumentos(String algoritmo, int frames, Path trace, boolean verbose) {
}
