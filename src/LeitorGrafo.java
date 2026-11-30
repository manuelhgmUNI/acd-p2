
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class LeitorGrafo
{
    public static Grafo carregar(String caminho, boolean usarMatriz) throws IOException
    {
        BufferedReader leitor = new BufferedReader(new FileReader(caminho));
        Grafo grafo = null;
        String linha;

        int quantidadeVertices = 0;
        int quantidadeArestas = 0;

        while ((linha = leitor.readLine()) != null)
        {
            linha = linha.trim();

            // Ignora linha
            if (linha.isEmpty() || linha.startsWith("c"))
            {
                continue;
            }

            String[] dados = linha.split("\\s+");

            // Identifica o cabecalho
            if (dados[0].equals("p"))
            {
                quantidadeVertices = Integer.parseInt(dados[2]);
                quantidadeArestas = Integer.parseInt(dados[3]);

                // Cria o grafo
                if (usarMatriz)
                {
                    grafo = new GrafoMatrizAdjacencia(quantidadeVertices, true, true);
                }
                else
                {
                    grafo = new GrafoListaAdjacencia(quantidadeVertices, true, true);
                }
            }

            // Identifica aresta
            else if (dados[0].equals("a"))
            {
                if (grafo == null)
                {
                    leitor.close();
                    throw new IOException("Cabecalho do grafo nao encontrado.");
                }

                int origem = Integer.parseInt(dados[1]) - 1;
                int destino = Integer.parseInt(dados[2]) - 1;
                double peso = Double.parseDouble(dados[3]);

                grafo.adicionarAresta(origem, destino, peso);
            }
        }

        leitor.close();

        if (grafo == null)
        {
            throw new IOException("Arquivo de grafo invalido");
        }

        if (grafo.getQuantidadeArestas() != quantidadeArestas)
        {
            throw new IOException("Quantidade de arestas diferente do cabecalho");
        }

        return grafo;
    }
}
