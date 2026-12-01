
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Kruskal {

    private long tempoExecucao;

    public List<Aresta> executar(Grafo grafo) {

        if (grafo.isDirecionado()) {
            throw new IllegalArgumentException(
                "Kruskal exige um grafo nao direcionado."
            );
        }

        if (!grafo.isPonderado()) {
            throw new IllegalArgumentException(
                "Kruskal exige um grafo ponderado."
            );
        }

        long inicio = System.nanoTime();

        int quantidadeVertices = grafo.getQuantidadeVertices();

        List<Aresta> resultado = new ArrayList<>();

        if (quantidadeVertices <= 1) {
            tempoExecucao = System.nanoTime() - inicio;
            return resultado;
        }

        List<Aresta> arestas = new ArrayList<>();

        for (int origem = 0; origem < quantidadeVertices; origem++) {

            List<Aresta> vizinhos = grafo.getVizinhos(origem);

            for (Aresta aresta : vizinhos) {

                if (origem < aresta.getDestino()) {

                    arestas.add(aresta);
                }
            }
        }

        Collections.sort(
            arestas,
            Comparator.comparingDouble(Aresta::getPeso)
        );

        int[] pai = new int[quantidadeVertices];

        int[] tamanho = new int[quantidadeVertices];

        for (int i = 0; i < quantidadeVertices; i++) {

            pai[i] = i;

            tamanho[i] = 1;
        }

        for (Aresta aresta : arestas) {

            int origem = aresta.getOrigem();

            int destino = aresta.getDestino();

            int raizOrigem = encontrar(pai, origem);

            int raizDestino = encontrar(pai, destino);

            if (raizOrigem != raizDestino) {

                resultado.add(aresta);

                unir(pai, tamanho, raizOrigem, raizDestino);

                if (resultado.size() == quantidadeVertices - 1) {
                    break;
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

    private static int encontrar(int[] pai, int vertice) {

        if (pai[vertice] != vertice) {

            pai[vertice] = encontrar(pai, pai[vertice]);
        }

        return pai[vertice];
    }

    private static void unir(int[] pai, int[] tamanho,
                             int raizA, int raizB) {

        if (tamanho[raizA] < tamanho[raizB]) {

            pai[raizA] = raizB;

            tamanho[raizB] += tamanho[raizA];

        } else {

            pai[raizB] = raizA;

            tamanho[raizA] += tamanho[raizB];
        }
    }

    public long tempo() {
        return tempoExecucao;
    }
}
