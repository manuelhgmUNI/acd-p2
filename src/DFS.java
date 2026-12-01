
import java.util.ArrayList;
import java.util.List;

public class DFS {

    private long tempoExecucao;

    public List<Integer> executar(Grafo grafo, int verticeInicial) {

        if (verticeInicial < 0 || verticeInicial >= grafo.getQuantidadeVertices()) {
            throw new IllegalArgumentException("Vertice inicial invalido.");
        }

        boolean[] visitado = new boolean[grafo.getQuantidadeVertices()];

        List<Integer> ordemVisita = new ArrayList<>();

        long inicio = System.nanoTime();

        visitar(grafo, verticeInicial, visitado, ordemVisita);

        tempoExecucao = System.nanoTime() - inicio;

        return ordemVisita;
    }

    private void visitar(Grafo grafo, int atual,
                         boolean[] visitado, List<Integer> ordemVisita) {

        visitado[atual] = true;

        ordemVisita.add(atual);

        List<Aresta> vizinhos = grafo.getVizinhos(atual);

        for (Aresta aresta : vizinhos) {

            int destino = aresta.getDestino();

            if (!visitado[destino]) {

                visitar(grafo, destino, visitado, ordemVisita);
            }
        }
    }

    public long tempo() {
        return tempoExecucao;
    }
}
