#include <string.h>

#include "teste.h"
#include "layout.h"
#include "memoria.h"

static void VerificaEstado(MEMORIA *Memoria, const char *Esperado)
{
	char Texto[256];

	DescreveMemoria(Memoria, 0, Texto, sizeof(Texto));
	VERIFICA(strcmp(Texto, Esperado) == 0);
}

// Três blocos separados por buracos: id=1 @4 +6B, id=3 @16 +4B, id=5 @26 +3B em 32 bytes
static void PreparaBlocosEspalhados(MEMORIA *Memoria)
{
	IniciaMemoria(Memoria);
	Inicializa(Memoria, 32);
	Aloca(Memoria, 4, FIRST_FIT);
	Aloca(Memoria, 6, FIRST_FIT);
	Aloca(Memoria, 6, FIRST_FIT);
	Aloca(Memoria, 4, FIRST_FIT);
	Aloca(Memoria, 6, FIRST_FIT);
	Aloca(Memoria, 3, FIRST_FIT);
	LiberaPorId(Memoria, 1);
	LiberaPorId(Memoria, 3);
	LiberaPorId(Memoria, 5);
}

// Blocos que se sobrepõem à posição de destino precisam chegar com os bytes intactos
static void EndMoveBytesSemSobrescrever(void)
{
	MEMORIA Memoria;

	PreparaBlocosEspalhados(&Memoria);
	VerificaEstado(&Memoria, "buraco @0 +4B, id=2 @4 +6B, buraco @10 +6B, id=4 @16 +4B, buraco @20 +6B, id=6 @26 +3B, buraco @29 +3B");

	RESULTADO Resultado = Desfragmenta(&Memoria, DEFRAG_END);

	VERIFICA(Resultado.BlocosMovidos == 3 && Resultado.BytesMovidos == 13);
	VerificaEstado(&Memoria, "id=2 @0 +6B, id=4 @6 +4B, id=6 @10 +3B, buraco @13 +19B");
	VERIFICA(AreaContem(&Memoria, 0, 6, 2));
	VERIFICA(AreaContem(&Memoria, 6, 4, 4));
	VERIFICA(AreaContem(&Memoria, 10, 3, 6));
	VERIFICA(AreaContem(&Memoria, 13, 19, 0));
	Finaliza(&Memoria);
}

static void InitMoveBytesSemSobrescrever(void)
{
	MEMORIA Memoria;

	PreparaBlocosEspalhados(&Memoria);
	Desfragmenta(&Memoria, DEFRAG_INIT);

	VerificaEstado(&Memoria, "buraco @0 +19B, id=2 @19 +6B, id=4 @25 +4B, id=6 @29 +3B");
	VERIFICA(AreaContem(&Memoria, 0, 19, 0));
	VERIFICA(AreaContem(&Memoria, 19, 6, 2));
	VERIFICA(AreaContem(&Memoria, 25, 4, 4));
	VERIFICA(AreaContem(&Memoria, 29, 3, 6));
	Finaliza(&Memoria);
}

// Já compactada no início: END não move nada
static void MemoriaJaCompactadaNaoMove(void)
{
	MEMORIA Memoria;

	IniciaMemoria(&Memoria);
	Inicializa(&Memoria, 32);
	Aloca(&Memoria, 8, FIRST_FIT);
	RESULTADO Resultado = Desfragmenta(&Memoria, DEFRAG_END);

	VERIFICA(Resultado.Sucesso && Resultado.BlocosMovidos == 0 && Resultado.BytesMovidos == 0);
	VerificaEstado(&Memoria, "id=1 @0 +8B, buraco @8 +24B");
	Finaliza(&Memoria);
}

static void MemoriaCheiaNaoGanhaBuraco(void)
{
	MEMORIA Memoria;

	IniciaMemoria(&Memoria);
	Inicializa(&Memoria, 16);
	Aloca(&Memoria, 16, FIRST_FIT);
	Desfragmenta(&Memoria, DEFRAG_OPT);

	VerificaEstado(&Memoria, "id=1 @0 +16B");
	Finaliza(&Memoria);
}

static void MemoriaVaziaContinuaUmBuraco(void)
{
	MEMORIA Memoria;

	IniciaMemoria(&Memoria);
	Inicializa(&Memoria, 16);
	Desfragmenta(&Memoria, DEFRAG_INIT);

	VerificaEstado(&Memoria, "buraco @0 +16B");
	Finaliza(&Memoria);
}

int main(void)
{
	EndMoveBytesSemSobrescrever();
	InitMoveBytesSemSobrescrever();
	MemoriaJaCompactadaNaoMove();
	MemoriaCheiaNaoGanhaBuraco();
	MemoriaVaziaContinuaUmBuraco();

	return RESUMO_TESTES();
}
