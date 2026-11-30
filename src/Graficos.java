
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.knowm.xchart.ChartEncoder;
import org.knowm.xchart.BoxChart;
import org.knowm.xchart.BoxChartBuilder;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;

public class Graficos
{
    private static final String[] ALGORITMOS = {
        "Dijkstra",
        "Bellman-Ford"
    };

    private static final String[] REPRESENTACOES = {
        "Lista",
        "Matriz"
    };

    private static final int[] VERTICES = {
        100, 200, 500
    };

    private static final int[] DENSIDADES = {
        20, 40, 60, 80, 100
    };

    public static void gerar(long[][][][][] tempos) throws IOException
    {
        Path pasta = Paths.get("resultados");

        Files.createDirectories(pasta.resolve("csv"));
        Files.createDirectories(pasta.resolve("linhas"));
        Files.createDirectories(pasta.resolve("boxplots"));

        gerarCSV(tempos, pasta.resolve("csv/tempos.csv"));

        gerarGraficosLinha(tempos, pasta.resolve("linhas"));

        gerarBoxPlots(tempos, pasta.resolve("boxplots"));

        System.out.println("Graficos gerados em: " + pasta.toAbsolutePath());
    }

    // Exporta todas as execucoes para CSV
    private static void gerarCSV(
            long[][][][][] tempos, Path arquivo) throws IOException
    {
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo))
        {
            escritor.write("Algoritmo,Representacao,Vertices,Densidade,Repeticao,Tempo");
            escritor.newLine();

            for (int a = 0; a < 2; a++)
            {
                for (int rep = 0; rep < 2; rep++)
                {
                    for (int v = 0; v < 3; v++)
                    {
                        for (int d = 0; d < 5; d++)
                        {
                            for (int r = 0; r < tempos[a][rep][v][d].length; r++)
                            {
                                escritor.write(
                                    ALGORITMOS[a] + "," +
                                    REPRESENTACOES[rep] + "," +
                                    VERTICES[v] + "," +
                                    DENSIDADES[d] + "," +
                                    (r + 1) + "," +
                                    tempos[a][rep][v][d][r]
                                );

                                escritor.newLine();
                            }
                        }
                    }
                }
            }
        }
    }

    // Gera 6 graficos de linhas
    private static void gerarGraficosLinha(
            long[][][][][] tempos, Path pasta) throws IOException
    {
        for (int a = 0; a < 2; a++)
        {
            for (int v = 0; v < 3; v++)
            {
                XYChart grafico = new XYChartBuilder()
                    .width(900)
                    .height(600)
                    .title(ALGORITMOS[a] + " - " + VERTICES[v] + " vertices")
                    .xAxisTitle("Densidade (%)")
                    .yAxisTitle("Tempo de execucao")
                    .build();

                List<Double> x = new ArrayList<>();

                for (int d = 0; d < 5; d++)
                {
                    x.add((double) DENSIDADES[d]);
                }

                // Uma linha para lista e outra para matriz
                for (int rep = 0; rep < 2; rep++)
                {
                    List<Double> y = new ArrayList<>();

                    for (int d = 0; d < 5; d++)
                    {
                        double media = calcularMedia(
                            tempos[a][rep][v][d]
                        );

                        y.add(media);
                    }

                    grafico.addSeries(REPRESENTACOES[rep], x, y);
                }

                String nome =
                    ALGORITMOS[a].toLowerCase().replace("-", "") +
                    "_" + VERTICES[v] + "_vertices";

                ChartEncoder.saveChart(grafico,pasta.resolve(nome).toString(),"png");
            }
        }
    }

    
    private static void gerarBoxPlots(long[][][][][] tempos, Path pasta) throws IOException
    {
        for (int a = 0; a < 2; a++)
        {
            for (int rep = 0; rep < 2; rep++)
            {
                BoxChart grafico = new BoxChartBuilder()
                    .width(1100)
                    .height(650)
                    .title(ALGORITMOS[a] + " - " + REPRESENTACOES[rep])
                    .yAxisTitle("Tempo de execucao")
                    .build();

                for (int v = 0; v < 3; v++)
                {
                    for (int d = 0; d < 5; d++)
                    {
                        List<Double> valores = new ArrayList<>();

                        for (int r = 0; r < tempos[a][rep][v][d].length; r++)
                        {
                            valores.add((double) tempos[a][rep][v][d][r]);
                        }

                        grafico.addSeries(VERTICES[v] + " vertices - " + DENSIDADES[d] + "%", valores);
                    }
                }

                String nome = ALGORITMOS[a].toLowerCase().replace("-", "") + "_" + REPRESENTACOES[rep].toLowerCase();

                ChartEncoder.saveChart(grafico,pasta.resolve(nome).toString(),"png");

            }
        }
    }


    private static double calcularMedia(long[] valores)
    {
        double soma = 0;

        for (long valor : valores)
        {
            soma += valor;
        }

        return soma / valores.length;
    }
}
