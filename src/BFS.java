
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class BFS {

    private long tempoExecucao;

    public List<Integer> executar(Grafo grafo, int verticeInicial) {

        if (verticeInicial < 0 || verticeInicial >= grafo.getQuantidadeVertices()) {
            throw new IllegalArgumentException("Vertice inicial invalido.");
        }

        long inicio = System.nanoTime();

        boolean[] visitado = new boolean[grafo.getQuantidadeVertices()];

        Queue<Integer> fila = new LinkedList<>();

        List<Integer> ordemVisita = new ArrayList<>();

        visitado[verticeInicial] = true;

        fila.add(verticeInicial);

        while (!fila.isEmpty()) {

            int atual = fila.poll();

            ordemVisita.add(atual);

            List<Aresta> vizinhos = grafo.getVizinhos(atual);

            for (Aresta aresta : vizinhos) {

                int destino = aresta.getDestino();

                if (!visitado[destino]) {

                    visitado[destino] = true;

                    fila.add(destino);
                }
            }
        }

        tempoExecucao = System.nanoTime() - inicio;

        return ordemVisita;
    }

    public long tempo() {
        return tempoExecucao;
    }
}
