# Revisão aprofundada (A-14) — achados

- **Responsável:** Marcos
- **Data:** 2026-11-29
- **Base de comparação:** enunciado (conferido também como imagem renderizada do PDF, não só pelo texto
  extraído), slides "Alocação de Memória", Maziero cap. 16.

## 1. Conformidade com o material — confirmada

| Item | Fonte | Situação |
|---|---|---|
| First, Best, Worst e Next Fit; desempate pelo menor endereço; bloco no início do buraco | Enunciado; slides; Maziero §16.3.1 | Conforme (`Memoria.java`) |
| Ids sequenciais, nunca reaproveitados; falha não consome id | Enunciado | Conforme |
| Mensagem de erro sem espaço contíguo | Enunciado | Texto idêntico |
| Coalescência na liberação | Enunciado; slides | Conforme |
| `defrag` INIT, END, OPT (empate → maior k); ponteiro zerado | Enunciado; Maziero §16.3.2 (Fig. 16.4) | Conforme |
| Estatísticas e uso efetivo com ponto decimal | Enunciado | Conforme |
| Sessão de exemplo | Enunciado | Mapa e estatísticas idênticos |
| Tabela do Next Fit na simulação visual | Enunciado | Passo 7 idêntico (id=5 @0 +6B, ponteiro @6, 81.25%) |

## 2. Achados

| ID | Achado | Gravidade | Proposta |
|---|---|---|---|
| R1 | A imagem do enunciado mostra **duas linhas em branco** entre a linha de traços e `Blocos ativos`. O programa não as imprime; a H09 foi decidida com base no texto extraído do PDF, que perde linhas em branco. | Média (saída comparada pelo professor) | Decidir se a saída do `show` reproduz as duas linhas em branco. |
| R2 | O `DECISOES.md` não menciona a divergência entre livro/slide e enunciado no Next Fit ("última área alocada **ou liberada**" × "liberar não move o ponteiro"), prevista na ADR-0006 §3.4. | Baixa | Acrescentar um parágrafo ao documento de decisões. |
| R3 | H03 (ids ≥ 10 no mapa) e H08 (algoritmos que movem o ponteiro do Next Fit) continuam decididas provisoriamente pela equipe. | Média | Perguntar ao professor. |
| R4 | Critério C1 (visual igual em qualquer sistema) **não é atendido**: `Font.MONOSPACED` é uma fonte lógica do Java; no Windows vira Courier New (com serifa, aparência datada, dígitos mal desenhados em tamanho pequeno), no Linux vira DejaVu Sans Mono. | Média | **Resolvido (2026-11-29):** fontes Inter (texto) e JetBrains Mono (código e números), licença SIL OFL 1.1, embutidas em `src/main/resources/fontes/` com `LICENCA.txt`; o `Tema` as carrega e cai nas fontes lógicas só se o arquivo faltar. Símbolos ausentes nas fontes novas trocados (↺ Reiniciar, ‖ Pausar, ⇥ Ir ao fim). `TemaTest` garante a origem das fontes e os símbolos dos botões. Arquivos copiados do runtime do IntelliJ instalado (`jbr/lib/fonts`), sem download. |

## 3. Acentos

| Ambiente | Resultado |
|---|---|
| Linux (WSL, `C.UTF-8`) | Corretos na CLI |
| Console do Windows (PowerShell, página de código 850) | Corretos na CLI |
| Interface gráfica (Windows) | Corretos |
| Saída do Windows redirecionada para arquivo ou pipe (por exemplo, Git Bash) | Corrompidos: sem console, o Java usa a página de código ANSI do Windows (1252). Comportamento padrão do Java; afeta apenas esse uso. Opcional: forçar UTF-8 quando a saída não for um console. |

## 4. Atraso na atualização da interface (Windows)

**Sintoma:** ao clicar em Avançar, a tela só mudava segundos depois; vários cliques apareciam de uma vez.

**Causa:** não estava no código da simulação (os cliques fazem pouco trabalho e o desenho leva milissegundos;
a troca de fonte também foi medida e descartada). No Windows, o Java copia a janela pronta para a tela pelo
Direct3D, e o driver da placa (AMD Radeon RX 580, na máquina testada) segurava a apresentação dos quadros.

**Correção (2026-11-29):** `System.setProperty("sun.java2d.d3d", "false")` na primeira linha do `main` da
simulação visual, antes de qualquer uso do AWT; a cópia passa a ser feita pelo GDI. Confirmado pelo Marcos
na máquina afetada. Em Linux e macOS a opção é ignorada.

## 5. Conformidade da simulação visual com o enunciado

Verificado em 2026-11-29 pelo código, pelos testes e por capturas do painel real em todos os tipos de
passo (alocação com buracos examinados, falha por falta de espaço, liberação com coalescência, Next Fit
e `defrag opt`).

| Exigência do enunciado | Onde está | Situação |
|---|---|---|
| Entrada por roteiro `.cmd`, mesma sintaxe da CLI; vazias, `#`, `show` e `stats` ignorados; cada comando é um passo | `SimulacaoPassoAPasso.passosDoRoteiro` | Atende |
| O mesmo roteiro roda na CLI com o mesmo resultado | mesmo `InterpretadorComandos`; teste `terminaNoMesmoEstadoQueACli` | Atende |
| Mapa da memória inteira com escala de endereços | `MapaMemoria` | Atende |
| Cada bloco com id, endereço e tamanho, cor distinta por bloco | rótulos no mapa; tabela "Blocos" com id, início, fim e tamanho; dica do mouse | Atende (em blocos estreitos o rótulo some do mapa, mas a tabela e a dica sempre mostram) |
| Buracos claramente diferentes | hachura cinza, sem cor de bloco | Atende |
| O que mudou: alocado/liberado, buracos unidos, blocos movidos | contornos "escolhido", "liberado / unido", "movido pelo defrag" + texto da explicação | Atende |
| No `alloc`, buraco escolhido e os examinados antes | contornos "examinado" e "escolhido" + texto ("Best Fit examinou 2 buracos...") | Atende |
| No Next Fit, marca do ponteiro | seta "ponteiro Next Fit @N" (mostrada quando o roteiro usa `next`) | Atende |
| Comando atual e "passo X de Y" | cabeçalho "PASSO 8 DE 10" + comando | Atende |
| Estatísticas do `stats` (ocupado, livre, buracos, maior buraco, uso efetivo) | cinco cartões | Atende |
| Mensagem de erro quando o `alloc` falha | faixa vermelha com o texto exato da CLI | Atende |
| Avançar | botão e → | Atende |
| Voltar restaura exatamente, com ids e ponteiro | histórico de cópias; teste `voltarRestauraExatamenteOEstadoAnteriorComIdsEPonteiro` | Atende |
| Reproduzir/Pausar, intervalo de x segundos com decimais (ex.: `0,5`) | campo "a cada"; `Intervalo` aceita vírgula ou ponto | Atende |
| Reprodução para no fim; avançar/voltar manual pausa | testes `reproducaoAvancaSozinhaEParaNoFim`, `avancarOuVoltarManualmentePausaAReproducao` | Atende |
| Reiniciar volta ao estado anterior ao primeiro comando | botão e Home | Atende |
| Usuário escolhe o arquivo de roteiro | "Abrir roteiro..." (`JFileChooser`) e arrastar | Atende |

**Observação de acabamento (não é requisito):** a lista do roteiro mantém o passo atual visível, mas
com a rolagem a primeira linha visível fica cortada pela metade.
