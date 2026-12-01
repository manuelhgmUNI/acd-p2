import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Main_grafo
{
    private static final Scanner entrada = new Scanner(System.in);

    public static void main(String[] args)
    {
        int opcao;

        do
        {
            System.out.println("\n========== MENU PRINCIPAL ==========");
            System.out.println("1 - Executar experimento de desempenho");
            System.out.println("2 - Executar algoritmos");
            System.out.println("0 - Sair");
            System.out.print("Opcao: ");

            opcao = lerInteiro();

            switch (opcao)
            {
                case 1:
                    gerar_tempos_e_graficos();
                    break;

                case 2:
                    menu_algoritmos();
                    break;

                case 0:
                    System.out.println("Encerrando...");
                    break;

                default:
                    System.out.println("Opcao invalida!");
            }

        } while (opcao != 0);
    }

    private static void menu_algoritmos()
    {
        int opcao;

        do
        {
            System.out.println("\n========== ALGORITMOS ==========");
            System.out.println("1 - Executar um algoritmo");
            System.out.println("2 - Executar todos");
            System.out.println("0 - Voltar");
            System.out.print("Opcao: ");

            opcao = lerInteiro();

            switch (opcao)
            {
                case 1:
                    executar_um_algoritmo();
                    break;

                case 2:
                    executar_todos();
                    break;

                case 0:
                    break;

                default:
                    System.out.println("Opcao invalida!");
            }

        } while (opcao != 0);
    }

    private static int lerInteiro()
    {
        while (!entrada.hasNextInt())
        {
            System.out.print("Digite um numero valido: ");
            entrada.next();
        }

        return entrada.nextInt();
    }

    public static void gerar_tempos_e_graficos()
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
    
    private static void executar_um_algoritmo()
    {
        System.out.println("\n========== ESCOLHER ALGORITMO ==========");
        System.out.println("1 - Dijkstra");
        System.out.println("2 - Bellman-Ford");
        System.out.println("3 - Floyd-Warshall");
        System.out.println("4 - Ford-Fulkerson");
        System.out.println("5 - BFS");
        System.out.println("6 - DFS");
        System.out.println("7 - Ordenacao topologica");
        System.out.println("8 - Kruskal");
        System.out.println("9 - Prim");
        System.out.println("0 - Voltar");
        System.out.print("Opcao: ");

        int algoritmo = lerInteiro();

        if (algoritmo == 0)
            return;

        if (algoritmo < 1 || algoritmo > 9)
        {
            System.out.println("Algoritmo invalido!");
            return;
        }

        String arquivo = escolher_arquivo();

        if (arquivo == null)
            return;

        boolean usarMatriz = escolher_representacao();

        try
        {
            Grafo grafo = LeitorGrafo.carregar(arquivo, usarMatriz);

            System.out.println("\n========== GRAFO CARREGADO ==========");
            System.out.println("Arquivo: " + arquivo);
            System.out.println("Representacao: " + (usarMatriz ? "Matriz" : "Lista"));
            System.out.println("Vertices: " + grafo.getQuantidadeVertices());
            System.out.println("Arestas: " + grafo.getQuantidadeArestas());

            int origem = -1;
            int destino = -1;

            // Algoritmos que precisam de origem.
            if (algoritmo == 1 || algoritmo == 2 ||
                algoritmo == 5 || algoritmo == 6 ||
                algoritmo == 4)
            {
                origem = lerVertice("Vertice de origem: ",
                    grafo.getQuantidadeVertices());
            }

            // Ford-Fulkerson também precisa de destino.
            if (algoritmo == 4)
            {
                destino = lerVertice("Vertice de destino: ",
                    grafo.getQuantidadeVertices());

                while (destino == origem)
                {
                    System.out.println("Origem e destino devem ser diferentes.");
                    destino = lerVertice("Vertice de destino: ",
                        grafo.getQuantidadeVertices());
                }
            }

            executar_algoritmo(algoritmo, grafo, origem, destino);
        }
        catch (IOException e)
        {
            System.out.println("Erro ao carregar grafo: " + e.getMessage());
        }
    }

    private static void executar_todos()
    {
        String arquivo = escolher_arquivo();

        if (arquivo == null)
            return;

        boolean usarMatriz = escolher_representacao();

        try
        {
            Grafo grafo = LeitorGrafo.carregar(arquivo, usarMatriz);

            System.out.println("\n========== GRAFO CARREGADO ==========");
            System.out.println("Arquivo: " + arquivo);
            System.out.println("Representacao: " + (usarMatriz ? "Matriz" : "Lista"));
            System.out.println("Vertices: " + grafo.getQuantidadeVertices());
            System.out.println("Arestas: " + grafo.getQuantidadeArestas());

            int origem = lerVertice("Vertice de origem: ",
                grafo.getQuantidadeVertices());

            int destino = lerVertice("Vertice de destino: ",
                grafo.getQuantidadeVertices());

            while (destino == origem)
            {
                System.out.println("Origem e destino devem ser diferentes.");
                destino = lerVertice("Vertice de destino: ",
                    grafo.getQuantidadeVertices());
            }

            for (int algoritmo = 1; algoritmo <= 9; algoritmo++)
            {
                executar_algoritmo(algoritmo, grafo, origem, destino);
            }
        }
        catch (IOException e)
        {
            System.out.println("Erro ao carregar grafo: " + e.getMessage());
        }
    }

    private static void executar_algoritmo(int algoritmo, Grafo grafo, int origem, int destino)
    {
        System.out.println("\n====================================");

        try
        {
            switch (algoritmo)
            {
                case 1:
                    System.out.println("Dijkstra");

                    Dijkstra dijkstra = new Dijkstra(grafo);
                    double[] distanciasDijkstra = dijkstra.calcular(origem);

                    if (distanciasDijkstra != null)
                    {
                        System.out.println("Distancias: " +
                            Arrays.toString(distanciasDijkstra));
                        System.out.println("Tempo: " + dijkstra.tempo() + " ns");
                    }
                    break;

                case 2:
                    System.out.println("Bellman-Ford");

                    BellmanFord bellman = new BellmanFord(grafo);
                    double[] distanciasBellman = bellman.calcular(origem);

                    if (distanciasBellman != null)
                    {
                        System.out.println("Distancias: " +
                            Arrays.toString(distanciasBellman));
                        System.out.println("Tempo: " + bellman.tempo() + " ns");
                    }
                    break;

                case 3:
                    System.out.println("Floyd-Warshall");

                    FloydWarshall floyd = new FloydWarshall(grafo);
                    double[][] distanciasFloyd = floyd.calcular();

                    if (distanciasFloyd != null)
                    {
                        for (double[] linha : distanciasFloyd)
                        {
                            System.out.println(Arrays.toString(linha));
                        }

                        System.out.println("Tempo: " + floyd.tempo() + " ns");
                    }
                    break;

                case 4:
                    System.out.println("Ford-Fulkerson");

                    FordFulkerson ford = new FordFulkerson(grafo);
                    double fluxo = ford.calcular(origem, destino);

                    if (fluxo >= 0)
                    {
                        System.out.println("Fluxo maximo: " + fluxo);
                        System.out.println("Tempo: " + ford.tempo() + " ns");
                    }
                    break;

                case 5:
                    System.out.println("BFS");
                    BFS bfs = new BFS();
                    List<Integer> resultadoBFS = bfs.executar(grafo, origem);
                    System.out.println("Resultado: " + resultadoBFS);
                    System.out.println("Tempo: " + bfs.tempo() + " ns");
                    break;

                case 6:
                    System.out.println("DFS");
                    DFS dfs = new DFS();
                    List<Integer> resultadoDFS = dfs.executar(grafo, origem);
                    System.out.println("Resultado: " + resultadoDFS);
                    System.out.println("Tempo: " + dfs.tempo() + " ns");
                    break;

                case 7:
                    System.out.println("Ordenacao Topologica");
                    OrdenacaoTopologica topologica = new OrdenacaoTopologica();
                    List<Integer> resultadoTopo = topologica.executar(grafo);
                    System.out.println("Resultado: " + resultadoTopo);
                    System.out.println("Tempo: " + topologica.tempo() + " ns");
                    break;


                case 8:
                    System.out.println("Kruskal");
                    Kruskal kruskal = new Kruskal();
                    List<Aresta> resultadoKruskal = kruskal.executar(grafo);
                    imprimirArestas(resultadoKruskal);
                    System.out.println("Tempo: " + kruskal.tempo() + " ns");
                    break;

                case 9:
                    System.out.println("Prim");
                    Prim prim = new Prim();
                    List<Aresta> resultadoPrim = prim.executar(grafo);
                    imprimirArestas(resultadoPrim);
                    System.out.println("Tempo: " + prim.tempo() + " ns");
                    break;

                default:
                    System.out.println("Algoritmo invalido!");
            }
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            System.out.println("Nao foi possivel executar: " + e.getMessage());
        }
    }
    
    private static String escolher_arquivo()
    {
        Path pasta = Paths.get("src/grafos");

        try
        {
            List<Path> arquivos = new ArrayList<>();

            try (var arquivosPasta = Files.list(pasta))
            {
                arquivosPasta
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".gr"))
                    .sorted()
                    .forEach(arquivos::add);
            }

            if (arquivos.isEmpty())
            {
                System.out.println("Nenhum arquivo .gr encontrado!");
                return null;
            }

            System.out.println("\n========== ESCOLHER GRAFO ==========");

            for (int i = 0; i < arquivos.size(); i++)
            {
                System.out.println((i + 1) + " - " + arquivos.get(i).getFileName());
            }

            System.out.println("0 - Voltar");
            System.out.print("Arquivo: ");

            int opcao = lerInteiro();

            if (opcao == 0)
                return null;

            if (opcao < 1 || opcao > arquivos.size())
            {
                System.out.println("Opcao invalida!");
                return null;
            }

            return arquivos.get(opcao - 1).toString();
        }
        catch (IOException e)
        {
            System.out.println("Erro ao listar arquivos: " + e.getMessage());
            return null;
        }
    }

    private static boolean escolher_representacao()
    {
        System.out.println("\n========== REPRESENTACAO ==========");
        System.out.println("1 - Lista de adjacencia");
        System.out.println("2 - Matriz de adjacencia");
        System.out.print("Opcao: ");

        int opcao;

        do
        {
            opcao = lerInteiro();

            if (opcao != 1 && opcao != 2)
                System.out.print("Opcao invalida. Digite novamente: ");

        } while (opcao != 1 && opcao != 2);

        return opcao == 2;
    }

    private static int lerVertice(String mensagem, int quantidadeVertices)
    {
        int vertice;

        do
        {
            System.out.print(mensagem);
            vertice = lerInteiro();

            if (vertice < 0 || vertice >= quantidadeVertices)
            {
                System.out.println(
                    "Vertice invalido! Utilize valores entre 0 e " +
                    (quantidadeVertices - 1)
                );
            }

        } while (vertice < 0 || vertice >= quantidadeVertices);

        return vertice;
    }

    private static void imprimirArestas(List<Aresta> arestas)
    {
        double pesoTotal = 0;

        for (Aresta aresta : arestas)
        {
            System.out.println(aresta);
            pesoTotal += aresta.getPeso();
        }

        System.out.println("Quantidade de arestas: " + arestas.size());
        System.out.println("Peso total: " + pesoTotal);
    }


}
