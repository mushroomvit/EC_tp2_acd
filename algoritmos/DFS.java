package algoritmos;

import java.util.ArrayList;
import java.util.List;

import src_grafo.Aresta;
import src_grafo.Grafo;

public class DFS {
    public static class ResultadoDFS {
        private final List<Integer> ordem;
        private final int[] predecessores;
        private final int[] descoberta;
        private final int[] finalizacao;

        public ResultadoDFS(List<Integer> ordem, int[] predecessores, int[] descoberta, int[] finalizacao) {
            this.ordem = ordem;
            this.predecessores = predecessores;
            this.descoberta = descoberta;
            this.finalizacao = finalizacao;
        }

        public List<Integer> getOrdem() {
            return ordem;
        }

        public int[] getPredecessores() {
            return predecessores;
        }

        public int[] getDescoberta() {
            return descoberta;
        }

        public int[] getFinalizacao() {
            return finalizacao;
        }
    }

    public static List<Integer> buscar(Grafo grafo, int origem) {
        return buscarDetalhado(grafo, origem).getOrdem();
    }

    public static ResultadoDFS buscarDetalhado(Grafo grafo, int origem) {
        if (origem < 0 || origem >= grafo.numeroVertices()) {
            throw new IllegalArgumentException("Origem invalida.");
        }
        int n = grafo.numeroVertices();
        boolean[] visitado = new boolean[n];
        int[] predecessores = new int[n];
        int[] descoberta = new int[n];
        int[] finalizacao = new int[n];
        for (int i = 0; i < n; i++) {
            predecessores[i] = -1;
            descoberta[i] = -1;
            finalizacao[i] = -1;
        }

        List<Integer> ordem = new ArrayList<>();
        int[] tempo = new int[] {0};
        visitar(grafo, origem, visitado, ordem, predecessores, descoberta, finalizacao, tempo);
        return new ResultadoDFS(ordem, predecessores, descoberta, finalizacao);
    }

    private static void visitar(
            Grafo grafo,
            int atual,
            boolean[] visitado,
            List<Integer> ordem,
            int[] predecessores,
            int[] descoberta,
            int[] finalizacao,
            int[] tempo) {
        visitado[atual] = true;
        descoberta[atual] = ++tempo[0];
        ordem.add(atual);

        for (Aresta aresta : grafo.adjacentes(atual)) {
            int u = aresta.getU().getId();
            int vizinho = u == atual ? aresta.getV().getId() : u;
            if (!visitado[vizinho]) {
                predecessores[vizinho] = atual;
                visitar(grafo, vizinho, visitado, ordem, predecessores, descoberta, finalizacao, tempo);
            }
        }
        finalizacao[atual] = ++tempo[0];
    }
}
