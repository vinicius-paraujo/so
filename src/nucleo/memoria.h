#ifndef MEMORIA_H
#define MEMORIA_H

#include <stddef.h>
#include <stdio.h>

// Acima deste tamanho o show não desenha um caractere por byte
#define LIMITE_MAPA 256

typedef enum
{
	FIRST_FIT,
	BEST_FIT,
	WORST_FIT,
	NEXT_FIT
} ALGORITMO;

typedef enum
{
	DEFRAG_INIT,
	DEFRAG_END,
	DEFRAG_OPT
} OPCAO_DEFRAG;

// Estrutura de controle de uma área contígua: bloco alocado ou buraco (Id = 0).
// Fica fora da área de memória; o fim do bloco é sempre Inicio + Tamanho.
typedef struct
{
	size_t Inicio;
	size_t Tamanho;
	int    Livre;
	int    Id;
} BLOCO;

// Blocos ordenados por endereço, cobrindo a área inteira, sem dois buracos vizinhos.
typedef struct
{
	unsigned char *Area;
	size_t         Tamanho;
	BLOCO         *Blocos;
	int            NumBlocos;
	int            Capacidade;
	int            ProximoId;
	size_t         PonteiroNextFit;
} MEMORIA;

typedef struct
{
	int    Sucesso;
	char   Mensagem[160];
	BLOCO  Bloco;          // bloco alocado ou liberado
	int    BlocosMovidos;  // defrag
	size_t BytesMovidos;   // defrag
} RESULTADO;

void      IniciaMemoria(MEMORIA *Memoria);
int       Inicializa(MEMORIA *Memoria, size_t Tamanho);
void      Finaliza(MEMORIA *Memoria);

RESULTADO Aloca(MEMORIA *Memoria, size_t Tamanho, ALGORITMO Algoritmo);
RESULTADO LiberaPorId(MEMORIA *Memoria, int Id);
RESULTADO LiberaPorEndereco(MEMORIA *Memoria, size_t Endereco);
RESULTADO Desfragmenta(MEMORIA *Memoria, OPCAO_DEFRAG Opcao);

size_t    Livre(MEMORIA *Memoria);
size_t    MaiorBuraco(MEMORIA *Memoria);
int       QuantidadeBuracos(MEMORIA *Memoria);

void      MostraMapa(MEMORIA *Memoria, FILE *Saida);
void      MostraEstatisticas(MEMORIA *Memoria, FILE *Saida);

#endif
