#include <stdio.h>
#include <stdlib.h>
#include <time.h>

#include "area.h"
#include "memoria.h"

#define TAMANHO_MEMORIA (200u * 1024 * 1024)
#define OPERACOES       2000
#define REPETICOES      3
#define BLOCO_MINIMO    (32 * 1024)
#define SEMENTE         2026

// Acessos a dados depois de cada operação; o passo de 4096 do hugetest.c faz cada acesso
// cair em uma página de 4 KB diferente
#define ACESSOS         15000
#define PASSO           4096
#define SEMENTE_ACESSOS 88172645463325252ULL

static unsigned long long EstadoAcessos = SEMENTE_ACESSOS;

static double Agora(void)
{
	struct timespec Instante;

	clock_gettime(CLOCK_MONOTONIC, &Instante);
	return Instante.tv_sec + Instante.tv_nsec * 1e-9;
}

// Gerador próprio para os acessos, separado do rand() que sorteia as operações
static unsigned long long ProximoAleatorio(void)
{
	EstadoAcessos ^= EstadoAcessos << 13;
	EstadoAcessos ^= EstadoAcessos >> 7;
	EstadoAcessos ^= EstadoAcessos << 17;
	return EstadoAcessos;
}

// Escreve em páginas sorteadas dos blocos alocados, como um programa usando seus dados.
// Acessos espalhados pela área inteira são o caso em que a TLB não dá conta das páginas de 4 KB
static void UsaBlocos(MEMORIA *Memoria)
{
	for(int Acesso = 0; Acesso < ACESSOS; Acesso++)
	{
		BLOCO *Bloco = &Memoria->Blocos[ProximoAleatorio() % Memoria->NumBlocos];

		if(Bloco->Livre)
			continue;

		size_t Pagina = ProximoAleatorio() % ((Bloco->Tamanho + PASSO - 1) / PASSO);
		Memoria->Area[Bloco->Inicio + Pagina * PASSO]++;
	}
}

// Id de um bloco alocado sorteado, ou 0 se não houver nenhum
static int SorteiaBlocoAlocado(MEMORIA *Memoria)
{
	int Alocados = Memoria->NumBlocos - QuantidadeBuracos(Memoria);

	if(Alocados == 0)
		return 0;

	int Escolhido = rand() % Alocados;
	for(int i = 0; i < Memoria->NumBlocos; i++)
		if(!Memoria->Blocos[i].Livre && Escolhido-- == 0)
			return Memoria->Blocos[i].Id;

	return 0;
}

// Sequência fixa de alloc (os quatro algoritmos), freeid e defrag; as sementes garantem
// a mesma sequência nas duas versões
static void ExecutaCarga(MEMORIA *Memoria)
{
	srand(SEMENTE);
	EstadoAcessos = SEMENTE_ACESSOS;

	for(int Operacao = 0; Operacao < OPERACOES; Operacao++)
	{
		int Sorteio = rand() % 10;

		if(Operacao > 0 && Operacao % 500 == 0)
			Desfragmenta(Memoria, (OPCAO_DEFRAG)(Operacao / 500 % 3));
		else if(Sorteio < 6)
			Aloca(Memoria, (size_t)(1 + rand() % 64) * BLOCO_MINIMO, (ALGORITMO)(Operacao % 4));
		else
			LiberaPorId(Memoria, SorteiaBlocoAlocado(Memoria));

		UsaBlocos(Memoria);
	}
}

int main(void)
{
	MEMORIA Memoria;
	double  MenorTempo = 0;

	IniciaMemoria(&Memoria);

	// Outros processos da máquina atrasam algumas execuções; o menor tempo é o mais fiel ao programa
	for(int Repeticao = 0; Repeticao < REPETICOES; Repeticao++)
	{
		if(!Inicializa(&Memoria, TAMANHO_MEMORIA))
			return 1;

		// A medição começa depois do init, que já tocou todas as páginas da área
		double Inicio = Agora();
		ExecutaCarga(&Memoria);
		double Tempo = Agora() - Inicio;

		if(Repeticao == 0 || Tempo < MenorTempo)
			MenorTempo = Tempo;
	}

	printf("Tempo com %s: %.3f s\n", DescricaoArea, MenorTempo);
	MostraEstatisticas(&Memoria, stdout);
	printf("\n");

	Finaliza(&Memoria);
	return 0;
}
