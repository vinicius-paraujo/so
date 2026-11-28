# Exemplo de defrag do enunciado, opção END: blocos colados no início, espaço livre no fim.
# Antes: id=1 @0 +10B e id=3 @18 +6B.
# Esperado: 1 bloco movido, 6 B; id=1 @0 +10B e id=3 @10 +6B.
init 64
alloc 10 first
alloc 8 first
alloc 6 first
freeid 2
show
defrag end
show
