#include <stdlib.h>
#include <string.h>

#include "area.h"
#include "memoria.h"

void IniciaMemoria(MEMORIA *Memoria)
{
	memset(Memoria, 0, sizeof(*Memoria));
}

void Finaliza(MEMORIA *Memoria)
{
	LiberaArea(Memoria->Area, Memoria->Tamanho);
	free(Memoria->Blocos);
	IniciaMemoria(Memoria);
}

// 1 se criou a memória com um único buraco; 0 se o tamanho é inválido ou a área não pôde ser obtida
int Inicializa(MEMORIA *Memoria, size_t Tamanho)
{
	if(Tamanho == 0)
		return 0;

	Finaliza(Memoria);

	Memoria->Area = CriaArea(Tamanho);
	if(Memoria->Area == NULL)
		return 0;

	// Zerar toca todas as páginas: o custo de obtê-las fica no init, e não nas operações seguintes
	memset(Memoria->Area, 0, Tamanho);

	Memoria->Capacidade = 16;
	Memoria->Blocos = malloc(Memoria->Capacidade * sizeof(BLOCO));
	Memoria->Blocos[0] = (BLOCO){ .Inicio = 0, .Tamanho = Tamanho, .Livre = 1, .Id = 0 };
	Memoria->NumBlocos = 1;
	Memoria->Tamanho = Tamanho;
	Memoria->ProximoId = 1;
	Memoria->PonteiroNextFit = 0;

	return 1;
}

size_t Livre(MEMORIA *Memoria)
{
	size_t Total = 0;

	for(int i = 0; i < Memoria->NumBlocos; i++)
		if(Memoria->Blocos[i].Livre)
			Total += Memoria->Blocos[i].Tamanho;

	return Total;
}

size_t MaiorBuraco(MEMORIA *Memoria)
{
	size_t Maior = 0;

	for(int i = 0; i < Memoria->NumBlocos; i++)
		if(Memoria->Blocos[i].Livre && Memoria->Blocos[i].Tamanho > Maior)
			Maior = Memoria->Blocos[i].Tamanho;

	return Maior;
}

int QuantidadeBuracos(MEMORIA *Memoria)
{
	int Quantidade = 0;

	for(int i = 0; i < Memoria->NumBlocos; i++)
		if(Memoria->Blocos[i].Livre)
			Quantidade++;

	return Quantidade;
}

// Primeiro buraco, em ordem crescente de endereço, em que o bloco caiba
static int FirstFit(MEMORIA *Memoria, size_t Tamanho)
{
	for(int i = 0; i < Memoria->NumBlocos; i++)
		if(Memoria->Blocos[i].Livre && Memoria->Blocos[i].Tamanho >= Tamanho)
			return i;

	return -1;
}

// Menor buraco em que o bloco caiba. Só troca diante de um estritamente menor,
// então no empate fica o de menor endereço
static int BestFit(MEMORIA *Memoria, size_t Tamanho)
{
	int Escolhido = -1;

	for(int i = 0; i < Memoria->NumBlocos; i++)
	{
		BLOCO *Bloco = &Memoria->Blocos[i];

		if(Bloco->Livre && Bloco->Tamanho >= Tamanho &&
		   (Escolhido < 0 || Bloco->Tamanho < Memoria->Blocos[Escolhido].Tamanho))
			Escolhido = i;
	}

	return Escolhido;
}

// Maior buraco, com o mesmo desempate; se nem o maior comporta o bloco, a alocação falha
static int WorstFit(MEMORIA *Memoria, size_t Tamanho)
{
	int Maior = -1;

	for(int i = 0; i < Memoria->NumBlocos; i++)
		if(Memoria->Blocos[i].Livre &&
		   (Maior < 0 || Memoria->Blocos[i].Tamanho > Memoria->Blocos[Maior].Tamanho))
			Maior = i;

	if(Maior >= 0 && Memoria->Blocos[Maior].Tamanho >= Tamanho)
		return Maior;

	return -1;
}

// Começa no primeiro buraco cujo fim passa do ponteiro (o buraco que contém o ponteiro é examinado
// inteiro), segue em ordem crescente e, ao chegar ao fim da memória, volta ao endereço 0
static int NextFit(MEMORIA *Memoria, size_t Tamanho)
{
	int Primeiro = 0;

	for(int i = 0; i < Memoria->NumBlocos; i++)
	{
		BLOCO *Bloco = &Memoria->Blocos[i];

		if(Bloco->Livre && Bloco->Inicio + Bloco->Tamanho > Memoria->PonteiroNextFit)
		{
			Primeiro = i;
			break;
		}
	}

	for(int Passo = 0; Passo < Memoria->NumBlocos; Passo++)
	{
		int i = (Primeiro + Passo) % Memoria->NumBlocos;

		if(Memoria->Blocos[i].Livre && Memoria->Blocos[i].Tamanho >= Tamanho)
			return i;
	}

	return -1;
}

static void InsereBloco(MEMORIA *Memoria, int Posicao, BLOCO Bloco)
{
	if(Memoria->NumBlocos == Memoria->Capacidade)
	{
		Memoria->Capacidade *= 2;
		Memoria->Blocos = realloc(Memoria->Blocos, Memoria->Capacidade * sizeof(BLOCO));
	}

	memmove(&Memoria->Blocos[Posicao + 1], &Memoria->Blocos[Posicao],
	        (Memoria->NumBlocos - Posicao) * sizeof(BLOCO));
	Memoria->Blocos[Posicao] = Bloco;
	Memoria->NumBlocos++;
}

RESULTADO Aloca(MEMORIA *Memoria, size_t Tamanho, ALGORITMO Algoritmo)
{
	RESULTADO Resultado = {0};
	int Buraco = -1;

	if(Tamanho == 0)
	{
		snprintf(Resultado.Mensagem, sizeof(Resultado.Mensagem),
		         "Erro: tamanho do bloco deve ser maior que zero");
		return Resultado;
	}

	switch(Algoritmo)
	{
		case FIRST_FIT: Buraco = FirstFit(Memoria, Tamanho); break;
		case BEST_FIT:  Buraco = BestFit(Memoria, Tamanho);  break;
		case WORST_FIT: Buraco = WorstFit(Memoria, Tamanho); break;
		case NEXT_FIT:  Buraco = NextFit(Memoria, Tamanho);  break;
	}

	// A falha não consome id nem move o ponteiro
	if(Buraco < 0)
	{
		snprintf(Resultado.Mensagem, sizeof(Resultado.Mensagem),
		         "Erro: sem espaço contíguo para %zu bytes (livre total: %zu, maior buraco: %zu)",
		         Tamanho, Livre(Memoria), MaiorBuraco(Memoria));
		return Resultado;
	}

	// O bloco ocupa o início do buraco; a sobra continua livre logo depois dele
	BLOCO  Novo  = { .Inicio = Memoria->Blocos[Buraco].Inicio, .Tamanho = Tamanho, .Livre = 0, .Id = Memoria->ProximoId };
	size_t Sobra = Memoria->Blocos[Buraco].Tamanho - Tamanho;

	Memoria->Blocos[Buraco] = Novo;
	if(Sobra > 0)
		InsereBloco(Memoria, Buraco + 1,
		            (BLOCO){ .Inicio = Novo.Inicio + Tamanho, .Tamanho = Sobra, .Livre = 1, .Id = 0 });

	// Os dados do bloco são o byte do id; é a escrita que faz as operações tocarem as páginas
	memset(Memoria->Area + Novo.Inicio, (unsigned char)Novo.Id, Tamanho);

	Memoria->ProximoId++;
	Memoria->PonteiroNextFit = Novo.Inicio + Novo.Tamanho;

	Resultado.Sucesso = 1;
	Resultado.Bloco = Novo;
	return Resultado;
}

static void RemoveBloco(MEMORIA *Memoria, int Posicao)
{
	memmove(&Memoria->Blocos[Posicao], &Memoria->Blocos[Posicao + 1],
	        (Memoria->NumBlocos - Posicao - 1) * sizeof(BLOCO));
	Memoria->NumBlocos--;
}

// Marca o bloco como livre, zera seus bytes e o une aos vizinhos livres (coalescência),
// para nunca haver dois buracos adjacentes. O ponteiro do Next Fit não muda
static RESULTADO Libera(MEMORIA *Memoria, int Posicao)
{
	RESULTADO Resultado = { .Sucesso = 1, .Bloco = Memoria->Blocos[Posicao] };
	BLOCO    *Bloco = &Memoria->Blocos[Posicao];

	memset(Memoria->Area + Bloco->Inicio, 0, Bloco->Tamanho);
	Bloco->Livre = 1;
	Bloco->Id = 0;

	if(Posicao + 1 < Memoria->NumBlocos && Memoria->Blocos[Posicao + 1].Livre)
	{
		Bloco->Tamanho += Memoria->Blocos[Posicao + 1].Tamanho;
		RemoveBloco(Memoria, Posicao + 1);
	}

	if(Posicao > 0 && Memoria->Blocos[Posicao - 1].Livre)
	{
		Memoria->Blocos[Posicao - 1].Tamanho += Memoria->Blocos[Posicao].Tamanho;
		RemoveBloco(Memoria, Posicao);
	}

	return Resultado;
}

RESULTADO LiberaPorId(MEMORIA *Memoria, int Id)
{
	RESULTADO Resultado = {0};

	for(int i = 0; i < Memoria->NumBlocos; i++)
		if(!Memoria->Blocos[i].Livre && Memoria->Blocos[i].Id == Id)
			return Libera(Memoria, i);

	snprintf(Resultado.Mensagem, sizeof(Resultado.Mensagem),
	         "Erro: não existe bloco alocado com id %d", Id);
	return Resultado;
}

RESULTADO LiberaPorEndereco(MEMORIA *Memoria, size_t Endereco)
{
	RESULTADO Resultado = {0};

	for(int i = 0; i < Memoria->NumBlocos; i++)
		if(!Memoria->Blocos[i].Livre && Memoria->Blocos[i].Inicio == Endereco)
			return Libera(Memoria, i);

	snprintf(Resultado.Mensagem, sizeof(Resultado.Mensagem),
	         "Erro: o endereço %zu não é o início de um bloco alocado", Endereco);
	return Resultado;
}

// Endereço final de cada bloco alocado quando os k primeiros vão para o início e os demais para o fim
static void CalculaDestinos(MEMORIA *Memoria, BLOCO *Alocados, int N, int K, size_t *Destinos)
{
	size_t Endereco = 0;

	for(int i = 0; i < K; i++)
	{
		Destinos[i] = Endereco;
		Endereco += Alocados[i].Tamanho;
	}

	Endereco = Memoria->Tamanho;
	for(int i = N - 1; i >= K; i--)
	{
		Endereco -= Alocados[i].Tamanho;
		Destinos[i] = Endereco;
	}
}

// Custo de um k: soma dos tamanhos dos blocos cujo início muda. No empate, vale o maior k
static int MelhorK(MEMORIA *Memoria, BLOCO *Alocados, int N, size_t *Destinos)
{
	int    Melhor = 0;
	size_t MenorCusto = (size_t)-1;

	for(int K = 0; K <= N; K++)
	{
		size_t Custo = 0;

		CalculaDestinos(Memoria, Alocados, N, K, Destinos);
		for(int i = 0; i < N; i++)
			if(Alocados[i].Inicio != Destinos[i])
				Custo += Alocados[i].Tamanho;

		if(Custo <= MenorCusto)
		{
			MenorCusto = Custo;
			Melhor = K;
		}
	}

	return Melhor;
}

static void MoveBloco(MEMORIA *Memoria, BLOCO *Bloco, size_t Destino, RESULTADO *Resultado)
{
	if(Bloco->Inicio == Destino)
		return;

	memmove(Memoria->Area + Destino, Memoria->Area + Bloco->Inicio, Bloco->Tamanho);
	Bloco->Inicio = Destino;
	Resultado->BlocosMovidos++;
	Resultado->BytesMovidos += Bloco->Tamanho;
}

// Os k primeiros blocos alocados ficam colados no início e os demais colados no fim, com um único
// buraco entre eles. INIT é k = 0, END é k = n e OPT escolhe o k que move menos bytes
RESULTADO Desfragmenta(MEMORIA *Memoria, OPCAO_DEFRAG Opcao)
{
	RESULTADO Resultado = { .Sucesso = 1 };
	BLOCO    *Alocados = malloc((Memoria->NumBlocos + 1) * sizeof(BLOCO));
	size_t   *Destinos = malloc((Memoria->NumBlocos + 1) * sizeof(size_t));
	size_t    Livres = Livre(Memoria);
	int       N = 0, K = 0;

	for(int i = 0; i < Memoria->NumBlocos; i++)
		if(!Memoria->Blocos[i].Livre)
			Alocados[N++] = Memoria->Blocos[i];

	switch(Opcao)
	{
		case DEFRAG_INIT: K = 0; break;
		case DEFRAG_END:  K = N; break;
		case DEFRAG_OPT:  K = MelhorK(Memoria, Alocados, N, Destinos); break;
	}
	CalculaDestinos(Memoria, Alocados, N, K, Destinos);

	// Os que vão para o início só descem e os que vão para o fim só sobem: movendo os primeiros em
	// ordem crescente e os últimos em ordem decrescente, nenhum bloco sobrescreve outro ainda não movido
	for(int i = 0; i < K; i++)
		MoveBloco(Memoria, &Alocados[i], Destinos[i], &Resultado);
	for(int i = N - 1; i >= K; i--)
		MoveBloco(Memoria, &Alocados[i], Destinos[i], &Resultado);

	size_t InicioBuraco = K == 0 ? 0 : Alocados[K - 1].Inicio + Alocados[K - 1].Tamanho;
	memset(Memoria->Area + InicioBuraco, 0, Livres);

	Memoria->NumBlocos = 0;
	for(int i = 0; i < K; i++)
		Memoria->Blocos[Memoria->NumBlocos++] = Alocados[i];
	if(Livres > 0)
		Memoria->Blocos[Memoria->NumBlocos++] = (BLOCO){ .Inicio = InicioBuraco, .Tamanho = Livres, .Livre = 1, .Id = 0 };
	for(int i = K; i < N; i++)
		Memoria->Blocos[Memoria->NumBlocos++] = Alocados[i];

	Memoria->PonteiroNextFit = 0;

	free(Alocados);
	free(Destinos);
	return Resultado;
}

// Cada byte do mapa tem um caractere: ids de 1 a 9 como dígito, de 10 a 35 como letra
// (A = 10 ... Z = 35) e, acima disso, '*'. A linha de blocos ativos mostra o id por extenso
static char CaractereDoId(int Id)
{
	if(Id <= 9)
		return (char)('0' + Id);
	if(Id <= 35)
		return (char)('A' + Id - 10);
	return '*';
}

static void RepeteCaractere(FILE *Saida, char Caractere, size_t Vezes)
{
	for(size_t i = 0; i < Vezes; i++)
		fputc(Caractere, Saida);
}

// Mapa (um caractere por byte, só até LIMITE_MAPA), blocos ativos e estatísticas
void MostraMapa(MEMORIA *Memoria, FILE *Saida)
{
	fprintf(Saida, "Mapa de Memória (%zu bytes)\n", Memoria->Tamanho);

	if(Memoria->Tamanho <= LIMITE_MAPA)
	{
		RepeteCaractere(Saida, '-', Memoria->Tamanho + 2);
		fputs("\n[", Saida);
		for(int i = 0; i < Memoria->NumBlocos; i++)
			RepeteCaractere(Saida, Memoria->Blocos[i].Livre ? '.' : '#', Memoria->Blocos[i].Tamanho);
		fputs("]\n[", Saida);
		for(int i = 0; i < Memoria->NumBlocos; i++)
			RepeteCaractere(Saida, Memoria->Blocos[i].Livre ? '.' : CaractereDoId(Memoria->Blocos[i].Id),
			                Memoria->Blocos[i].Tamanho);
		fputs("]\n", Saida);
		RepeteCaractere(Saida, '-', Memoria->Tamanho + 2);
		fputc('\n', Saida);
	}
	else
		fprintf(Saida, "(mapa por byte omitido: memória maior que %d bytes)\n", LIMITE_MAPA);

	fputs("Blocos ativos: ", Saida);
	int Ativos = 0;
	for(int i = 0; i < Memoria->NumBlocos; i++)
	{
		BLOCO *Bloco = &Memoria->Blocos[i];

		if(Bloco->Livre)
			continue;

		fprintf(Saida, "%s[id=%d] @%zu +%zuB (usado=%zuB)", Ativos > 0 ? " | " : "",
		        Bloco->Id, Bloco->Inicio, Bloco->Tamanho, Bloco->Tamanho);
		Ativos++;
	}
	fputs(Ativos == 0 ? "nenhum\n" : "\n", Saida);

	MostraEstatisticas(Memoria, Saida);
}

// Sem alinhamento nem fragmentação interna: o usado de cada bloco é o seu tamanho
void MostraEstatisticas(MEMORIA *Memoria, FILE *Saida)
{
	size_t Livres = Livre(Memoria);
	size_t Ocupado = Memoria->Tamanho - Livres;
	double Uso = Memoria->Tamanho == 0 ? 0 : Ocupado * 100.0 / Memoria->Tamanho;

	fprintf(Saida, "== Estatísticas ==\n");
	fprintf(Saida, "Tamanho total: %zu bytes\n", Memoria->Tamanho);
	fprintf(Saida, "Ocupado: %zu bytes | Livre: %zu bytes\n", Ocupado, Livres);
	fprintf(Saida, "Buracos (fragmentação externa): %d\n", QuantidadeBuracos(Memoria));
	fprintf(Saida, "Maior buraco livre: %zu bytes\n", MaiorBuraco(Memoria));
	fprintf(Saida, "Uso efetivo: %.2f%%\n", Uso);
}
