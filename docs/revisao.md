# Revisão aprofundada (P-13) — achados

- **Responsável:** Marcos
- **Data:** 2026-11-29
- **Base de comparação:** enunciado (conferido também como imagem renderizada do PDF), slides
  "Paginação", Maziero cap. 17.

## 1. Conformidade com o material — confirmada

| Item | Fonte | Situação |
|---|---|---|
| Laço comum: menor frame livre, evicção só com frames cheios, escrita só com M = 1 | Enunciado | Conforme (`Simulador.java`) |
| Desempate comum pela carga mais antiga | Enunciado | Conforme (`Escolha.java`) |
| FIFO, LRU, Ótimo (sem acesso futuro primeiro) | Enunciado; slides; Maziero §17.3 | Conforme |
| Clock: ponteiro inicia no frame 0, só move em evicções, avança após a troca | Enunciado; Maziero §17.4.1 | Conforme |
| NRU: classe 2·R + M, zeragem do R a cada 4 referências | Enunciado; Maziero §17.4.2 | Conforme |
| LFU/MFU: contador desde a carga, reiniciado na evicção | Enunciado | Conforme |
| Formato do resumo (`frame_ids:   0   1   2`) e do verbose (dois espaços) | Enunciado (imagem) | **Idêntico** — o alinhamento em colunas está no próprio enunciado |
| Formato do `.trace` (`7`, `0 R`, `1 W`) | Enunciado (imagem) | Aceita letra colada ou separada |
| Análise de Belady no `DECISOES.md` | Enunciado; Maziero §17.6 | Presente, com algoritmos de pilha |
| Tabela frames × referências da simulação visual | Slides FIFO/LRU/Ótimo | Mesmo formato das tabelas do professor; FIFO 3 frames = 15 faltas |

## 2. Achados

| ID | Achado | Gravidade | Proposta |
|---|---|---|---|
| R1 | H02 a H05 (frames vazios no conjunto final, linhas inválidas, mensagens de erro, maiúsculas) estão "implementadas, a confirmar pela equipe". | Baixa | Confirmar em equipe. |
| R2 | Critério C1 não atendido pelo mesmo motivo da alocação: `Font.MONOSPACED` vira Courier New no Windows e DejaVu Sans Mono no Linux; dígitos pequenos da tabela ficam mal desenhados no Windows. | Média | **Resolvido (2026-11-29):** fontes Inter (texto) e JetBrains Mono (código e números), licença SIL OFL 1.1, embutidas em `src/main/resources/fontes/` com `LICENCA.txt`; o `Tema` as carrega e cai nas fontes lógicas só se o arquivo faltar. Símbolos ausentes nas fontes novas trocados (↺ Reiniciar, ‖ Pausar, ⇥ Ir ao fim). `TemaTest` garante a origem das fontes e os símbolos dos botões. Arquivos copiados do runtime do IntelliJ instalado (`jbr/lib/fonts`), sem download. |
| R3 | `Algoritmo:` imprime `OPT`; enunciado e slides chamam o algoritmo de "Ótimo" (o valor do argumento é `opt`). | Baixa | Manter `OPT` (H06) ou trocar por `ÓTIMO`/`OTIMO`; decisão da equipe. |

## 3. Acentos

Mesmo resultado da alocação: corretos no Linux, no console do Windows e na interface gráfica;
corrompidos apenas com a saída do Windows redirecionada para arquivo ou pipe.

## 4. Atraso na atualização da interface (Windows)

**Sintoma:** ao clicar em Avançar, a tela só mudava segundos depois; vários cliques apareciam de uma vez.

**Causa:** não estava no código da simulação (os cliques fazem pouco trabalho e o desenho leva milissegundos;
a troca de fonte também foi medida e descartada). No Windows, o Java copia a janela pronta para a tela pelo
Direct3D, e o driver da placa (AMD Radeon RX 580, na máquina testada) segurava a apresentação dos quadros.

**Correção (2026-11-29):** `System.setProperty("sun.java2d.d3d", "false")` na primeira linha do `main` da
simulação visual, antes de qualquer uso do AWT; a cópia passa a ser feita pelo GDI. Confirmado pelo Marcos
na máquina afetada. Em Linux e macOS a opção é ignorada.

## 5. Conformidade da simulação visual (bônus) com o enunciado

Verificado em 2026-11-29 pelo código, pelos testes e por capturas do painel real: NRU com
`escritas.trace`, Clock com `silberschatz2001.trace`, comparação FIFO 3 × 4 frames com `belady.trace` e
um traço de 60 referências com R/W e 6 frames.

| Exigência do enunciado | Onde está | Situação |
|---|---|---|
| Mostrar, a cada referência, o estado de todos os frames | tabela frames × referências (mesmo formato das tabelas dos slides) | Atende |
| Destacar acerto ou falta | linha "Resultado" (`F` vermelho / ✓ verde) | Atende |
| Em falta, qual página entrou e qual saiu | contorno azul na página que entrou; linha "Saiu"; `↓` quando saiu com escrita em disco | Atende |
| Avançar um passo por vez | botão e → | Atende |
| Voltar (de preferência) | botão e ← | Atende |
| Executar tudo de uma vez | "Ir ao fim" e End | Atende |
| Qualquer algoritmo | seletor com os sete algoritmos | Atende |
| Qualquer número de frames | campo de 1 a 64 | Atende |
| Qualquer `.trace` do usuário | "Abrir traço..." e arrastar o arquivo | Atende |
| Mesmo resultado da CLI | mesmo `Simulador`; traço de 60 referências: 24 faltas, 18 evicções, 11 escritas nos dois | Atende |

**Além do pedido:** bits R e M por página (Clock e NRU), marca do ponteiro do Clock, explicação textual
de cada decisão, métricas parciais e comparação lado a lado com aviso de anomalia de Belady
(FIFO 3 frames = 9 faltas; 4 frames = 10).

**Traços longos:** a tabela rola horizontalmente e acompanha o passo atual, com os rótulos dos frames
fixos à esquerda.
