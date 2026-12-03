#include <string.h>

#include "teste.h"
#include "layout.h"
#include "memoria.h"

static void InitCriaUmUnicoBuracoZerado(void)
{
	MEMORIA Memoria;
	char Texto[256];

	IniciaMemoria(&Memoria);
	VERIFICA(Inicializa(&Memoria, 32));
	DescreveMemoria(&Memoria, 0, Texto, sizeof(Texto));

	VERIFICA(strcmp(Texto, "buraco @0 +32B") == 0);
	VERIFICA(AreaContem(&Memoria, 0, 32, 0));
	VERIFICA(Memoria.ProximoId == 1);
	VERIFICA(Memoria.PonteiroNextFit == 0);
	Finaliza(&Memoria);
}

static void InitComTamanhoZeroFalha(void)
{
	MEMORIA Memoria;

	IniciaMemoria(&Memoria);
	VERIFICA(!Inicializa(&Memoria, 0));
	Finaliza(&Memoria);
}

// Com um único buraco, os quatro algoritmos colocam o bloco no início dele
static void AlocacoesSeguidasOcupamOInicioDoBuraco(void)
{
	MEMORIA Memoria;
	char Texto[256];

	IniciaMemoria(&Memoria);
	Inicializa(&Memoria, 32);
	Aloca(&Memoria, 8, FIRST_FIT);
	Aloca(&Memoria, 8, BEST_FIT);
	Aloca(&Memoria, 8, WORST_FIT);
	RESULTADO Resultado = Aloca(&Memoria, 6, NEXT_FIT);
	DescreveMemoria(&Memoria, 0, Texto, sizeof(Texto));

	VERIFICA(Resultado.Sucesso && Resultado.Bloco.Id == 4);
	VERIFICA(strcmp(Texto, "id=1 @0 +8B, id=2 @8 +8B, id=3 @16 +8B, id=4 @24 +6B, buraco @30 +2B") == 0);
	VERIFICA(AreaContem(&Memoria, 0, 8, 1));
	VERIFICA(AreaContem(&Memoria, 16, 8, 3));
	VERIFICA(AreaContem(&Memoria, 24, 6, 4));
	VERIFICA(AreaContem(&Memoria, 30, 2, 0));
	VERIFICA(Memoria.PonteiroNextFit == 30);
	Finaliza(&Memoria);
}

// O ponteiro acompanha toda alocação bem-sucedida, qualquer que seja o algoritmo
static void TodoAlgoritmoMoveOPonteiro(void)
{
	MEMORIA Memoria;

	IniciaMemoria(&Memoria);
	Inicializa(&Memoria, 32);
	Aloca(&Memoria, 5, WORST_FIT);

	VERIFICA(Memoria.PonteiroNextFit == 5);
	Finaliza(&Memoria);
}

static void MemoriaCheiaRecusaSemConsumirId(void)
{
	MEMORIA Memoria;

	IniciaMemoria(&Memoria);
	Inicializa(&Memoria, 16);
	Aloca(&Memoria, 16, FIRST_FIT);
	RESULTADO Resultado = Aloca(&Memoria, 1, BEST_FIT);

	VERIFICA(!Resultado.Sucesso);
	VERIFICA(strcmp(Resultado.Mensagem,
	                "Erro: sem espaço contíguo para 1 bytes (livre total: 0, maior buraco: 0)") == 0);
	VERIFICA(Memoria.ProximoId == 2);
	Finaliza(&Memoria);
}

static void NovoInitReiniciaIdsEPonteiro(void)
{
	MEMORIA Memoria;

	IniciaMemoria(&Memoria);
	Inicializa(&Memoria, 32);
	Aloca(&Memoria, 8, NEXT_FIT);
	Inicializa(&Memoria, 16);

	VERIFICA(Memoria.ProximoId == 1);
	VERIFICA(Memoria.PonteiroNextFit == 0);
	VERIFICA(Memoria.NumBlocos == 1 && Memoria.Tamanho == 16);
	Finaliza(&Memoria);
}

int main(void)
{
	InitCriaUmUnicoBuracoZerado();
	InitComTamanhoZeroFalha();
	AlocacoesSeguidasOcupamOInicioDoBuraco();
	TodoAlgoritmoMoveOPonteiro();
	MemoriaCheiaRecusaSemConsumirId();
	NovoInitReiniciaIdsEPonteiro();

	return RESUMO_TESTES();
}
