#ifndef AREA_H
#define AREA_H

#include <stddef.h>

// Cada executável é ligado a uma única implementação: area_normal.c ou area_huge.c.

// Endereço de uma área de pelo menos Tamanho bytes, ou NULL com a causa em stderr
void *CriaArea(size_t Tamanho);
void  LiberaArea(void *Area, size_t Tamanho);

// Texto que os programas imprimem para identificar a versão
extern const char *const DescricaoArea;

#endif
