#include <stdio.h>
#include <string.h>

#include "area.h"
#include "comandos.h"
#include "memoria.h"

// Lê até o fim da entrada (Ctrl+D no terminal), mostrando o prompt antes de cada comando
static void ExecutaInterativo(MEMORIA *Memoria)
{
	char Linha[256];

	printf("Simulador de alocação (%s). Ctrl+D encerra.\n", DescricaoArea);
	for(;;)
	{
		printf("> ");
		fflush(stdout);

		if(fgets(Linha, sizeof(Linha), stdin) == NULL)
		{
			printf("\n");
			return;
		}

		ExecutaComando(Memoria, Linha, stdout);
	}
}

// Cada comando é repetido com o prompt, para a saída ficar igual a uma sessão digitada
static int ExecutaRoteiro(MEMORIA *Memoria, const char *Caminho)
{
	char  Linha[256];
	FILE *Roteiro = fopen(Caminho, "r");

	if(Roteiro == NULL)
	{
		printf("Erro: não foi possível ler o roteiro '%s'\n", Caminho);
		return 1;
	}

	while(fgets(Linha, sizeof(Linha), Roteiro) != NULL)
	{
		if(LinhaIgnorada(Linha))
			continue;

		Linha[strcspn(Linha, "\r\n")] = '\0';
		printf("> %s\n", Linha);
		ExecutaComando(Memoria, Linha, stdout);
	}

	fclose(Roteiro);
	return 0;
}

// Sem argumentos, abre a sessão interativa; com o caminho de um roteiro, executa-o e termina
int main(int argc, char *argv[])
{
	MEMORIA Memoria;
	int     Codigo = 0;

	IniciaMemoria(&Memoria);

	if(argc == 1)
		ExecutaInterativo(&Memoria);
	else if(argc == 2)
		Codigo = ExecutaRoteiro(&Memoria, argv[1]);
	else
	{
		printf("Uso: %s [roteiro.cmd]\n", argv[0]);
		Codigo = 2;
	}

	Finaliza(&Memoria);
	return Codigo;
}
