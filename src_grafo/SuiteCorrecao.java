package src_grafo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import algoritmos.BFS;
import algoritmos.BellmanFord;
import algoritmos.DFS;
import algoritmos.Dijkstra;
import algoritmos.FloydWarshall;
import algoritmos.FordFulkerson;
import algoritmos.Kruskal;
import algoritmos.OrdenacaoTopologica;
import algoritmos.Prim;

public class SuiteCorrecao {
    private static final double EPS = 1e-9;

    private interface FabricaGrafo {
        Grafo criar(int n, TipoGrafo tipo);

        String nome();
    }

    private static final FabricaGrafo LISTA = new FabricaGrafo() {
        @Override
        public Grafo criar(int n, TipoGrafo tipo) {
            return new ListaAdjacencia(n, tipo);
        }

        @Override
        public String nome() {
            return "ListaAdjacencia";
        }
    };

    private static final FabricaGrafo MATRIZ = new FabricaGrafo() {
        @Override
        public Grafo criar(int n, TipoGrafo tipo) {
            return new MatrizAdjacencia(n, tipo);
        }

        @Override
        public String nome() {
            return "MatrizAdjacencia";
        }
    };

    public static class Relatorio {
        private int total;
        private int aprovados;
        private final List<String> falhas = new ArrayList<>();

        public int getTotal() {
            return total;
        }

        public int getAprovados() {
            return aprovados;
        }

        public int getFalhas() {
            return falhas.size();
        }

        public List<String> getDetalhesFalhas() {
            return falhas;
        }

        public boolean sucesso() {
            return falhas.isEmpty();
        }
    }

    public static Relatorio executarTudo(boolean imprimirSaida) {
        Relatorio relatorio = new Relatorio();

        executarTeste(relatorio, "Comparacao entre representacoes", SuiteCorrecao::testarComparacaoRepresentacoes);

        FabricaGrafo[] fabricas = new FabricaGrafo[] { LISTA, MATRIZ };
        for (FabricaGrafo fabrica : fabricas) {
            String base = fabrica.nome();
            executarTeste(relatorio, base + " - Representacao", () -> testarRepresentacao(fabrica));
            executarTeste(relatorio, base + " - BFS e DFS", () -> testarBuscas(fabrica));
            executarTeste(relatorio, base + " - Dijkstra e Bellman-Ford", () -> testarCaminhosMinimos(fabrica));
            executarTeste(relatorio, base + " - Floyd-Warshall", () -> testarFloydWarshall(fabrica));
            executarTeste(relatorio, base + " - Ordenacao topologica", () -> testarOrdenacaoTopologica(fabrica));
            executarTeste(relatorio, base + " - Prim e Kruskal", () -> testarArvoresGeradoras(fabrica));
            executarTeste(relatorio, base + " - Ford-Fulkerson", () -> testarFluxoMaximo(fabrica));
        }

        if (imprimirSaida) {
            System.out.println();
            System.out.println("================ SUITE AUTOMATIZADA ================");
            System.out.printf(Locale.ROOT, "Total: %d | Aprovados: %d | Falhas: %d%n",
                    relatorio.getTotal(), relatorio.getAprovados(), relatorio.getFalhas());
            if (!relatorio.sucesso()) {
                System.out.println("Falhas encontradas:");
                for (String falha : relatorio.getDetalhesFalhas()) {
                    System.out.println("  - " + falha);
                }
            }
            System.out.println("====================================================");
        }

        return relatorio;
    }

    private static void executarTeste(Relatorio relatorio, String nome, Executavel teste) {
        relatorio.total++;
        try {
            teste.executar();
            relatorio.aprovados++;
        } catch (Throwable t) {
            relatorio.falhas.add(nome + ": " + t.getMessage());
        }
    }

    private static void testarRepresentacao(FabricaGrafo fabrica) {
        Grafo vazio = fabrica.criar(0, TipoGrafo.DIRECIONADO);
        assertEquals(0, vazio.numeroVertices(), "Grafo vazio deve ter 0 vertices");
        assertEquals(0, vazio.numeroArestas(), "Grafo vazio deve ter 0 arestas");

        Grafo unitario = fabrica.criar(1, TipoGrafo.DIRECIONADO);
        unitario.adicionarAresta(0, 0, 0.0);
        assertEquals(1, unitario.numeroArestas(), "Laco deve ser permitido");
        assertTrue(unitario.obterAresta(0, 0) != null, "Laco deve existir");

        Grafo dirigido = fabrica.criar(4, TipoGrafo.DIRECIONADO);
        dirigido.adicionarAresta(0, 1, 2.0);
        dirigido.adicionarAresta(1, 2, 0.0);
        dirigido.adicionarAresta(0, 2, 5.0);
        assertEquals(4, dirigido.numeroVertices(), "Numero de vertices incorreto");
        assertEquals(3, dirigido.numeroArestas(), "Numero de arestas incorreto");
        assertEquals(0, dirigido.adjacentes(3).size(), "Vertice isolado deve ter adjacencia vazia");
        assertTrue(dirigido.obterAresta(1, 2) != null, "Aresta com peso zero deve existir");

        expectException(() -> dirigido.adicionarAresta(0, 1, 9.0),
                "Aresta duplicada deve ser rejeitada");

        Grafo naoDirigido = fabrica.criar(2, TipoGrafo.NAO_DIRECIONADO);
        naoDirigido.adicionarAresta(0, 1, 1.0);
        expectException(() -> naoDirigido.adicionarAresta(1, 0, 2.0),
                "Aresta duplicada reversa deve ser rejeitada em grafo nao direcionado");
    }

    private static void testarComparacaoRepresentacoes() {
        Grafo lista = LISTA.criar(5, TipoGrafo.DIRECIONADO);
        Grafo matriz = MATRIZ.criar(5, TipoGrafo.DIRECIONADO);

        adicionarArestasPadraoDirecionadas(lista);
        adicionarArestasPadraoDirecionadas(matriz);

        assertEquals(lista.numeroArestas(), matriz.numeroArestas(), "Representacoes devem ter mesma contagem de arestas");
        for (int u = 0; u < 5; u++) {
            assertEquals(lista.adjacentes(u).size(), matriz.adjacentes(u).size(),
                    "Adjacencias devem coincidir no vertice " + u);
            for (int v = 0; v < 5; v++) {
                Aresta eLista = lista.obterAresta(u, v);
                Aresta eMatriz = matriz.obterAresta(u, v);
                assertTrue((eLista == null) == (eMatriz == null),
                        "Existencia de aresta deve coincidir para " + u + "->" + v);
                if (eLista != null) {
                    assertDoubleEquals(eLista.getPeso(), eMatriz.getPeso(), "Pesos devem coincidir");
                }
            }
        }

        BFS.ResultadoBFS bfsLista = BFS.buscarDetalhado(lista, 0);
        BFS.ResultadoBFS bfsMatriz = BFS.buscarDetalhado(matriz, 0);
        assertArrayEquals(bfsLista.getDistancias(), bfsMatriz.getDistancias(),
                "Distancias BFS devem ser iguais nas duas representacoes");

        Dijkstra dijkstraLista = new Dijkstra();
        Dijkstra dijkstraMatriz = new Dijkstra();
        dijkstraLista.executarDijkstra(lista, 0);
        dijkstraMatriz.executarDijkstra(matriz, 0);
        assertDoubleArrayEquals(dijkstraLista.getDistancias(), dijkstraMatriz.getDistancias(),
                "Dijkstra deve produzir mesmas distancias em lista e matriz");
    }

    private static void testarBuscas(FabricaGrafo fabrica) {
        Grafo grafo = fabrica.criar(6, TipoGrafo.DIRECIONADO);
        grafo.adicionarAresta(0, 1, 1.0);
        grafo.adicionarAresta(0, 2, 1.0);
        grafo.adicionarAresta(1, 3, 1.0);
        grafo.adicionarAresta(2, 3, 1.0);
        grafo.adicionarAresta(3, 4, 1.0);

        BFS.ResultadoBFS bfs = BFS.buscarDetalhado(grafo, 0);
        Set<Integer> esperados = new HashSet<>(Arrays.asList(0, 1, 2, 3, 4));
        assertConjuntoVisita(bfs.getOrdem(), esperados, "BFS deve visitar exatamente os alcancaveis");
        int[] distanciasEsperadas = new int[] {0, 1, 1, 2, 3, -1};
        assertArrayEquals(distanciasEsperadas, bfs.getDistancias(), "Distancias BFS incorretas");
        validarPredecessores(grafo, bfs.getPredecessores(), bfs.getDistancias(), 0);

        DFS.ResultadoDFS dfs = DFS.buscarDetalhado(grafo, 0);
        assertConjuntoVisita(dfs.getOrdem(), esperados, "DFS deve visitar exatamente os alcancaveis");
        validarPredecessores(grafo, dfs.getPredecessores(), bfs.getDistancias(), 0);
        for (int v = 0; v < grafo.numeroVertices(); v++) {
            if (v == 5) {
                assertEquals(-1, dfs.getDescoberta()[v], "Vertice inalcancavel nao deve ter tempo de descoberta");
                assertEquals(-1, dfs.getFinalizacao()[v], "Vertice inalcancavel nao deve ter tempo de finalizacao");
            } else {
                assertTrue(dfs.getDescoberta()[v] > 0, "Vertice visitado deve ter tempo de descoberta");
                assertTrue(dfs.getFinalizacao()[v] > dfs.getDescoberta()[v],
                        "Tempo de finalizacao deve ser maior que descoberta");
            }
        }

        BFS.ResultadoBFS bfsIsolado = BFS.buscarDetalhado(grafo, 5);
        assertEquals(1, bfsIsolado.getOrdem().size(), "Origem isolada deve visitar apenas o proprio vertice");
        assertEquals(5, bfsIsolado.getOrdem().get(0).intValue(), "Origem isolada deve ser o unico visitado");

        expectException(() -> BFS.buscar(grafo, -1), "BFS deve rejeitar origem invalida");
        expectException(() -> DFS.buscar(grafo, 9), "DFS deve rejeitar origem invalida");
    }

    private static void testarCaminhosMinimos(FabricaGrafo fabrica) {
        Grafo grafo = fabrica.criar(6, TipoGrafo.DIRECIONADO);
        grafo.adicionarAresta(0, 1, 4.0);
        grafo.adicionarAresta(0, 2, 2.0);
        grafo.adicionarAresta(2, 1, 1.0);
        grafo.adicionarAresta(1, 3, 1.0);
        grafo.adicionarAresta(2, 3, 5.0);
        grafo.adicionarAresta(3, 4, 3.0);

        double[] esperado = new double[] {0.0, 3.0, 2.0, 4.0, 7.0, Double.POSITIVE_INFINITY};

        Dijkstra dijkstra = new Dijkstra();
        dijkstra.executarDijkstra(grafo, 0);
        assertDoubleArrayEquals(esperado, dijkstra.getDistancias(), "Distancias de Dijkstra incorretas");
        List<Integer> caminhoDijkstra = reconstruirCaminho(dijkstra.getPredecessores(), 0, 4);
        assertEquals(Arrays.asList(0, 2, 1, 3, 4), caminhoDijkstra, "Caminho reconstruido de Dijkstra incorreto");

        BellmanFord.ResultadoBellmanFord bellman = BellmanFord.calcularDetalhado(grafo, 0);
        assertDoubleArrayEquals(esperado, bellman.getDistancias(), "Distancias de Bellman-Ford incorretas");
        List<Integer> caminhoBellman = reconstruirCaminho(bellman.getPredecessores(), 0, 4);
        assertEquals(Arrays.asList(0, 2, 1, 3, 4), caminhoBellman, "Caminho reconstruido de Bellman-Ford incorreto");

        assertTrue(Double.isInfinite(dijkstra.getDistancias()[5]), "Vertice inalcancavel deve permanecer com INF");
        assertEquals(-1, bellman.getPredecessores()[5], "Vertice inalcancavel deve ter predecessor -1");

        Grafo comPesoNegativo = fabrica.criar(2, TipoGrafo.DIRECIONADO);
        comPesoNegativo.adicionarAresta(0, 1, -1.0);
        expectException(() -> {
            Dijkstra d = new Dijkstra();
            d.executarDijkstra(comPesoNegativo, 0);
        }, "Dijkstra deve rejeitar pesos negativos");

        Grafo cicloNegativo = fabrica.criar(3, TipoGrafo.DIRECIONADO);
        cicloNegativo.adicionarAresta(0, 1, 1.0);
        cicloNegativo.adicionarAresta(1, 2, -2.0);
        cicloNegativo.adicionarAresta(2, 1, -2.0);
        expectException(() -> BellmanFord.calcular(cicloNegativo, 0),
                "Bellman-Ford deve sinalizar ciclo negativo alcancavel");
    }

    private static void testarFloydWarshall(FabricaGrafo fabrica) {
        Grafo grafo = fabrica.criar(4, TipoGrafo.DIRECIONADO);
        grafo.adicionarAresta(0, 1, 3.0);
        grafo.adicionarAresta(0, 2, 8.0);
        grafo.adicionarAresta(0, 3, 7.0);
        grafo.adicionarAresta(1, 2, 2.0);
        grafo.adicionarAresta(1, 3, 5.0);
        grafo.adicionarAresta(2, 3, 1.0);

        FloydWarshall floyd = new FloydWarshall();
        floyd.executarFloydWarshall(matrizPesos(grafo), grafo.numeroVertices());

        double inf = Double.POSITIVE_INFINITY;
        double[][] esperado = new double[][] {
                {0.0, 3.0, 5.0, 6.0},
                {inf, 0.0, 2.0, 3.0},
                {inf, inf, 0.0, 1.0},
                {inf, inf, inf, 0.0}
        };
        assertDoubleMatrizEquals(esperado, floyd.getMatrizDistancias(), "Matriz de distancias de Floyd incorreta");

        int[][] pi = floyd.getMatrizPredecessores();
        assertEquals(2, pi[0][3], "Predecessor de 3 no caminho 0->3 deve ser 2");
        assertEquals(-1, pi[3][0], "Par sem caminho deve manter predecessor -1");
        assertEquals(Arrays.asList(0, 1, 2, 3), reconstruirCaminhoFloyd(pi, 0, 3),
                "Reconstrucao de caminho em Floyd incorreta");

        Grafo cicloNegativo = fabrica.criar(2, TipoGrafo.DIRECIONADO);
        cicloNegativo.adicionarAresta(0, 1, -1.0);
        cicloNegativo.adicionarAresta(1, 0, -1.0);
        expectException(() -> {
            FloydWarshall fw = new FloydWarshall();
            fw.executarFloydWarshall(matrizPesos(cicloNegativo), 2);
        }, "Floyd-Warshall deve rejeitar ciclo negativo");
    }

    private static void testarOrdenacaoTopologica(FabricaGrafo fabrica) {
        Grafo dag = fabrica.criar(6, TipoGrafo.DIRECIONADO);
        dag.adicionarAresta(5, 2, 1.0);
        dag.adicionarAresta(5, 0, 1.0);
        dag.adicionarAresta(4, 0, 1.0);
        dag.adicionarAresta(4, 1, 1.0);
        dag.adicionarAresta(2, 3, 1.0);
        dag.adicionarAresta(3, 1, 1.0);

        List<Integer> ordem = OrdenacaoTopologica.ordenar(dag);
        int[] posicao = new int[dag.numeroVertices()];
        for (int i = 0; i < ordem.size(); i++) {
            posicao[ordem.get(i)] = i;
        }
        for (Aresta aresta : dag.arestas()) {
            int u = aresta.getU().getId();
            int v = aresta.getV().getId();
            assertTrue(posicao[u] < posicao[v], "Em ordenacao topologica, u deve vir antes de v");
        }

        Grafo ciclo = fabrica.criar(3, TipoGrafo.DIRECIONADO);
        ciclo.adicionarAresta(0, 1, 1.0);
        ciclo.adicionarAresta(1, 2, 1.0);
        ciclo.adicionarAresta(2, 0, 1.0);
        expectException(() -> OrdenacaoTopologica.ordenar(ciclo),
                "Ordenacao topologica deve falhar em grafos com ciclo");

        Grafo naoDirigido = fabrica.criar(2, TipoGrafo.NAO_DIRECIONADO);
        naoDirigido.adicionarAresta(0, 1, 1.0);
        expectException(() -> OrdenacaoTopologica.ordenar(naoDirigido),
                "Ordenacao topologica deve exigir grafo direcionado");
    }

    private static void testarArvoresGeradoras(FabricaGrafo fabrica) {
        Grafo conexo = fabrica.criar(5, TipoGrafo.NAO_DIRECIONADO);
        conexo.adicionarAresta(0, 1, 1.0);
        conexo.adicionarAresta(0, 2, 3.0);
        conexo.adicionarAresta(1, 2, 1.0);
        conexo.adicionarAresta(1, 3, 4.0);
        conexo.adicionarAresta(2, 3, 1.0);
        conexo.adicionarAresta(3, 4, 2.0);
        conexo.adicionarAresta(2, 4, 5.0);

        Prim prim = new Prim();
        prim.executarPrim(conexo, 0);
        int[] predPrim = prim.getPredecessores();
        double[] chavePrim = prim.getChaves();
        assertEquals(-1, predPrim[0], "Raiz de Prim deve ter predecessor -1");
        double custoPrim = 0.0;
        int arestasPrim = 0;
        for (int v = 1; v < predPrim.length; v++) {
            assertTrue(predPrim[v] >= 0, "Todos os vertices devem ser alcancados por Prim");
            Aresta aresta = conexo.obterAresta(predPrim[v], v);
            assertTrue(aresta != null, "Aresta de predecessor de Prim deve existir no grafo");
            custoPrim += chavePrim[v];
            arestasPrim++;
        }
        assertEquals(conexo.numeroVertices() - 1, arestasPrim, "Prim deve gerar V-1 arestas");
        assertDoubleEquals(5.0, custoPrim, "Custo de Prim inesperado");

        Kruskal.ResultadoKruskal kruskal = Kruskal.executar(conexo);
        assertEquals(conexo.numeroVertices() - 1, kruskal.getArvore().size(), "Kruskal deve gerar V-1 arestas");
        assertDoubleEquals(5.0, kruskal.getCustoTotal(), "Custo de Kruskal inesperado");
        assertDoubleEquals(custoPrim, kruskal.getCustoTotal(), "Prim e Kruskal devem ter mesmo custo total");
        validarArestasSemCiclo(conexo.numeroVertices(), kruskal.getArvore());

        Grafo desconexo = fabrica.criar(4, TipoGrafo.NAO_DIRECIONADO);
        desconexo.adicionarAresta(0, 1, 1.0);
        desconexo.adicionarAresta(2, 3, 1.0);

        expectException(() -> {
            Prim p = new Prim();
            p.executarPrim(desconexo, 0);
        }, "Prim deve falhar em grafo desconexo");
        expectException(() -> Kruskal.executar(desconexo), "Kruskal deve falhar em grafo desconexo");
    }

    private static void testarFluxoMaximo(FabricaGrafo fabrica) {
        Grafo rede = fabrica.criar(6, TipoGrafo.DIRECIONADO);
        rede.adicionarAresta(0, 1, 16.0);
        rede.adicionarAresta(0, 2, 13.0);
        rede.adicionarAresta(1, 2, 10.0);
        rede.adicionarAresta(2, 1, 4.0);
        rede.adicionarAresta(1, 3, 12.0);
        rede.adicionarAresta(3, 2, 9.0);
        rede.adicionarAresta(2, 4, 14.0);
        rede.adicionarAresta(4, 3, 7.0);
        rede.adicionarAresta(3, 5, 20.0);
        rede.adicionarAresta(4, 5, 4.0);

        FordFulkerson.ResultadoFordFulkerson resultado = FordFulkerson.calcularDetalhado(rede, 0, 5);
        assertDoubleEquals(23.0, resultado.getFluxoMaximo(), "Valor de fluxo maximo incorreto");
        assertDoubleEquals(FordFulkerson.calcular(rede, 0, 5), resultado.getFluxoMaximo(),
                "API simples e detalhada de Ford-Fulkerson devem coincidir");

        double[][] capacidade = resultado.getCapacidade();
        double[][] fluxo = resultado.getFluxo();

        for (int u = 0; u < capacidade.length; u++) {
            for (int v = 0; v < capacidade.length; v++) {
                if (capacidade[u][v] > 0) {
                    assertTrue(fluxo[u][v] >= -EPS, "Fluxo nao pode ser negativo");
                    assertTrue(fluxo[u][v] - capacidade[u][v] <= EPS,
                            "Fluxo nao pode ultrapassar capacidade");
                }
            }
        }

        for (int v = 1; v < capacidade.length - 1; v++) {
            double entrando = 0.0;
            double saindo = 0.0;
            for (int u = 0; u < capacidade.length; u++) {
                entrando += fluxo[u][v];
                saindo += fluxo[v][u];
            }
            assertDoubleEquals(entrando, saindo, "Conservacao de fluxo violada no vertice " + v);
        }

        boolean[] ladoFonte = resultado.getLadoFonteNoCorte();
        assertTrue(ladoFonte[0], "Fonte deve estar no lado S do corte minimo");
        assertTrue(!ladoFonte[5], "Sorvedouro deve estar no lado T do corte minimo");

        double valorCorte = 0.0;
        for (int u = 0; u < capacidade.length; u++) {
            for (int v = 0; v < capacidade.length; v++) {
                if (ladoFonte[u] && !ladoFonte[v]) {
                    valorCorte += capacidade[u][v];
                }
            }
        }
        assertDoubleEquals(resultado.getFluxoMaximo(), valorCorte,
                "Valor do corte minimo deve igualar o fluxo maximo");
    }

    private static void adicionarArestasPadraoDirecionadas(Grafo grafo) {
        grafo.adicionarAresta(0, 1, 2.0);
        grafo.adicionarAresta(0, 2, 5.0);
        grafo.adicionarAresta(1, 2, 1.0);
        grafo.adicionarAresta(1, 3, 2.0);
        grafo.adicionarAresta(2, 4, 1.0);
        grafo.adicionarAresta(3, 4, 3.0);
    }

    private static void assertConjuntoVisita(List<Integer> ordem, Set<Integer> esperado, String mensagem) {
        Set<Integer> visitados = new HashSet<>(ordem);
        assertEquals(esperado, visitados, mensagem);
        assertEquals(ordem.size(), visitados.size(), "Nao deve haver repeticao na ordem de visita");
    }

    private static void validarPredecessores(Grafo grafo, int[] pred, int[] distancias, int origem) {
        for (int v = 0; v < pred.length; v++) {
            if (v == origem) {
                assertEquals(-1, pred[v], "Origem deve ter predecessor -1");
                continue;
            }
            if (distancias[v] == -1) {
                assertEquals(-1, pred[v], "Inalcancavel deve ter predecessor -1");
                continue;
            }
            assertTrue(pred[v] >= 0, "Vertice alcancavel deve ter predecessor");
            assertTrue(grafo.obterAresta(pred[v], v) != null,
                    "Aresta entre predecessor e vertice deve existir");
        }
    }

    private static double[][] matrizPesos(Grafo grafo) {
        int n = grafo.numeroVertices();
        double[][] pesos = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    pesos[i][j] = 0.0;
                } else {
                    Aresta aresta = grafo.obterAresta(i, j);
                    pesos[i][j] = aresta == null ? Double.POSITIVE_INFINITY : aresta.getPeso();
                }
            }
        }
        return pesos;
    }

    private static List<Integer> reconstruirCaminho(int[] predecessores, int origem, int destino) {
        if (origem == destino) {
            return Arrays.asList(origem);
        }
        List<Integer> inverso = new ArrayList<>();
        int atual = destino;
        while (atual != -1) {
            inverso.add(atual);
            if (atual == origem) {
                break;
            }
            atual = predecessores[atual];
        }
        if (inverso.get(inverso.size() - 1) != origem) {
            return new ArrayList<>();
        }

        List<Integer> caminho = new ArrayList<>();
        for (int i = inverso.size() - 1; i >= 0; i--) {
            caminho.add(inverso.get(i));
        }
        return caminho;
    }

    private static List<Integer> reconstruirCaminhoFloyd(int[][] pi, int origem, int destino) {
        if (origem == destino) {
            return Arrays.asList(origem);
        }
        if (pi[origem][destino] == -1) {
            return new ArrayList<>();
        }
        List<Integer> caminho = new ArrayList<>();
        caminho.add(destino);
        int atual = destino;
        while (atual != origem) {
            atual = pi[origem][atual];
            if (atual == -1) {
                return new ArrayList<>();
            }
            caminho.add(atual);
        }
        List<Integer> ordenado = new ArrayList<>();
        for (int i = caminho.size() - 1; i >= 0; i--) {
            ordenado.add(caminho.get(i));
        }
        return ordenado;
    }

    private static void validarArestasSemCiclo(int n, List<Aresta> arestas) {
        int[] pai = new int[n];
        for (int i = 0; i < n; i++) {
            pai[i] = i;
        }
        for (Aresta aresta : arestas) {
            int u = aresta.getU().getId();
            int v = aresta.getV().getId();
            int ru = find(pai, u);
            int rv = find(pai, v);
            assertTrue(ru != rv, "Arestas da AGM nao podem formar ciclo");
            pai[ru] = rv;
        }
    }

    private static int find(int[] pai, int x) {
        if (pai[x] != x) {
            pai[x] = find(pai, pai[x]);
        }
        return pai[x];
    }

    private static void expectException(Executavel exec, String mensagem) {
        try {
            exec.executar();
        } catch (Exception e) {
            return;
        }
        throw new AssertionError(mensagem);
    }

    private static void assertTrue(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static void assertEquals(int esperado, int valor, String mensagem) {
        if (esperado != valor) {
            throw new AssertionError(mensagem + " | esperado=" + esperado + " valor=" + valor);
        }
    }

    private static void assertEquals(Object esperado, Object valor, String mensagem) {
        if (!esperado.equals(valor)) {
            throw new AssertionError(mensagem + " | esperado=" + esperado + " valor=" + valor);
        }
    }

    private static void assertDoubleEquals(double esperado, double valor, String mensagem) {
        boolean infEsperado = Double.isInfinite(esperado);
        boolean infValor = Double.isInfinite(valor);
        if (infEsperado || infValor) {
            if (!(infEsperado && infValor)) {
                throw new AssertionError(mensagem + " | esperado=" + esperado + " valor=" + valor);
            }
            return;
        }

        if (Math.abs(esperado - valor) > EPS) {
            throw new AssertionError(mensagem + " | esperado=" + esperado + " valor=" + valor);
        }
    }

    private static void assertArrayEquals(int[] esperado, int[] valor, String mensagem) {
        if (esperado.length != valor.length) {
            throw new AssertionError(mensagem + " | tamanhos diferentes");
        }
        for (int i = 0; i < esperado.length; i++) {
            if (esperado[i] != valor[i]) {
                throw new AssertionError(mensagem + " | indice=" + i + " esperado=" + esperado[i]
                        + " valor=" + valor[i]);
            }
        }
    }

    private static void assertDoubleArrayEquals(double[] esperado, double[] valor, String mensagem) {
        if (esperado.length != valor.length) {
            throw new AssertionError(mensagem + " | tamanhos diferentes");
        }
        for (int i = 0; i < esperado.length; i++) {
            assertDoubleEquals(esperado[i], valor[i], mensagem + " (indice " + i + ")");
        }
    }

    private static void assertDoubleMatrizEquals(double[][] esperado, double[][] valor, String mensagem) {
        if (esperado.length != valor.length) {
            throw new AssertionError(mensagem + " | dimensao diferente");
        }
        for (int i = 0; i < esperado.length; i++) {
            assertDoubleArrayEquals(esperado[i], valor[i], mensagem + " (linha " + i + ")");
        }
    }

    @FunctionalInterface
    private interface Executavel {
        void executar();
    }
}
