package algoritmos;

import java.util.Arrays;
import src_grafo.Aresta;
import src_grafo.Grafo;

public class BellmanFord {
    public static double[] calcular(Grafo grafo, int fonte) {
        int n = grafo.numeroVertices();
        double[] dist = new double[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        dist[fonte] = 0;
        // Uma melhora na enesima rodada indica um ciclo negativo alcancavel.
        for (int rodada = 1; rodada <= n; rodada++) {
            boolean mudou = false;
            for (int u = 0; u < n; u++) {
                if (dist[u] == Double.POSITIVE_INFINITY) continue;
                for (Aresta aresta : grafo.adjacentes(u)) {
                    int v = aresta.getU().getId() == u ? aresta.getV().getId() : aresta.getU().getId();
                    double candidato = dist[u] + aresta.getPeso();
                    if (candidato < dist[v]) {
                        if (rodada == n) {
                            throw new IllegalArgumentException("Ciclo negativo alcancavel pela origem.");
                        }
                        dist[v] = candidato;
                        mudou = true;
                    }
                }
            }
            if (!mudou) break;
        }
        return dist;
    }
}
