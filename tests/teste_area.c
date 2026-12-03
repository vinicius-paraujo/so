#include <string.h>

#include "teste.h"
#include "area.h"

static void AreaNormalPermiteLerEEscreverTodosOsBytes(void)
{
	size_t Tamanho = 3 * 1024 * 1024 + 7;
	unsigned char *Area = CriaArea(Tamanho);

	VERIFICA(Area != NULL);
	if(Area == NULL)
		return;

	memset(Area, 0xAB, Tamanho);
	VERIFICA(Area[0] == 0xAB);
	VERIFICA(Area[Tamanho - 1] == 0xAB);

	LiberaArea(Area, Tamanho);
}

int main(void)
{
	AreaNormalPermiteLerEEscreverTodosOsBytes();

	return RESUMO_TESTES();
}
