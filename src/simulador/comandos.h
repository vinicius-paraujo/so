#ifndef COMANDOS_H
#define COMANDOS_H

#include <stdio.h>

#include "memoria.h"

// 1 para linhas em branco e comentários iniciados por '#'
int  LinhaIgnorada(const char *Linha);

// Executa uma linha (init, alloc, freeid, freeaddr, show, stats, defrag) e escreve a saída
void ExecutaComando(MEMORIA *Memoria, const char *Linha, FILE *Saida);

#endif
