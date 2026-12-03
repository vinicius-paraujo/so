#include <stdlib.h>
#include <string.h>

#include "teste.h"
#include "layout.h"
#include "memoria.h"

// Sessão do enunciado: init 64; alloc 10 first; alloc 8 first; freeid 2; alloc 6 best; show
static void ExecutaSessao(MEMORIA *Memoria)
{
	IniciaMemoria(Memoria);
	Inicializa(Memoria, 64);
	Aloca(Memoria, 10, FIRST_FIT);
	Aloca(Memoria, 8, FIRST_FIT);
	LiberaPorId(Memoria, 2);
	Aloca(Memoria, 6, BEST_FIT);
}

static void BestFitOcupaOBuracoDoIdLiberadoEGanhaId3(void)
{
	MEMORIA Memoria;
	char Texto[256];

	ExecutaSessao(&Memoria);
	DescreveMemoria(&Memoria, 0, Texto, sizeof(Texto));

	VERIFICA(strcmp(Texto, "id=1 @0 +10B, id=3 @10 +6B, buraco @16 +48B") == 0);
	Finaliza(&Memoria);
}

static void AreaGuardaOsBlocosEZeraOsBuracos(void)
{
	MEMORIA Memoria;

	ExecutaSessao(&Memoria);

	VERIFICA(AreaContem(&Memoria, 0, 10, 1));
	VERIFICA(AreaContem(&Memoria, 10, 6, 3));
	VERIFICA(AreaContem(&Memoria, 16, 48, 0));
	Finaliza(&Memoria);
}

static void ShowReproduzASaidaDoEnunciado(void)
{
	MEMORIA Memoria;
	char Tracos[67], Ocupacao[67], Ids[67], Esperado[1024];

	memset(Tracos, '-', 66);
	Tracos[66] = '\0';
	snprintf(Ocupacao, sizeof(Ocupacao), "%.16s%.48s",
	         "################", "................................................................");
	snprintf(Ids, sizeof(Ids), "%.10s%.6s%.48s",
	         "1111111111", "333333", "................................................................");
	snprintf(Esperado, sizeof(Esperado),
	         "Mapa de Memória (64 bytes)\n"
	         "%s\n"
	         "[%s]\n"
	         "[%s]\n"
	         "%s\n"
	         "Blocos ativos: [id=1] @0 +10B (usado=10B) | [id=3] @10 +6B (usado=6B)\n"
	         "== Estatísticas ==\n"
	         "Tamanho total: 64 bytes\n"
	         "Ocupado: 16 bytes | Livre: 48 bytes\n"
	         "Buracos (fragmentação externa): 1\n"
	         "Maior buraco livre: 48 bytes\n"
	         "Uso efetivo: 25.00%%\n",
	         Tracos, Ocupacao, Ids, Tracos);

	ExecutaSessao(&Memoria);
	char *Texto = CapturaSaida(MostraMapa, &Memoria);

	VERIFICA(strcmp(Texto, Esperado) == 0);
	free(Texto);
	Finaliza(&Memoria);
}

int main(void)
{
	BestFitOcupaOBuracoDoIdLiberadoEGanhaId3();
	AreaGuardaOsBlocosEZeraOsBuracos();
	ShowReproduzASaidaDoEnunciado();

	return RESUMO_TESTES();
}
