# Algoritmos de Grafos — TP2 ACD

Implementação em Java de estruturas e algoritmos de grafos, com uma interface de terminal para carregar grafos, executar algoritmos e realizar experimentos de desempenho.

## Conteúdo

- [Funcionalidades](#funcionalidades)
- [Algoritmos](#algoritmos)
- [Representações de grafos](#representações-de-grafos)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Requisitos](#requisitos)
- [Como executar](#como-executar)
- [Experimentos de desempenho](#experimentos-de-desempenho)
- [Testes](#testes)

## Funcionalidades

- Carregar grafos a partir de arquivos `.gr`.
- Trabalhar com grafos direcionados e não direcionados.
- Escolher entre representação por matriz ou lista de adjacência.
- Executar algoritmos de busca, caminhos, fluxo, árvores geradoras mínimas e ordenação topológica.
- Comparar o tempo de execução de Bellman-Ford e Dijkstra em grafos de amostra.
- Gerar arquivos CSV e gráficos dos experimentos.

## Algoritmos

| Categoria | Algoritmos |
|---|---|
| Busca em grafos | Busca em largura (BFS) e busca em profundidade (DFS) |
| Caminhos mínimos | Bellman-Ford, Dijkstra e Floyd-Warshall |
| Fluxo máximo | Ford-Fulkerson |
| Árvore geradora mínima | Kruskal e Prim |
| Ordenação | Ordenação topológica |

## Representações de grafos

O projeto disponibiliza duas formas de representar as conexões entre os vértices:

- **Matriz de adjacência**
- **Lista de adjacência**

Ao carregar um arquivo, também é possível indicar se o grafo é direcionado ou não direcionado. As arestas podem possuir pesos, utilizados pelos algoritmos que trabalham com custos e distâncias.

## Estrutura do projeto

```text
.
├── algoritmos/       # Implementações dos algoritmos
├── grafos_samples/   # Grafos de entrada para testes e experimentos
├── resultados/       # CSVs e gráficos gerados
├── src_grafo/        # Classes do grafo, leitura, interface e testes
├── Makefile
└── README.md
```

## Execução

Para compilar e executar o projeto, entre na pasta `src` e execute:

```bash
make

Para remover os arquivos compilados:

```bash
make clean
```
