#include <string.h>

#include "teste.h"
#include "layout.h"
#include "memoria.h"

static const ALGORITMO Algoritmos[] = { FIRST_FIT, BEST_FIT, WORST_FIT, NEXT_FIT };

// Estado final da tabela do Next Fit: 6 bytes livres no total, mas o maior buraco tem 4
static void PreparaBuracosPequenos(MEMORIA *Memoria)
{
	IniciaMemoria(Memoria);
	Inicializa(Memoria, 32);
	Aloca(Memoria, 8, NEXT_FIT);
	Aloca(Memoria, 8, NEXT_FIT);
	Aloca(Memoria, 8, NEXT_FIT);
	LiberaPorId(Memoria, 1);
	Aloca(Memoria, 4, NEXT_FIT);
	Aloca(Memoria, 6, NEXT_FIT);
}

static void ImprimeAMensagemDoEnunciado(ALGORITMO Algoritmo)
{
	MEMORIA Memoria;

	PreparaBuracosPequenos(&Memoria);
	RESULTADO Resultado = Aloca(&Memoria, 5, Algoritmo);

	VERIFICA(!Resultado.Sucesso);
	VERIFICA(strcmp(Resultado.Mensagem,
	                "Erro: sem espaço contíguo para 5 bytes (livre total: 6, maior buraco: 4)") == 0);
	Finaliza(&Memoria);
}

static void NaoAlteraMemoriaNemPonteiro(ALGORITMO Algoritmo)
{
	MEMORIA Memoria;
	char Antes[256], Depois[256];

	PreparaBuracosPequenos(&Memoria);
	DescreveMemoria(&Memoria, 0, Antes, sizeof(Antes));
	size_t PonteiroAntes = Memoria.PonteiroNextFit;

	Aloca(&Memoria, 5, Algoritmo);
	DescreveMemoria(&Memoria, 0, Depois, sizeof(Depois));

	VERIFICA(Antes[0] != '\0' && strcmp(Antes, Depois) == 0);
	VERIFICA(Memoria.PonteiroNextFit == PonteiroAntes);
	Finaliza(&Memoria);
}

// Os ids 1 a 5 já foram usados; a falha não consome o 6
static void NaoConsomeId(ALGORITMO Algoritmo)
{
	MEMORIA Memoria;

	PreparaBuracosPequenos(&Memoria);
	Aloca(&Memoria, 5, Algoritmo);
	RESULTADO Resultado = Aloca(&Memoria, 4, Algoritmo);

	VERIFICA(Resultado.Sucesso);
	VERIFICA(Resultado.Bloco.Id == 6);
	Finaliza(&Memoria);
}

int main(void)
{
	for(size_t i = 0; i < sizeof(Algoritmos) / sizeof(Algoritmos[0]); i++)
	{
		ImprimeAMensagemDoEnunciado(Algoritmos[i]);
		NaoAlteraMemoriaNemPonteiro(Algoritmos[i]);
		NaoConsomeId(Algoritmos[i]);
	}

	return RESUMO_TESTES();
}
