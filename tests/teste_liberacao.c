#include <string.h>

#include "teste.h"
#include "layout.h"
#include "memoria.h"

// 32 bytes com quatro blocos de 8: id=1 @0, id=2 @8, id=3 @16, id=4 @24
static void PreparaQuatroBlocos(MEMORIA *Memoria)
{
	IniciaMemoria(Memoria);
	Inicializa(Memoria, 32);
	for(int i = 0; i < 4; i++)
		Aloca(Memoria, 8, FIRST_FIT);
}

static void VerificaEstado(MEMORIA *Memoria, const char *Esperado)
{
	char Texto[256];

	DescreveMemoria(Memoria, 0, Texto, sizeof(Texto));
	VERIFICA(strcmp(Texto, Esperado) == 0);
}

static void FreeidLiberaEZeraOBloco(void)
{
	MEMORIA Memoria;

	PreparaQuatroBlocos(&Memoria);
	RESULTADO Resultado = LiberaPorId(&Memoria, 2);

	VERIFICA(Resultado.Sucesso && Resultado.Bloco.Id == 2);
	VerificaEstado(&Memoria, "id=1 @0 +8B, buraco @8 +8B, id=3 @16 +8B, id=4 @24 +8B");
	VERIFICA(AreaContem(&Memoria, 8, 8, 0));
	VERIFICA(AreaContem(&Memoria, 0, 8, 1));
	Finaliza(&Memoria);
}

static void FreeaddrLiberaPeloInicio(void)
{
	MEMORIA Memoria;

	PreparaQuatroBlocos(&Memoria);
	RESULTADO Resultado = LiberaPorEndereco(&Memoria, 16);

	VERIFICA(Resultado.Sucesso && Resultado.Bloco.Id == 3);
	VerificaEstado(&Memoria, "id=1 @0 +8B, id=2 @8 +8B, buraco @16 +8B, id=4 @24 +8B");
	Finaliza(&Memoria);
}

static void UneComOBuracoAnterior(void)
{
	MEMORIA Memoria;

	PreparaQuatroBlocos(&Memoria);
	LiberaPorId(&Memoria, 2);
	LiberaPorId(&Memoria, 3);

	VerificaEstado(&Memoria, "id=1 @0 +8B, buraco @8 +16B, id=4 @24 +8B");
	Finaliza(&Memoria);
}

static void UneComOBuracoSeguinte(void)
{
	MEMORIA Memoria;

	PreparaQuatroBlocos(&Memoria);
	LiberaPorId(&Memoria, 3);
	LiberaPorId(&Memoria, 2);

	VerificaEstado(&Memoria, "id=1 @0 +8B, buraco @8 +16B, id=4 @24 +8B");
	Finaliza(&Memoria);
}

static void UneOsDoisVizinhos(void)
{
	MEMORIA Memoria;

	PreparaQuatroBlocos(&Memoria);
	LiberaPorId(&Memoria, 1);
	LiberaPorId(&Memoria, 3);
	LiberaPorId(&Memoria, 2);

	VerificaEstado(&Memoria, "buraco @0 +24B, id=4 @24 +8B");
	VERIFICA(QuantidadeBuracos(&Memoria) == 1);
	Finaliza(&Memoria);
}

static void IdInexistenteEhErroSemAlterarNada(void)
{
	MEMORIA Memoria;

	PreparaQuatroBlocos(&Memoria);
	LiberaPorId(&Memoria, 2);
	RESULTADO Resultado = LiberaPorId(&Memoria, 2);

	VERIFICA(!Resultado.Sucesso);
	VERIFICA(strcmp(Resultado.Mensagem, "Erro: não existe bloco alocado com id 2") == 0);
	VerificaEstado(&Memoria, "id=1 @0 +8B, buraco @8 +8B, id=3 @16 +8B, id=4 @24 +8B");
	Finaliza(&Memoria);
}

// Endereço dentro de um bloco ou no início de um buraco não é o início de um bloco alocado
static void EnderecoQueNaoEhInicioEhErro(void)
{
	MEMORIA Memoria;

	PreparaQuatroBlocos(&Memoria);
	LiberaPorId(&Memoria, 2);

	VERIFICA(!LiberaPorEndereco(&Memoria, 4).Sucesso);
	VERIFICA(!LiberaPorEndereco(&Memoria, 8).Sucesso);
	VERIFICA(strcmp(LiberaPorEndereco(&Memoria, 4).Mensagem,
	                "Erro: o endereço 4 não é o início de um bloco alocado") == 0);
	VERIFICA(AreaContem(&Memoria, 0, 8, 1));
	Finaliza(&Memoria);
}

static void LiberarNaoMoveOPonteiro(void)
{
	MEMORIA Memoria;

	PreparaQuatroBlocos(&Memoria);
	LiberaPorId(&Memoria, 4);

	VERIFICA(Memoria.PonteiroNextFit == 32);
	Finaliza(&Memoria);
}

int main(void)
{
	FreeidLiberaEZeraOBloco();
	FreeaddrLiberaPeloInicio();
	UneComOBuracoAnterior();
	UneComOBuracoSeguinte();
	UneOsDoisVizinhos();
	IdInexistenteEhErroSemAlterarNada();
	EnderecoQueNaoEhInicioEhErro();
	LiberarNaoMoveOPonteiro();

	return RESUMO_TESTES();
}
