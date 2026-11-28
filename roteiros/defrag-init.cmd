# Exemplo de defrag do enunciado, opção INIT: espaço livre no início, blocos colados no fim.
# Antes: id=1 @0 +10B e id=3 @18 +6B.
# Esperado: 2 blocos movidos, 16 B; id=1 @48 +10B e id=3 @58 +6B.
init 64
alloc 10 first
alloc 8 first
alloc 6 first
freeid 2
show
defrag init
show
