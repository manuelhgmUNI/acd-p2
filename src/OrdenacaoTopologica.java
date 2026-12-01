
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class OrdenacaoTopologica {

    private long tempoExecucao;

    public List<Integer> executar(Grafo grafo) {

        if (!grafo.isDirecionado()) {
            throw new IllegalArgumentException(
                "A ordenacao topologica exige um grafo direcionado."
            );
        }

        long inicio = System.nanoTime();

        int quantidadeVertices = grafo.getQuantidadeVertices();

        int[] grauEntrada = new int[quantidadeVertices];

        Queue<Integer> fila = new ArrayDeque<>();

        List<Integer> ordem = new ArrayList<>();

        for (int origem = 0; origem < quantidadeVertices; origem++) {

            List<Aresta> vizinhos = grafo.getVizinhos(origem);

            for (Aresta aresta : vizinhos) {

                int destino = aresta.getDestino();

                grauEntrada[destino]++;
            }
        }

        for (int vertice = 0; vertice < quantidadeVertices; vertice++) {

            if (grauEntrada[vertice] == 0) {

                fila.add(vertice);
            }
        }

        while (!fila.isEmpty()) {

            int atual = fila.poll();

            ordem.add(atual);

            List<Aresta> vizinhos = grafo.getVizinhos(atual);

            for (Aresta aresta : vizinhos) {

                int destino = aresta.getDestino();

                grauEntrada[destino]--;

                if (grauEntrada[destino] == 0) {

                    fila.add(destino);
                }
            }
        }

        tempoExecucao = System.nanoTime() - inicio;

        if (ordem.size() != quantidadeVertices) {

            throw new IllegalStateException(
                "Nao existe ordenacao topologica: o grafo possui ciclo."
            );
        }

        return ordem;
    }

    public long tempo() {
        return tempoExecucao;
    }
}
