import java.io.IOException;

public class Main_grafo
{
    public static void main(String[] args)
    {
        int repeticoes = 10;

        int[] vertices = {100, 200, 500};

        int[] densidades = {20, 40, 60, 80, 100};

        int[][] arestas = {{1980, 3960, 5940, 7920, 9900}, {7960, 15920, 23880, 31840, 39800}, {49900, 99800, 149700, 199600, 249500}};

        // [algoritmo][representacao][vertices][densidade][repeticao]
        long[][][][][] tempos = new long[2][2][3][5][repeticoes];

        try
        {
            for (int v = 0; v < vertices.length; v++)
            {
                for (int d = 0; d < densidades.length; d++)
                {
                    String arquivo = "src/grafos/sample" + vertices[v] + "-" + arestas[v][d] + ".gr";

                    System.out.println("\n+--------------------------------");
                    System.out.println("| Arquivo: " + arquivo);
                    System.out.println("| Vertices: " + vertices[v]);
                    System.out.println("| Arestas: " + arestas[v][d]);
                    System.out.println("| Densidade: " + densidades[d] / 100.0);
                    System.out.println("+--------------------------------");

                    for (int r = 0; r < repeticoes; r++)
                    {
                        for (int rep = 0; rep < 2; rep++)
                        {
                            // rep 0 = Lista
                            // rep 1 = Matriz

                            Grafo grafo = LeitorGrafo.carregar(arquivo, rep == 1);

                            // Dijkstra
                            Dijkstra dijkstra = new Dijkstra(grafo);
                            dijkstra.calcular(0);
                            tempos[0][rep][v][d][r] = dijkstra.tempo();

                            // Bellman-Ford
                            BellmanFord bellman = new BellmanFord(grafo);
                            bellman.calcular(0);
                            tempos[1][rep][v][d][r] = bellman.tempo();
                        }
                    }
                }
            }
        }
        catch (IOException e)
        {
            System.err.println("Erro ao carregar grafo: " + e.getMessage());
            return;
        }

        System.out.println("\nExperimento finalizado!");

        try
        {
            Graficos.gerar(tempos);
        }
        catch (IOException e)
        {
            System.err.println("Erro ao gerar graficos: " + e.getMessage());
        }
    }
}