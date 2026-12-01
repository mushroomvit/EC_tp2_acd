package algoritmos;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import src_grafo.Aresta;
import src_grafo.Grafo;

public class BFS {
    public static class ResultadoBFS {
        private final List<Integer> ordem;
        private final int[] predecessores;
        private final int[] distancias;

        public ResultadoBFS(List<Integer> ordem, int[] predecessores, int[] distancias) {
            this.ordem = ordem;
            this.predecessores = predecessores;
            this.distancias = distancias;
        }

        public List<Integer> getOrdem() {
            return ordem;
        }

        public int[] getPredecessores() {
            return predecessores;
        }

        public int[] getDistancias() {
            return distancias;
        }
    }

    public static List<Integer> buscar(Grafo grafo, int origem) {
        return buscarDetalhado(grafo, origem).getOrdem();
    }

    public static ResultadoBFS buscarDetalhado(Grafo grafo, int origem) {
        if (origem < 0 || origem >= grafo.numeroVertices()) {
            throw new IllegalArgumentException("Origem invalida.");
        }
        int n = grafo.numeroVertices();
        int[] predecessores = new int[n];
        int[] distancias = new int[n];
        for (int i = 0; i < n; i++) {
            predecessores[i] = -1;
            distancias[i] = -1;
        }

        boolean[] visitado = new boolean[n];
        List<Integer> ordem = new ArrayList<>();
        ArrayDeque<Integer> fila = new ArrayDeque<>();
        visitado[origem] = true;
        distancias[origem] = 0;
        fila.addLast(origem);

        while (!fila.isEmpty()) {
            int atual = fila.removeFirst();
            ordem.add(atual);
            for (Aresta aresta : grafo.adjacentes(atual)) {
                int u = aresta.getU().getId();
                int vizinho = u == atual ? aresta.getV().getId() : u;
                if (!visitado[vizinho]) {
                    visitado[vizinho] = true;
                    predecessores[vizinho] = atual;
                    distancias[vizinho] = distancias[atual] + 1;
                    fila.addLast(vizinho);
                }
            }
        }
        return new ResultadoBFS(ordem, predecessores, distancias);
    }
}
