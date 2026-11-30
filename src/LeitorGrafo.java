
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


        int arestasLidas = 0; // teste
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

                arestasLidas++; // teste q virou permanente agr kkkk
            }

        }
        
        leitor.close();
        
        //System.out.println("Arestas no arquivo: " + arestasLidas);
        //System.out.println("Arestas únicas: " + grafo.getQuantidadeArestas());

        if (grafo == null)
        {
            throw new IOException("Arquivo de grafo invalido");
        }

        if (arestasLidas != quantidadeArestas)
        {
            throw new IOException("Quantidade de arestas diferente do cabecalho. " +"Esperado: " + quantidadeArestas +" | Encontrado: " + grafo.getQuantidadeArestas());
        }

        return grafo;
    }

    public static void main(String[] args)
    {
        try
        {
            Grafo lista = LeitorGrafo.carregar("grafos/sample100-1980.gr", false);

            System.out.println("Vertices: " + lista.getQuantidadeVertices());
            System.out.println("Arestas: " + lista.getQuantidadeArestas());
        }
        catch (IOException e)
        {
            System.err.println("Erro ao carregar grafo: " + e.getMessage());
        }
    }

}
