#include <ctype.h>
#include <stdlib.h>
#include <string.h>
#include <strings.h>

#include "comandos.h"

#define MAX_PALAVRAS 8

int LinhaIgnorada(const char *Linha)
{
	while(isspace((unsigned char)*Linha))
		Linha++;

	return *Linha == '\0' || *Linha == '#';
}

// Separa a linha em palavras (sobre uma cópia) e devolve quantas encontrou
static int SeparaPalavras(char *Linha, char *Palavras[])
{
	int   Quantidade = 0;
	char *Palavra = strtok(Linha, " \t\r\n");

	while(Palavra != NULL && Quantidade < MAX_PALAVRAS)
	{
		Palavras[Quantidade++] = Palavra;
		Palavra = strtok(NULL, " \t\r\n");
	}

	return Quantidade;
}

// 1 se Texto é um inteiro não negativo
static int LeNumero(const char *Texto, size_t *Valor, FILE *Saida)
{
	char *Fim;

	if(!isdigit((unsigned char)Texto[0]))
	{
		fprintf(Saida, "Erro: '%s' não é um número inteiro não negativo\n", Texto);
		return 0;
	}

	*Valor = strtoull(Texto, &Fim, 10);
	if(*Fim != '\0')
	{
		fprintf(Saida, "Erro: '%s' não é um número inteiro não negativo\n", Texto);
		return 0;
	}

	return 1;
}

static int ConfereArgumentos(int Quantidade, int Esperada, const char *Uso, FILE *Saida)
{
	if(Quantidade - 1 != Esperada)
	{
		fprintf(Saida, "Erro: uso: %s\n", Uso);
		return 0;
	}

	return 1;
}

static int LeAlgoritmo(const char *Texto, ALGORITMO *Algoritmo, FILE *Saida)
{
	if(strcasecmp(Texto, "first") == 0)      *Algoritmo = FIRST_FIT;
	else if(strcasecmp(Texto, "best") == 0)  *Algoritmo = BEST_FIT;
	else if(strcasecmp(Texto, "worst") == 0) *Algoritmo = WORST_FIT;
	else if(strcasecmp(Texto, "next") == 0)  *Algoritmo = NEXT_FIT;
	else
	{
		fprintf(Saida, "Erro: algoritmo desconhecido '%s' (use first, best, worst ou next)\n", Texto);
		return 0;
	}

	return 1;
}

static int LeOpcaoDefrag(const char *Texto, OPCAO_DEFRAG *Opcao, FILE *Saida)
{
	if(strcasecmp(Texto, "init") == 0)     *Opcao = DEFRAG_INIT;
	else if(strcasecmp(Texto, "end") == 0) *Opcao = DEFRAG_END;
	else if(strcasecmp(Texto, "opt") == 0) *Opcao = DEFRAG_OPT;
	else
	{
		fprintf(Saida, "Erro: opção de defrag desconhecida '%s' (use init, end ou opt)\n", Texto);
		return 0;
	}

	return 1;
}

// Comandos bem-sucedidos não imprimem nada; só show, stats, defrag e erros têm saída
static void MostraResultado(RESULTADO Resultado, FILE *Saida)
{
	if(!Resultado.Sucesso)
		fprintf(Saida, "%s\n", Resultado.Mensagem);
}

static int ComandoConhecido(const char *Comando)
{
	const char *Conhecidos[] = { "init", "alloc", "freeid", "freeaddr", "show", "stats", "defrag" };

	for(size_t i = 0; i < sizeof(Conhecidos) / sizeof(Conhecidos[0]); i++)
		if(strcasecmp(Comando, Conhecidos[i]) == 0)
			return 1;

	return 0;
}

void ExecutaComando(MEMORIA *Memoria, const char *Linha, FILE *Saida)
{
	char   Copia[256];
	char  *Palavras[MAX_PALAVRAS];
	size_t Numero;

	if(LinhaIgnorada(Linha))
		return;

	snprintf(Copia, sizeof(Copia), "%s", Linha);
	int         Quantidade = SeparaPalavras(Copia, Palavras);
	const char *Comando = Palavras[0];

	if(!ComandoConhecido(Comando))
	{
		fprintf(Saida, "Erro: comando desconhecido '%s' (comandos: init, alloc, freeid, freeaddr, show, stats, defrag)\n", Comando);
		return;
	}

	if(strcasecmp(Comando, "init") != 0 && Memoria->Tamanho == 0)
	{
		fprintf(Saida, "Erro: a memória ainda não foi inicializada; use init <tamanho> primeiro\n");
		return;
	}

	if(strcasecmp(Comando, "init") == 0)
	{
		if(!ConfereArgumentos(Quantidade, 1, "init <tamanho>", Saida) || !LeNumero(Palavras[1], &Numero, Saida))
			return;

		// Se a área não puder ser obtida, a causa já foi escrita em stderr
		if(Numero == 0)
			fprintf(Saida, "Erro: tamanho da memória deve ser maior que zero\n");
		else
			Inicializa(Memoria, Numero);
	}
	else if(strcasecmp(Comando, "alloc") == 0)
	{
		ALGORITMO Algoritmo;

		if(!ConfereArgumentos(Quantidade, 2, "alloc <tamanho> <first|best|worst|next>", Saida) ||
		   !LeNumero(Palavras[1], &Numero, Saida) || !LeAlgoritmo(Palavras[2], &Algoritmo, Saida))
			return;

		MostraResultado(Aloca(Memoria, Numero, Algoritmo), Saida);
	}
	else if(strcasecmp(Comando, "freeid") == 0)
	{
		if(!ConfereArgumentos(Quantidade, 1, "freeid <id>", Saida) || !LeNumero(Palavras[1], &Numero, Saida))
			return;

		MostraResultado(LiberaPorId(Memoria, (int)Numero), Saida);
	}
	else if(strcasecmp(Comando, "freeaddr") == 0)
	{
		if(!ConfereArgumentos(Quantidade, 1, "freeaddr <endereço>", Saida) || !LeNumero(Palavras[1], &Numero, Saida))
			return;

		MostraResultado(LiberaPorEndereco(Memoria, Numero), Saida);
	}
	else if(strcasecmp(Comando, "show") == 0)
	{
		if(ConfereArgumentos(Quantidade, 0, "show", Saida))
			MostraMapa(Memoria, Saida);
	}
	else if(strcasecmp(Comando, "stats") == 0)
	{
		if(ConfereArgumentos(Quantidade, 0, "stats", Saida))
			MostraEstatisticas(Memoria, Saida);
	}
	else
	{
		OPCAO_DEFRAG Opcao;

		if(!ConfereArgumentos(Quantidade, 1, "defrag <init|end|opt>", Saida) || !LeOpcaoDefrag(Palavras[1], &Opcao, Saida))
			return;

		RESULTADO Resultado = Desfragmenta(Memoria, Opcao);
		fprintf(Saida, "Blocos movidos: %d | Memória deslocada: %zu B\n", Resultado.BlocosMovidos, Resultado.BytesMovidos);
	}
}
