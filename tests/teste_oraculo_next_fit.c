#include <stdlib.h>
#include <string.h>

#include "teste.h"
#include "layout.h"
#include "memoria.h"

// 1 se a alocação deu certo e produziu o bloco descrito
static int AlocouComo(RESULTADO Resultado, const char *Esperado)
{
	char Texto[64];

	if(!Resultado.Sucesso)
		return 0;

	DescreveBloco(Resultado.Bloco, Texto, sizeof(Texto));
	return strcmp(Texto, Esperado) == 0;
}

// Tabela do Next Fit do enunciado, memória de 32 bytes, com o ponteiro a cada passo
static void ReproduzATabelaPassoAPasso(void)
{
	MEMORIA Memoria;
	char Texto[256];

	IniciaMemoria(&Memoria);
	Inicializa(&Memoria, 32);
	DescreveMemoria(&Memoria, 0, Texto, sizeof(Texto));
	VERIFICA(strcmp(Texto, "buraco @0 +32B") == 0);
	VERIFICA(Memoria.PonteiroNextFit == 0);

	VERIFICA(AlocouComo(Aloca(&Memoria, 8, NEXT_FIT), "id=1 @0 +8B"));
	VERIFICA(Memoria.PonteiroNextFit == 8);

	VERIFICA(AlocouComo(Aloca(&Memoria, 8, NEXT_FIT), "id=2 @8 +8B"));
	VERIFICA(Memoria.PonteiroNextFit == 16);

	VERIFICA(AlocouComo(Aloca(&Memoria, 8, NEXT_FIT), "id=3 @16 +8B"));
	VERIFICA(Memoria.PonteiroNextFit == 24);

	VERIFICA(LiberaPorId(&Memoria, 1).Sucesso);
	VERIFICA(Memoria.PonteiroNextFit == 24);

	VERIFICA(AlocouComo(Aloca(&Memoria, 4, NEXT_FIT), "id=4 @24 +4B"));
	VERIFICA(Memoria.PonteiroNextFit == 28);

	// O buraco @28 +4B não comporta 6 bytes: a busca volta ao início e usa @0 +8B
	VERIFICA(AlocouComo(Aloca(&Memoria, 6, NEXT_FIT), "id=5 @0 +6B"));
	VERIFICA(Memoria.PonteiroNextFit == 6);

	DescreveMemoria(&Memoria, 1, Texto, sizeof(Texto));
	VERIFICA(strcmp(Texto, "id=5 @0 +6B, id=2 @8 +8B, id=3 @16 +8B, id=4 @24 +4B") == 0);
	VERIFICA(AreaContem(&Memoria, 0, 6, 5));
	VERIFICA(AreaContem(&Memoria, 6, 2, 0));

	Finaliza(&Memoria);
}

static void EstatisticasDoEstadoFinal(void)
{
	MEMORIA Memoria;
	const char *Esperado =
		"== Estatísticas ==\n"
		"Tamanho total: 32 bytes\n"
		"Ocupado: 26 bytes | Livre: 6 bytes\n"
		"Buracos (fragmentação externa): 2\n"
		"Maior buraco livre: 4 bytes\n"
		"Uso efetivo: 81.25%\n";

	IniciaMemoria(&Memoria);
	Inicializa(&Memoria, 32);
	Aloca(&Memoria, 8, NEXT_FIT);
	Aloca(&Memoria, 8, NEXT_FIT);
	Aloca(&Memoria, 8, NEXT_FIT);
	LiberaPorId(&Memoria, 1);
	Aloca(&Memoria, 4, NEXT_FIT);
	Aloca(&Memoria, 6, NEXT_FIT);

	char *Texto = CapturaSaida(MostraEstatisticas, &Memoria);
	VERIFICA(strcmp(Texto, Esperado) == 0);

	free(Texto);
	Finaliza(&Memoria);
}

// Na mesma sequência, o First Fit usaria @0 no passo 6 e @24 no passo 7
static void FirstFitUsariaOutrosBuracos(void)
{
	MEMORIA Memoria;

	IniciaMemoria(&Memoria);
	Inicializa(&Memoria, 32);
	Aloca(&Memoria, 8, FIRST_FIT);
	Aloca(&Memoria, 8, FIRST_FIT);
	Aloca(&Memoria, 8, FIRST_FIT);
	LiberaPorId(&Memoria, 1);

	VERIFICA(AlocouComo(Aloca(&Memoria, 4, FIRST_FIT), "id=4 @0 +4B"));
	VERIFICA(AlocouComo(Aloca(&Memoria, 6, FIRST_FIT), "id=5 @24 +6B"));

	Finaliza(&Memoria);
}

int main(void)
{
	ReproduzATabelaPassoAPasso();
	EstatisticasDoEstadoFinal();
	FirstFitUsariaOutrosBuracos();

	return RESUMO_TESTES();
}
