#include <stdio.h>
#include <sys/mman.h>

#include "area.h"

#define TAMANHO_HUGE_PAGE (2 * 1024 * 1024)

const char *const DescricaoArea = "Huge Pages de 2 MB";

// O mmap com MAP_HUGETLB só aceita múltiplos do tamanho da Huge Page
static size_t ArredondaParaHugePage(size_t Tamanho)
{
	return (Tamanho + TAMANHO_HUGE_PAGE - 1) / TAMANHO_HUGE_PAGE * TAMANHO_HUGE_PAGE;
}

void *CriaArea(size_t Tamanho)
{
	size_t Paginas = ArredondaParaHugePage(Tamanho) / TAMANHO_HUGE_PAGE;
	void  *Area = mmap(NULL, ArredondaParaHugePage(Tamanho), PROT_READ | PROT_WRITE,
	                   MAP_PRIVATE | MAP_ANONYMOUS | MAP_HUGETLB, -1, 0);

	// Sem Huge Pages reservadas o kernel recusa; não há troca para páginas normais,
	// para que a comparação de tempos não fique enganosa
	if(Area == MAP_FAILED)
	{
		fprintf(stderr, "Erro: não foi possível obter %zu Huge Pages de 2 MB.\n", Paginas);
		fprintf(stderr, "Reserve-as com: sudo sysctl -w vm.nr_hugepages=%zu\n", Paginas);
		fprintf(stderr, "Confira com: grep Huge /proc/meminfo\n");
		return NULL;
	}

	return Area;
}

void LiberaArea(void *Area, size_t Tamanho)
{
	if(Area != NULL)
		munmap(Area, ArredondaParaHugePage(Tamanho));
}
