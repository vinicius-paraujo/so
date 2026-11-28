# Exemplo de defrag do enunciado, opção OPT: um único buraco na posição que move menos bytes.
# Antes: id=1 @0 +10B e id=3 @18 +6B.
# k=1 e k=2 movem 6 B cada; no empate vale o maior k.
# Esperado: 1 bloco movido, 6 B; id=1 @0 +10B e id=3 @10 +6B (k=2).
init 64
alloc 10 first
alloc 8 first
alloc 6 first
freeid 2
show
defrag opt
show
