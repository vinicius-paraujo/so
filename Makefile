CC     = gcc
# Cada subdiretório de src/ é um diretório de cabeçalhos: os #include usam só o nome do arquivo
CFLAGS = -Wall -Wextra -std=gnu11 -O2 -g -Isrc/nucleo -Isrc/area -Isrc/simulador

# As duas versões de cada programa diferem apenas no arquivo que obtém a área de memória
AREA_NORMAL = src/area/area_normal.c
AREA_HUGE   = src/area/area_huge.c

# Fontes comuns: o núcleo e o simulador, exceto o main de simulador.c
NUCLEO     = $(wildcard src/nucleo/*.c) $(filter-out src/simulador/simulador.c,$(wildcard src/simulador/*.c))
CABECALHOS = $(wildcard src/*/*.h)
TESTES     = $(patsubst tests/%.c,build/tests/%,$(wildcard tests/teste_*.c))

PROGRAMAS = simulador simulador_huge teste_desempenho teste_desempenho_huge

.PHONY: all test desempenho clean

all: $(PROGRAMAS)

simulador: src/simulador/simulador.c $(NUCLEO) $(AREA_NORMAL) $(CABECALHOS)
	$(CC) $(CFLAGS) src/simulador/simulador.c $(NUCLEO) $(AREA_NORMAL) -o $@

simulador_huge: src/simulador/simulador.c $(NUCLEO) $(AREA_HUGE) $(CABECALHOS)
	$(CC) $(CFLAGS) src/simulador/simulador.c $(NUCLEO) $(AREA_HUGE) -o $@

teste_desempenho: src/desempenho/desempenho.c $(NUCLEO) $(AREA_NORMAL) $(CABECALHOS)
	$(CC) $(CFLAGS) src/desempenho/desempenho.c $(NUCLEO) $(AREA_NORMAL) -o $@

teste_desempenho_huge: src/desempenho/desempenho.c $(NUCLEO) $(AREA_HUGE) $(CABECALHOS)
	$(CC) $(CFLAGS) src/desempenho/desempenho.c $(NUCLEO) $(AREA_HUGE) -o $@

# Os testes de corretude usam a área normal, que não depende da configuração do sistema
build/tests/%: tests/%.c $(wildcard tests/*.h) $(NUCLEO) $(AREA_NORMAL) $(CABECALHOS)
	@mkdir -p build/tests
	$(CC) $(CFLAGS) $< $(NUCLEO) $(AREA_NORMAL) -o $@

test: $(TESTES)
	@echo "Executando testes:"
	@for t in $(TESTES); do ./$$t || exit 1; done

desempenho: teste_desempenho teste_desempenho_huge
	@./teste_desempenho
	@./teste_desempenho_huge

clean:
	rm -rf build $(PROGRAMAS)
