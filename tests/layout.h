#ifndef LAYOUT_H
#define LAYOUT_H

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "memoria.h"

// Textos curtos para comparar estados: "id=1 @0 +10B" ou "buraco @16 +48B".
static inline void DescreveBloco(BLOCO Bloco, char *Texto, size_t Tamanho)
{
	if(Bloco.Livre)
		snprintf(Texto, Tamanho, "buraco @%zu +%zuB", Bloco.Inicio, Bloco.Tamanho);
	else
		snprintf(Texto, Tamanho, "id=%d @%zu +%zuB", Bloco.Id, Bloco.Inicio, Bloco.Tamanho);
}

// Todos os blocos (SoAlocados = 0) ou só os alocados, separados por ", ".
static inline void DescreveMemoria(MEMORIA *Memoria, int SoAlocados, char *Texto, size_t Tamanho)
{
	char Parte[64];

	Texto[0] = '\0';
	for(int i = 0; i < Memoria->NumBlocos; i++)
	{
		if(SoAlocados && Memoria->Blocos[i].Livre)
			continue;

		DescreveBloco(Memoria->Blocos[i], Parte, sizeof(Parte));
		if(Texto[0] != '\0')
			strncat(Texto, ", ", Tamanho - strlen(Texto) - 1);
		strncat(Texto, Parte, Tamanho - strlen(Texto) - 1);
	}
}

// Captura o que uma função de exibição escreve, para comparar com o texto esperado.
static inline char *CapturaSaida(void (*Mostra)(MEMORIA *, FILE *), MEMORIA *Memoria)
{
	char  *Texto = NULL;
	size_t Tamanho = 0;
	FILE  *Saida = open_memstream(&Texto, &Tamanho);

	Mostra(Memoria, Saida);
	fclose(Saida);

	return Texto;
}

// 1 se todos os bytes de [Inicio, Inicio + Tamanho) valem Valor
static inline int AreaContem(MEMORIA *Memoria, size_t Inicio, size_t Tamanho, unsigned char Valor)
{
	if(Memoria->Area == NULL)
		return 0;

	for(size_t i = Inicio; i < Inicio + Tamanho; i++)
		if(Memoria->Area[i] != Valor)
			return 0;

	return 1;
}

#endif
