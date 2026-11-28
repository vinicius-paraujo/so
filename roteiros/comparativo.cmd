# Comparação dos quatro algoritmos: o mesmo cenário quatro vezes, trocando só o algoritmo.
#
# Cenário (memória de 64 bytes): seis blocos alocados em sequência e três liberados, deixando os
# buracos @0 +8B, @12 +20B, @36 +6B e @48 +16B, com o ponteiro do Next Fit em @48.
# Enquanto só existe um buraco, os quatro algoritmos alocam no mesmo lugar; a diferença aparece
# no último pedido, de 5 bytes (id=7):
#
#   First Fit -> @0   primeiro buraco que comporta
#   Best Fit  -> @36  menor buraco que comporta (6 bytes)
#   Worst Fit -> @12  maior buraco (20 bytes)
#   Next Fit  -> @48  primeiro buraco a partir do ponteiro

# --- First Fit ---
init 64
alloc 8 first
alloc 4 first
alloc 20 first
alloc 4 first
alloc 6 first
alloc 6 first
freeid 1
freeid 3
freeid 5
alloc 5 first
show

# --- Best Fit ---
init 64
alloc 8 best
alloc 4 best
alloc 20 best
alloc 4 best
alloc 6 best
alloc 6 best
freeid 1
freeid 3
freeid 5
alloc 5 best
show

# --- Worst Fit ---
init 64
alloc 8 worst
alloc 4 worst
alloc 20 worst
alloc 4 worst
alloc 6 worst
alloc 6 worst
freeid 1
freeid 3
freeid 5
alloc 5 worst
show

# --- Next Fit ---
init 64
alloc 8 next
alloc 4 next
alloc 20 next
alloc 4 next
alloc 6 next
alloc 6 next
freeid 1
freeid 3
freeid 5
alloc 5 next
show
