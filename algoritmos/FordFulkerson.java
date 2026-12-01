package algoritmos;

import java.util.ArrayDeque;

import src_grafo.Aresta;
import src_grafo.Grafo;
import src_grafo.TipoGrafo;

public class FordFulkerson {
    public static class ResultadoFordFulkerson {
        private final double fluxoMaximo;
        private final double[][] capacidade;
        private final double[][] fluxo;
        private final double[][] residual;
        private final boolean[] ladoFonteNoCorte;

        public ResultadoFordFulkerson(
                double fluxoMaximo,
                double[][] capacidade,
                double[][] fluxo,
                double[][] residual,
                boolean[] ladoFonteNoCorte) {
            this.fluxoMaximo = fluxoMaximo;
            this.capacidade = capacidade;
            this.fluxo = fluxo;
            this.residual = residual;
            this.ladoFonteNoCorte = ladoFonteNoCorte;
        }

        public double getFluxoMaximo() {
            return fluxoMaximo;
        }

        public double[][] getCapacidade() {
            return capacidade;
        }

        public double[][] getFluxo() {
            return fluxo;
        }

        public double[][] getResidual() {
            return residual;
        }

        public boolean[] getLadoFonteNoCorte() {
            return ladoFonteNoCorte;
        }
    }

    public static double calcular(Grafo grafo, int fonte, int sorvedouro) {
        return calcularDetalhado(grafo, fonte, sorvedouro).getFluxoMaximo();
    }

    public static ResultadoFordFulkerson calcularDetalhado(Grafo grafo, int fonte, int sorvedouro) {
        if (fonte < 0 || sorvedouro < 0 || fonte >= grafo.numeroVertices() || sorvedouro >= grafo.numeroVertices()) {
            throw new IllegalArgumentException("Fonte ou sorvedouro invalidos.");
        }
        if (fonte == sorvedouro) {
            throw new IllegalArgumentException("Fonte e sorvedouro devem ser distintos.");
        }
        if (grafo.tipo() != TipoGrafo.DIRECIONADO) {
            throw new IllegalArgumentException("Ford-Fulkerson exige um grafo direcionado.");
        }

        int n = grafo.numeroVertices();
        double[][] capacidade = new double[n][n];
        double[][] capacidadeResidual = new double[n][n];

        for (Aresta aresta : grafo.arestas()) {
            if (aresta.getPeso() < 0) {
                throw new IllegalArgumentException("As capacidades nao podem ser negativas.");
            }
            int u = aresta.getU().getId();
            int v = aresta.getV().getId();
            capacidade[u][v] = aresta.getPeso();
            capacidadeResidual[u][v] = aresta.getPeso();
        }

        double fluxoMaximo = 0.0;
        int[] pai = new int[n];
        while (bfs(n, capacidadeResidual, fonte, sorvedouro, pai)) {
            double fluxoCaminho = Double.POSITIVE_INFINITY;
            int v = sorvedouro;
            while (v != fonte) {
                int u = pai[v];
                fluxoCaminho = Math.min(fluxoCaminho, capacidadeResidual[u][v]);
                v = pai[v];
            }

            v = sorvedouro;
            while (v != fonte) {
                int u = pai[v];
                capacidadeResidual[u][v] -= fluxoCaminho;
                capacidadeResidual[v][u] += fluxoCaminho;
                v = pai[v];
            }
            fluxoMaximo += fluxoCaminho;
        }

        double[][] fluxo = new double[n][n];
        for (int u = 0; u < n; u++) {
            for (int v = 0; v < n; v++) {
                if (capacidade[u][v] > 0) {
                    fluxo[u][v] = capacidade[u][v] - capacidadeResidual[u][v];
                }
            }
        }

        boolean[] ladoFonteNoCorte = verticesAlcancaveisNoResidual(capacidadeResidual, fonte);

        return new ResultadoFordFulkerson(
                fluxoMaximo,
                capacidade,
                fluxo,
                copiarMatriz(capacidadeResidual),
                ladoFonteNoCorte);
    }

    private static boolean bfs(int n, double[][] capacidadeResidual, int fonte, int sorvedouro, int[] pai) {
        boolean[] visitado = new boolean[n];
        ArrayDeque<Integer> fila = new ArrayDeque<>();

        fila.addLast(fonte);
        visitado[fonte] = true;
        pai[fonte] = -1;

        while (!fila.isEmpty()) {
            int u = fila.removeFirst();

            for (int v = 0; v < n; v++) {
                if (!visitado[v] && capacidadeResidual[u][v] > 0) {
                    if (v == sorvedouro) {
                        pai[v] = u;
                        return true;
                    }
                    visitado[v] = true;
                    pai[v] = u;
                    fila.addLast(v);
                }
            }
        }
        return false;
    }

    private static boolean[] verticesAlcancaveisNoResidual(double[][] residual, int fonte) {
        int n = residual.length;
        boolean[] visitado = new boolean[n];
        ArrayDeque<Integer> fila = new ArrayDeque<>();
        fila.addLast(fonte);
        visitado[fonte] = true;

        while (!fila.isEmpty()) {
            int u = fila.removeFirst();
            for (int v = 0; v < n; v++) {
                if (!visitado[v] && residual[u][v] > 0) {
                    visitado[v] = true;
                    fila.addLast(v);
                }
            }
        }
        return visitado;
    }

    private static double[][] copiarMatriz(double[][] matriz) {
        double[][] copia = new double[matriz.length][];
        for (int i = 0; i < matriz.length; i++) {
            copia[i] = matriz[i].clone();
        }
        return copia;
    }
}
