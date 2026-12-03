# Arquitetura — Trabalho 2 (Prof. Yuri Lenon)

> Documento vivo. Itens marcados com *(provisório)* dependem de ADR ou de confirmação.
> Princípio norteador: [ADR-0001 — Fidelidade ao material](adrs/ADR-0001-fidelidade-ao-material.md).
> Fontes normativas: enunciado (`spec-trab2.pdf`), `hugetest.c` (código do professor) e, como
> especificação do simulador, a "Atividade Prática — Alocação de Memória" do Prof. Fernando Trinta.

## 1. Requisitos (síntese do enunciado)

O enunciado tem três frases: reescrever o simulador de alocação "usando Huge Pages"; elaborar um teste
que imprima o tempo de execução normal e o tempo com Huge Pages; apresentar executando o teste nas
duas versões e mostrando a melhora, com o código em mãos.

| ID | Requisito | Fonte |
|---|---|---|
| R1 | Programa em C, no Linux, com `gcc` e `make`, nos mesmos padrões do Trabalho 1. | Decisão da equipe; Trabalho 1 |
| R2 | O simulador de alocação do Prof. Trinta reescrito: `init`, `alloc` (First, Best, Worst e Next Fit), `freeid`, `freeaddr`, `defrag init\|end\|opt`, `show` e `stats`, com as mesmas regras e mensagens. | Enunciado; atividade do Trinta |
| R3 | A memória simulada é uma área real de bytes, obtida do sistema de duas formas: páginas normais (4 KB) e Huge Pages (2 MB). | Enunciado; `hugetest.c` |
| R4 | As operações do simulador acessam essa área: os tempos dependem do tamanho de página. | Enunciado ("tempo de execução") |
| R5 | Um teste executa a mesma carga nas duas versões e imprime os dois tempos. | Enunciado; `hugetest.c` |
| R6 | A apresentação (cerca de 5 minutos, junto com o Trabalho 1) consiste em executar o teste e mostrar a melhora. | Enunciado; orientação em sala |

**Fora do escopo:** a simulação visual passo a passo e o documento de decisões do trabalho do Trinta.
O enunciado do Yuri pede apenas o simulador reescrito e o teste.

### 1.1 Por que Huge Pages muda o tempo

O processador traduz cada endereço lógico em físico consultando a tabela de páginas; para não
percorrê-la a cada acesso, guarda as traduções recentes na TLB (Maziero, §14.7.4, p. 176–177). A TLB
tem poucas entradas: com páginas de 4 KB, uma área de centenas de megabytes exige dezenas de milhares
de traduções, e a maioria dos acessos espalhados erra na TLB. Com páginas de 2 MB, a mesma área cabe em
algumas centenas de entradas. Há ainda o primeiro acesso: cada página nova gera uma falta de página, e
uma área de 212 MB tem cerca de 54 mil páginas de 4 KB, contra 106 de 2 MB. Maziero chama esse recurso
de superpáginas (§14.7.1, p. 171, nota 2).

### 1.2 Lacunas do enunciado (hipóteses a confirmar)

| ID | Lacuna | Hipótese provisória |
|---|---|---|
| H01 | "Duas versões": dois executáveis ou um com opção? | **Decidida:** dois executáveis, `simulador` e `simulador_huge`, dos mesmos fontes (ADR-0005). |
| H02 | O que o teste executa. | Uma carga fixa e repetível de comandos do próprio simulador, sobre uma memória grande, executada nas duas versões (ADR-0006). |
| H03 | Huge Pages indisponíveis (nenhuma página reservada no sistema). | O programa informa o erro e como reservá-las (`sysctl vm.nr_hugepages`), sem trocar silenciosamente para páginas normais. |
| H04 | `show` com memória de centenas de megabytes (o mapa do Trinta tem um caractere por byte). | **Decidida:** mapa por caractere apenas até um limite de tamanho; acima dele, só a lista de blocos e as estatísticas. |
| H05 | Simulação visual. | Não exigida pelo enunciado do Yuri. |

## 2. Visão geral

```
                 ┌──────────────── simulador ────────────────┐
comandos  ──►    │ interpretador (init, alloc, free..., defrag)│
(teclado ou      │            │                                │
 roteiro)        │            ▼                                │
                 │ núcleo: lista ordenada de BLOCO + algoritmos│
                 │            │ lê e escreve                   │
                 │            ▼                                │
                 │ área de memória real (N bytes)              │
                 │   simulador:      malloc (páginas de 4 KB)  │
                 │   simulador_huge: mmap + MAP_HUGETLB (2 MB) │
                 └─────────────────────────────────────────────┘

teste de desempenho: mesma carga → versão normal → tempo
                                 → versão Huge Pages → tempo
```

## 3. Componentes

### 3.1 Área de memória

Única parte que difere entre as versões. A interface `area.h` declara `CriaArea(Tamanho)`, que devolve
o endereço da área, e `LiberaArea`, que a devolve ao sistema. Há duas implementações: `area_normal.c`,
com `malloc`, e `area_huge.c`, com `mmap` e `MAP_PRIVATE | MAP_ANONYMOUS | MAP_HUGETLB`, exatamente
como no `hugetest.c`. Cada executável é ligado a uma delas (ADR-0005). O tamanho da área com Huge Pages é arredondado para múltiplo de 2 MB.

### 3.2 Núcleo do simulador

Tradução direta do simulador entregue ao Prof. Trinta. Cada bloco tem a estrutura de controle `BLOCO`
(`Inicio`, `Tamanho`, `Livre`, `Id`), mantida em um vetor ordenado por endereço que cobre a memória
inteira, com blocos ocupados e buracos juntos. Isso torna a coalescência direta, pois os vizinhos de um
bloco são as posições anterior e seguinte do vetor. A estrutura de controle fica fora da área de
memória: a área contém só os dados dos blocos.

| Operação | Efeito sobre a área real |
|---|---|
| `init N` | Cria a área de N bytes (ADR-0005) e a zera; libera a área anterior, se houver. |
| `alloc` | Escolhe o buraco pelo algoritmo e preenche os bytes do bloco. |
| `freeid` / `freeaddr` | Zera os bytes do bloco liberado e aplica a coalescência. |
| `defrag` | Move os bytes dos blocos com `memmove`, para os destinos calculados pelo mesmo `k` do trabalho do Trinta. |
| `show` / `stats` | Só leem a estrutura de controle. |

### 3.3 Interpretador e linha de comando

Mesma sintaxe e mensagens do trabalho do Trinta. O programa aceita a sessão interativa e a execução de
um roteiro. O mesmo `main` gera dois executáveis: `simulador` (páginas normais) e `simulador_huge`.

### 3.4 Teste de desempenho

Programa próprio que gera uma carga fixa (sequência de `alloc`, `free` e `defrag` com semente fixa
sobre uma memória grande) e imprime o tempo e as estatísticas finais. Também tem duas versões,
`teste_desempenho` e `teste_desempenho_huge`; `make desempenho` executa as duas em sequência, no formato do
`hugetest.c` (ADR-0006).

## 4. Estrutura de diretórios

```
trabalho-yuri-2/
├── docs/                    board.md, architecture.md, adrs/ (não entregue)
├── src/
│   ├── nucleo/              o simulador do Trinta, igual nas duas versões
│   │   └── memoria.c / .h     BLOCO, vetor de blocos, algoritmos, liberação, defrag, estatísticas
│   ├── area/                obtenção da memória real: a única diferença entre as versões
│   │   ├── area.h             interface comum
│   │   ├── area_normal.c      malloc (páginas de 4 KB)
│   │   └── area_huge.c        mmap + MAP_HUGETLB (2 MB)
│   ├── simulador/           linha de comando
│   │   ├── comandos.c / .h    interpretação de uma linha de comando
│   │   └── simulador.c        main: sessão interativa ou roteiro
│   └── desempenho/          teste de desempenho
│       └── desempenho.c       main: carga fixa, tempo e estatísticas finais
├── roteiros/                roteiros de exemplo do trabalho do Trinta
├── tests/                   teste.h, layout.h e testes (ADR-0002)
├── Makefile                 alvos: (padrão: os quatro executáveis), test, desempenho, clean
└── README.md
```

A divisão segue as responsabilidades, como no Trabalho 1: `nucleo/` não sabe de onde vem a memória;
`area/` concentra a diferença entre as versões; `simulador/` e `desempenho/` são os dois programas.
Os `#include` usam apenas o nome do arquivo, resolvido pelas opções `-I` do `Makefile`. Os
executáveis ficam na raiz.

## 5. Riscos técnicos conhecidos

| Risco | Mitigação |
|---|---|
| `mmap` com `MAP_HUGETLB` falha se o sistema não tiver Huge Pages reservadas. | Mensagem com o comando de reserva; README explica a configuração (H03). |
| A versão normal pode receber Huge Pages transparentes do kernel (THP), escondendo a diferença. | `area_normal.c` aplica `madvise(MADV_NOHUGEPAGE)` à área. |
| Carga dominada por cópia ou percurso sequencial mede largura de banda, não a TLB. | Acessos em páginas sorteadas de toda a área (ADR-0007). |
| Variação entre execuções. | Medição só depois do `init`, sementes fixas e menor tempo de três execuções (ADR-0007). |
