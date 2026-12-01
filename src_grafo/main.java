package src_grafo;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;
import algoritmos.BellmanFord;
import algoritmos.BFS;
import algoritmos.DFS;
import algoritmos.OrdenacaoTopologica;
import algoritmos.Dijkstra;
import algoritmos.FloydWarshall;
import algoritmos.FordFulkerson;
import algoritmos.Kruskal;
import algoritmos.Prim;

public class main {
    record Medicao(double[] distancias, long nanos) {}

    static Medicao medirBellmanFord(Grafo grafo, int fonte) {
        long inicio = System.nanoTime();
        double[] distancias = BellmanFord.calcular(grafo, fonte);
        return new Medicao(distancias, System.nanoTime() - inicio);
    }

    static Medicao medirDijkstra(Grafo grafo, int fonte) {
        Dijkstra algoritmo = new Dijkstra();
        long inicio = System.nanoTime();
        algoritmo.executarDijkstra(grafo, fonte);
        long nanos = System.nanoTime() - inicio;
        return new Medicao(algoritmo.getDistancias(), nanos);
    }

    static void experimentar(Path pasta) throws IOException {
        List<Path> arquivos;
        try (Stream<Path> itens = Files.list(pasta)) {
            arquivos = itens.filter(Files::isRegularFile)
                    .filter(p -> p.toString().toLowerCase(Locale.ROOT).endsWith(".gr"))
                    .sorted().toList();
        }
        if (arquivos.size() != 15) {
            throw new IOException("Esperados 15 arquivos .gr em " + pasta + ", encontrados " + arquivos.size());
        }
        coletarResultados(arquivos, true);
        coletarResultados(arquivos, false);
    }

    static void coletarResultados(List<Path> arquivos, boolean matriz) throws IOException {
        String representacao = matriz ? "matriz" : "lista";
        String cabecalho = "arquivo;vertices;arestas;algoritmo;representacao;origem;repeticao;tempo_ns";
        List<String> linhasBellmanFord = new ArrayList<>();
        List<String> linhasDijkstra = new ArrayList<>();
        linhasBellmanFord.add(cabecalho);
        linhasDijkstra.add(cabecalho);

        for (Path arquivo : arquivos) {
            Grafo grafo = LeitorGr.ler(arquivo, matriz);
            String nome = arquivo.getFileName().toString().replace("\"", "\"\"");
            String entrada = "\"" + nome + "\";" + grafo.numeroVertices() + ";" + grafo.numeroArestas();

            // Rodada de aquecimento: executa ambos os algoritmos sem registrar o tempo.
            medirBellmanFord(grafo, 0);
            medirDijkstra(grafo, 0);

            for (int vez = 1; vez <= 10; vez++) {
                Medicao bellmanFord = medirBellmanFord(grafo, 0);
                Medicao dijkstra = medirDijkstra(grafo, 0);
                linhasBellmanFord.add(entrada + ";Bellman-Ford;" + representacao + ";1;" + vez + ";" + bellmanFord.nanos());
                linhasDijkstra.add(entrada + ";Dijkstra;" + representacao + ";1;" + vez + ";" + dijkstra.nanos());
            }
        }
        salvarResultados(Path.of("resultados", "resultadosBellmanFord"), representacao, linhasBellmanFord);
        salvarResultados(Path.of("resultados", "resultadosDijkstra"), representacao, linhasDijkstra);

    }

    static void salvarResultados(Path pasta, String representacao, List<String> linhas) throws IOException {
        Files.createDirectories(pasta);
        Path saida = pasta.resolve("resultados_" + representacao + ".csv");
        Files.write(saida, linhas);
        System.out.println("Resultados: " + saida.toAbsolutePath().normalize());

        try{
            ProcessBuilder pb = new ProcessBuilder(
                "gnuplot", "plotCSV_TP2.plt"
            );
                    pb.directory(new File("src_grafo"));
                    pb.inheritIO();

                    Process processo = pb.start();
                    int codigoSaida = processo.waitFor();

                    if (codigoSaida == 0) {
                        System.out.println("Graficos gerados com sucesso!");
                    } else {
                        System.out.println("Erro ao gerar os graficos.");
                    }
            }  catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }


    static void cabecalho(String titulo) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("  " + titulo);
        System.out.println("============================================================");
    }

    static void mostrarTempo(long nanos) {
        System.out.printf("Tempo: %.3f ms  (%d ns)%n", nanos / 1_000_000.0, nanos);
    }

    public static void main(String[] args) throws IOException {
        if (args.length == 1 && args[0].equals("teste")) {
            SuiteCorrecao.Relatorio relatorio = SuiteCorrecao.executarTudo(true);
            if (!relatorio.sucesso()) {
                throw new IllegalArgumentException("Falhas na suite automatizada: " + relatorio.getFalhas());
            }
            return;
        }
        if (args.length == 2 && args[0].equals("experimento")) {
            experimentar(Path.of(args[1]));
            return;
        }
        Scanner entrada = new Scanner(System.in);
        Grafo grafo = null;
        while (true) {
            cabecalho("TRABALHO DE GRAFOS");
            System.out.println("Grafo atual: " + (grafo == null
                    ? "nenhum carregado"
                    : grafo.numeroVertices() + " vertices, " + grafo.numeroArestas() + " arestas"));
            System.out.println();
            System.out.println("  Arquivo");
            System.out.println("   1  Carregar .gr");
            System.out.println();
            System.out.println("  Algoritmos");
            System.out.println("   2  Bellman-Ford      6  Dijkstra");
            System.out.println("   3  DFS               7  Floyd-Warshall");
            System.out.println("   4  BFS               8  Ford-Fulkerson");
            System.out.println("   5  Ordenacao top.     9  Kruskal");
            System.out.println("  10  Prim              11  Experimento de desempenho");
            System.out.println("  12  Suite automatizada de correcao");
            System.out.println("   0  Sair");
            System.out.print("\nOpcao: ");
            if (!entrada.hasNextLine()) return;
            try {
                String opcao = entrada.nextLine().trim();
                switch (opcao) {
                    case "0" -> { return; }
                    case "1" -> {
                        cabecalho("CARREGAR GRAFO");
                        System.out.print("Caminho do arquivo .gr: ");
                        String caminho = entrada.nextLine().trim();
                        System.out.println("Tipo:  1 - Direcionado  |  2 - Nao direcionado");
                        System.out.print("Opcao: ");
                        String tipoOpcao = entrada.nextLine().trim();
                        TipoGrafo tipo = switch (tipoOpcao) {
                            case "1" -> TipoGrafo.DIRECIONADO;
                            case "2" -> TipoGrafo.NAO_DIRECIONADO;
                            default -> throw new IllegalArgumentException("Tipo de grafo invalido.");
                        };
                        System.out.println("Representacao:  1 - Matriz  |  2 - Lista de adjacencia");
                        System.out.print("Opcao: ");
                        String representacaoOpcao = entrada.nextLine().trim();
                        boolean matriz = switch (representacaoOpcao) {
                            case "1" -> true;
                            case "2" -> false;
                            default -> throw new IllegalArgumentException("Representacao invalida.");
                        };
                        grafo = LeitorGr.ler(Path.of(caminho), matriz, tipo);
                        System.out.println("\nGrafo carregado com sucesso.");
                        System.out.printf("  Vertices: %d  |  Arestas: %d%n", grafo.numeroVertices(), grafo.numeroArestas());
                    }
                    case "2", "3", "4", "5", "6", "7", "8", "9", "10" -> {
                        if (grafo == null) {
                            System.out.println("Carregue um grafo primeiro.");
                            continue;
                        }
                        int fonte = 1;
                        if (!opcao.equals("5") && !opcao.equals("7") && !opcao.equals("9")) {
                            System.out.println("Vertice de origem (1 a " + grafo.numeroVertices() + "): ");
                            System.out.print("Origem: ");
                            fonte = Integer.parseInt(entrada.nextLine().trim());
                            if (fonte < 1 || fonte > grafo.numeroVertices()) {
                                throw new IllegalArgumentException("Origem invalida.");
                            }
                        }
                        cabecalho(switch (opcao) {
                            case "2" -> "BELLMAN-FORD";
                            case "3" -> "BUSCA EM PROFUNDIDADE (DFS)";
                            case "4" -> "BUSCA EM LARGURA (BFS)";
                            case "5" -> "ORDENACAO TOPOLOGICA";
                            case "6" -> "DIJKSTRA";
                            case "7" -> "FLOYD-WARSHALL";
                            case "8" -> "FORD-FULKERSON";
                            case "9" -> "KRUSKAL";
                            default -> "PRIM";
                        });
                        long inicio, nanos;
                        if (opcao.equals("2")) {
                            Medicao resultado = medirBellmanFord(grafo, fonte - 1);
                            nanos = resultado.nanos();
                            double[] distancias = resultado.distancias();
                            System.out.println("Distancias a partir do vertice " + fonte + ":");
                            for (int i = 0; i < distancias.length; i++) {
                                String valor = Double.isInfinite(distancias[i]) ? "INF" : String.format(Locale.ROOT, "%.2f", distancias[i]);
                                System.out.printf("  V%-3d -> %s%n", i + 1, valor);
                            }
                        }
                        else if (opcao.equals("3") || opcao.equals("4")) {
                            inicio = System.nanoTime();
                            List<Integer> ordem = opcao.equals("4")
                                    ? BFS.buscar(grafo, fonte - 1) : DFS.buscar(grafo, fonte - 1);
                            nanos = System.nanoTime() - inicio;
                            System.out.println("Ordem de visita: " + ordem.stream().map(v -> v + 1).toList());
                        }
                        else if (opcao.equals("5")) {
                            inicio = System.nanoTime();
                            List<Integer> ordem = OrdenacaoTopologica.ordenar(grafo);
                            nanos = System.nanoTime() - inicio;
                            System.out.println("Ordem topologica: " + ordem.stream().map(v -> v + 1).toList());
                        }
                        else if (opcao.equals("6")) {
                            Medicao resultado = medirDijkstra(grafo, fonte - 1);
                            nanos = resultado.nanos();
                            System.out.println("Distancias a partir do vertice " + fonte + ":");
                            for (int i = 0; i < resultado.distancias().length; i++) {
                                String valor = Double.isInfinite(resultado.distancias()[i]) ? "INF" : String.format(Locale.ROOT, "%.2f", resultado.distancias()[i]);
                                System.out.printf("  V%-3d -> %s%n", i + 1, valor);
                            }
                        } else if (opcao.equals("7")) {
                            int n = grafo.numeroVertices();
                            double[][] pesos = new double[n][n];
                            for (int u = 0; u < n; u++) {
                                for (int v = 0; v < n; v++) {
                                    Aresta aresta = grafo.obterAresta(u, v);
                                    pesos[u][v] = aresta == null ? Double.POSITIVE_INFINITY : aresta.getPeso();
                                }
                                pesos[u][u] = Math.min(0, pesos[u][u]);
                            }
                            FloydWarshall floyd = new FloydWarshall();
                            inicio = System.nanoTime();
                            floyd.executarFloydWarshall(pesos, n);
                            nanos = System.nanoTime() - inicio;
                            double[][] matrizDistancias = floyd.getMatrizDistancias();
                            System.out.println("Matriz de distancias:");
                            System.out.print("       ");
                            for (int j = 0; j < n; j++) System.out.printf("%10d", j + 1);
                            System.out.println();
                            for (int i = 0; i < n; i++) {
                                System.out.printf("V%-6d", i + 1);
                                for (int j = 0; j < n; j++) {
                                    String valor = Double.isInfinite(matrizDistancias[i][j])
                                            ? "INF" : String.format(Locale.ROOT, "%.2f", matrizDistancias[i][j]);
                                    System.out.printf("%10s", valor);
                                }
                                System.out.println();
                            }
                        } else if (opcao.equals("8")) {
                            int sorvedouro = grafo.numeroVertices() - 1;
                            if (fonte - 1 == sorvedouro) throw new IllegalArgumentException("Fonte e sorvedouro devem ser distintos.");
                            inicio = System.nanoTime();
                            double fluxo = FordFulkerson.calcular(grafo, fonte - 1, sorvedouro);
                            nanos = System.nanoTime() - inicio;
                            System.out.println("Fluxo maximo: " + fluxo);
                        } else if (opcao.equals("9")) {
                            inicio = System.nanoTime();
                            Kruskal.ResultadoKruskal resultado = Kruskal.executar(grafo);
                            nanos = System.nanoTime() - inicio;
                            System.out.println("Kruskal: " + resultado.getArvore());
                            System.out.println("Custo total: " + resultado.getCustoTotal());
                        } else { // Prim
                            Prim prim = new Prim();
                            inicio = System.nanoTime();
                            prim.executarPrim(grafo, fonte - 1);
                            nanos = System.nanoTime() - inicio;
                            System.out.println("Prim (pesos de ligacao): " + Arrays.toString(prim.getChaves()));
                        }
                        mostrarTempo(nanos);
                    }
                    case "11" -> {
                        cabecalho("EXPERIMENTO DE DESEMPENHO");
                        System.out.println("Pasta dos 15 arquivos .gr (Enter para grafos_samples):");
                        String pasta = entrada.nextLine().trim();
                        experimentar(Path.of(pasta.isEmpty() ? "grafos_samples" : pasta));
                    }
                    case "12" -> {
                        cabecalho("SUITE AUTOMATIZADA DE CORRECAO");
                        SuiteCorrecao.Relatorio relatorio = SuiteCorrecao.executarTudo(true);
                        if (!relatorio.sucesso()) {
                            throw new IllegalArgumentException("Falhas na suite automatizada: " + relatorio.getFalhas());
                        }
                    }
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (IOException | IllegalArgumentException erro) {
                System.out.println("Erro: " + erro.getMessage());
            } catch (NoSuchElementException fim) {
                return;
            }
        }
    }
}
