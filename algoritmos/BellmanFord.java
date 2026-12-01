package algoritmos;

import java.util.Arrays;

import src_grafo.Aresta;
import src_grafo.Grafo;

public class BellmanFord {
    public static class ResultadoBellmanFord {
        private final double[] distancias;
        private final int[] predecessores;

        public ResultadoBellmanFord(double[] distancias, int[] predecessores) {
            this.distancias = distancias;
            this.predecessores = predecessores;
        }

        public double[] getDistancias() {
            return distancias;
        }

        public int[] getPredecessores() {
            return predecessores;
        }
    }

    public static double[] calcular(Grafo grafo, int fonte) {
        return calcularDetalhado(grafo, fonte).getDistancias();
    }

    public static ResultadoBellmanFord calcularDetalhado(Grafo grafo, int fonte) {
        if (fonte < 0 || fonte >= grafo.numeroVertices()) {
            throw new IllegalArgumentException("Origem invalida.");
        }
        int n = grafo.numeroVertices();
        double[] dist = new double[n];
        int[] predecessores = new int[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(predecessores, -1);
        dist[fonte] = 0;

        // Uma melhora na enesima rodada indica um ciclo negativo alcancavel.
        for (int rodada = 1; rodada <= n; rodada++) {
            boolean mudou = false;
            for (int u = 0; u < n; u++) {
                if (dist[u] == Double.POSITIVE_INFINITY) {
                    continue;
                }
                for (Aresta aresta : grafo.adjacentes(u)) {
                    int v = aresta.getU().getId() == u ? aresta.getV().getId() : aresta.getU().getId();
                    double candidato = dist[u] + aresta.getPeso();
                    if (candidato < dist[v]) {
                        if (rodada == n) {
                            throw new IllegalArgumentException("Ciclo negativo alcancavel pela origem.");
                        }
                        dist[v] = candidato;
                        predecessores[v] = u;
                        mudou = true;
                    }
                }
            }
            if (!mudou) {
                break;
            }
        }
        return new ResultadoBellmanFord(dist, predecessores);
    }
}
