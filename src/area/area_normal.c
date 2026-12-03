#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <sys/mman.h>
#include <unistd.h>

#include "area.h"

const char *const DescricaoArea = "páginas de 4 KB";

void *CriaArea(size_t Tamanho)
{
	void *Area = malloc(Tamanho);

	if(Area == NULL)
	{
		fprintf(stderr, "Erro: memória insuficiente para %zu bytes\n", Tamanho);
		return NULL;
	}

	// Em sistemas com Huge Pages transparentes ligadas para tudo, o kernel poderia dar páginas
	// de 2 MB também a esta área e esconder a diferença; aqui pedimos que fique com 4 KB
	uintptr_t Pagina = (uintptr_t)sysconf(_SC_PAGESIZE);
	uintptr_t Inicio = (uintptr_t)Area & ~(Pagina - 1);
	madvise((void *)Inicio, (uintptr_t)Area + Tamanho - Inicio, MADV_NOHUGEPAGE);

	return Area;
}

void LiberaArea(void *Area, size_t Tamanho)
{
	(void)Tamanho;
	free(Area);
}
