#include <string.h>

#include "teste.h"
#include "layout.h"
#include "memoria.h"

// Exemplo de defrag do enunciado: 64 bytes com id=1 @0 +10B e id=3 @18 +6B
static void PreparaExemplo(MEMORIA *Memoria)
{
	IniciaMemoria(Memoria);
	Inicializa(Memoria, 64);
	Aloca(Memoria, 10, FIRST_FIT);
	Aloca(Memoria, 8, FIRST_FIT);
	Aloca(Memoria, 6, FIRST_FIT);
	LiberaPorId(Memoria, 2);
}

static void ExemploPartiDoEstadoDoEnunciado(void)
{
	MEMORIA Memoria;
	char Texto[256];

	PreparaExemplo(&Memoria);
	DescreveMemoria(&Memoria, 1, Texto, sizeof(Texto));

	VERIFICA(strcmp(Texto, "id=1 @0 +10B, id=3 @18 +6B") == 0);
	Finaliza(&Memoria);
}

// Confere o resultado, o estado final e se os bytes acompanharam os blocos
static void VerificaDefrag(OPCAO_DEFRAG Opcao, int BlocosMovidos, size_t BytesMovidos,
                           const char *Estado, size_t InicioId1, size_t InicioId3)
{
	MEMORIA Memoria;
	char Texto[256];

	PreparaExemplo(&Memoria);
	RESULTADO Resultado = Desfragmenta(&Memoria, Opcao);
	DescreveMemoria(&Memoria, 0, Texto, sizeof(Texto));

	VERIFICA(Resultado.Sucesso);
	VERIFICA(Resultado.BlocosMovidos == BlocosMovidos);
	VERIFICA(Resultado.BytesMovidos == BytesMovidos);
	VERIFICA(strcmp(Texto, Estado) == 0);
	VERIFICA(AreaContem(&Memoria, InicioId1, 10, 1));
	VERIFICA(AreaContem(&Memoria, InicioId3, 6, 3));

	Finaliza(&Memoria);
}

static void InitColaOsBlocosNoFim(void)
{
	VerificaDefrag(DEFRAG_INIT, 2, 16, "buraco @0 +48B, id=1 @48 +10B, id=3 @58 +6B", 48, 58);
}

static void EndColaOsBlocosNoInicio(void)
{
	VerificaDefrag(DEFRAG_END, 1, 6, "id=1 @0 +10B, id=3 @10 +6B, buraco @16 +48B", 0, 10);
}

// k = 1 e k = 2 custam 6 B; no empate vale o maior k, então o id=3 fica em @10, e não em @58
static void OptEscolheOMaiorKNoEmpate(void)
{
	VerificaDefrag(DEFRAG_OPT, 1, 6, "id=1 @0 +10B, id=3 @10 +6B, buraco @16 +48B", 0, 10);
}

static void DefragZeraOPonteiroDoNextFit(void)
{
	MEMORIA Memoria;

	PreparaExemplo(&Memoria);
	Aloca(&Memoria, 4, NEXT_FIT);
	Desfragmenta(&Memoria, DEFRAG_END);

	VERIFICA(Memoria.PonteiroNextFit == 0);
	Finaliza(&Memoria);
}

int main(void)
{
	ExemploPartiDoEstadoDoEnunciado();
	InitColaOsBlocosNoFim();
	EndColaOsBlocosNoInicio();
	OptEscolheOMaiorKNoEmpate();
	DefragZeraOPonteiroDoNextFit();

	return RESUMO_TESTES();
}
