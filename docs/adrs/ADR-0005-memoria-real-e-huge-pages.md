# ADR-0005 — Memória real e obtenção por Huge Pages

- **Status:** Aceita
- **Data:** 2026-12-03
- **Relacionada a:** [ADR-0001](ADR-0001-fidelidade-ao-material.md)

## 1. Contexto

O simulador entregue ao Trinta não guarda bytes: a memória é apenas a lista de blocos. Nesse modelo,
Huge Pages não teriam nenhum efeito, porque nenhuma página é acessada. Para que o tamanho de página
influencie o tempo, a memória simulada precisa ser uma área real, e as operações precisam acessá-la.

O `hugetest.c` mostra as duas formas de obter memória que o professor quer comparar: `malloc`, que no
Linux entrega páginas de 4 KB, e `mmap` com `MAP_HUGETLB`, que entrega páginas de 2 MB reservadas pelo
sistema (`sysctl -w vm.nr_hugepages=...`).

## 2. Decisão

1. `init N` cria uma área real de N bytes; a estrutura de controle dos blocos continua fora dela.
2. A área é obtida por uma única função, `CriaArea(Tamanho)`, com duas implementações:
   - **normal:** `malloc`;
   - **Huge Pages:** `mmap(NULL, Tamanho, PROT_READ | PROT_WRITE, MAP_PRIVATE | MAP_ANONYMOUS | MAP_HUGETLB, -1, 0)`,
     com o tamanho arredondado para múltiplo de 2 MB.
3. As duas versões são **dois executáveis**, `simulador` e `simulador_huge`, compilados dos mesmos
   fontes. A única diferença é o arquivo de área ligado a cada um: `area_normal.c` ou `area_huge.c`,
   ambos com a mesma interface `area.h`. Todo o restante do simulador é idêntico.
4. As operações acessam a área: `alloc` preenche o bloco, a liberação zera o bloco e `defrag` move os
   bytes com `memmove`.
5. Se `MAP_HUGETLB` falhar, o programa termina com uma mensagem que indica como reservar Huge Pages.
   Não há troca silenciosa para páginas normais, que tornaria a comparação enganosa.

## 3. Alternativas consideradas

| Alternativa | Motivo da rejeição |
|---|---|
| Um executável com opção (`--huge`) | O enunciado fala em "duas versões"; dois programas tornam a comparação evidente na apresentação. |
| `#ifdef` dentro de um mesmo arquivo | Mistura as duas versões no mesmo trecho; dois arquivos de área deixam a diferença isolada e fácil de mostrar. |
| Huge Pages transparentes (`madvise(MADV_HUGEPAGE)`) | O kernel pode ou não atender; o `hugetest.c` usa reserva explícita, que garante a diferença. |
| Cabeçalhos de controle dentro da área | Não pedido; muda o desenho do simulador (ADR-0001). |
| Manter a memória apenas lógica | Huge Pages não teriam efeito mensurável. |

## 4. Consequências

- A diferença entre as versões fica em uma única função, fácil de mostrar na apresentação.
- Executar com Huge Pages exige configuração do sistema, documentada no README.
- O tamanho máximo da memória passa a depender da RAM e das Huge Pages reservadas.

## 5. Questões em aberto

1. ~~Preencher o bloco inteiro no `alloc` ou só tocar uma posição por página?~~ — **resolvida**: o
   bloco inteiro recebe o byte do seu id e o buraco fica zerado; os oráculos verificam isso.
