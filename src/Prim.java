
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class Prim {

    private long tempoExecucao;

    public List<Aresta> executar(Grafo grafo) {

        if (grafo.isDirecionado()) {
            throw new IllegalArgumentException(
                "Prim exige um grafo nao direcionado."
            );
        }

        if (!grafo.isPonderado()) {
            throw new IllegalArgumentException(
                "Prim exige um grafo ponderado."
            );
        }

        long inicio = System.nanoTime();

        int quantidadeVertices = grafo.getQuantidadeVertices();

        List<Aresta> resultado = new ArrayList<>();

        if (quantidadeVertices <= 1) {
            tempoExecucao = System.nanoTime() - inicio;
            return resultado;
        }

        boolean[] visitado = new boolean[quantidadeVertices];

        PriorityQueue<Aresta> fila = new PriorityQueue<>(
            Comparator.comparingDouble(Aresta::getPeso)
        );

        visitado[0] = true;

        fila.addAll(grafo.getVizinhos(0));

        while (!fila.isEmpty() &&
               resultado.size() < quantidadeVertices - 1) {

            Aresta aresta = fila.poll();

            int origem = aresta.getOrigem();

            int destino = aresta.getDestino();

            if (visitado[origem] && visitado[destino]) {
                continue;
            }

            int novoVertice;

            if (visitado[origem]) {
                novoVertice = destino;
            } else {
                novoVertice = origem;
            }

            resultado.add(aresta);

            visitado[novoVertice] = true;

            for (Aresta vizinho : grafo.getVizinhos(novoVertice)) {

                int destinoVizinho = vizinho.getDestino();

                if (!visitado[destinoVizinho]) {

                    fila.add(vizinho);
                }
            }
        }

        tempoExecucao = System.nanoTime() - inicio;

        if (resultado.size() != quantidadeVertices - 1) {

            throw new IllegalStateException(
                "Nao existe arvore geradora minima: grafo desconexo."
            );
        }

        return resultado;
    }

    public long tempo() {
        return tempoExecucao;
    }
}
