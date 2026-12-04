# Trabalho 2 — Simulador de Alocação de Memória com Huge Pages

## Executar o teste

```bash
git clone -b trabalho-yuri-2 https://github.com/vinicius-paraujo/so trabalho2
cd trabalho2
sudo sysctl -w vm.nr_hugepages=128
make desempenho
```

Saída esperada (os tempos variam conforme a máquina):

```
Tempo com páginas de 4 KB: 2.367 s
...
Tempo com Huge Pages de 2 MB: 2.176 s
...
```

As estatísticas impressas abaixo de cada tempo são iguais nas duas versões: só muda o tamanho da
página da memória simulada.

## Requisitos

Linux com `gcc`, `make` e `git`.

## O que o teste faz

O mesmo simulador é compilado em duas versões, que diferem apenas em como a memória simulada
(200 MB) é obtida:

| Executável | Memória | Arquivo |
|---|---|---|
| `teste_desempenho` | `malloc`, páginas de 4 KB | `src/area/area_normal.c` |
| `teste_desempenho_huge` | `mmap` com `MAP_HUGETLB`, páginas de 2 MB | `src/area/area_huge.c` |

Cada versão executa a mesma sequência de 2000 operações (`alloc` com First, Best, Worst e Next Fit,
`freeid` e `defrag`), com acessos aos blocos alocados após cada operação, e imprime o menor tempo
de três execuções.

## Usar o simulador

```bash
make
./simulador roteiros/sessao-exemplo.cmd        # páginas de 4 KB
./simulador_huge roteiros/sessao-exemplo.cmd   # Huge Pages
./simulador                                    # sessão interativa (Ctrl+D encerra)
```

Comandos: `init <tamanho>`, `alloc <tamanho> <first|best|worst|next>`, `freeid <id>`,
`freeaddr <endereço>`, `show`, `stats` e `defrag <init|end|opt>`. Linhas em branco e iniciadas por
`#` são ignoradas nos roteiros. O mapa do `show` (um caractere por byte) só é desenhado para
memórias de até 256 bytes.

## Huge Pages

`make desempenho` precisa de 100 Huge Pages livres. Para conferir:

```bash
grep Huge /proc/meminfo
```

Se `HugePages_Free` for menor que 100, o programa avisa e indica o comando de reserva. Para devolver
a memória reservada ao sistema:

```bash
sudo sysctl -w vm.nr_hugepages=0
```

## Outros comandos

```bash
make         # compila os executáveis
make test    # executa os testes
make clean   # remove os arquivos gerados
```
