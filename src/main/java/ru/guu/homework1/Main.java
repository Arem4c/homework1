package ru.guu.homework1;

import java.nio.charset.StandardCharsets;
import java.io.PrintStream;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Точка запуска ДЗ1, вариант 4 (код D22):
 * неориентированный граф рисунка 2, алгоритм Флойда–Уоршелла.
 */
public class Main {
    private static final String[] VERTEX_NAMES = {"A", "B", "C", "D", "E", "F"};
    private static final String[][] EDGES = {
            {"A", "B"}, {"B", "C"}, {"B", "D"}, {"B", "E"},
            {"C", "E"}, {"D", "E"}, {"E", "F"}
    };

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Graph graph = createVariantGraph();

        out.println("ДЗ1. Вариант 4 (код D22): алгоритм Флойда–Уоршелла");
        out.println("Неориентированный граф рисунка 2, вес каждого ребра равен 1");
        out.println();
        out.println("Вершины: A, B, C, D, E, F");
        out.println("Рёбра:");
        for (String[] edge : EDGES) {
            out.println("  " + edge[0] + " — " + edge[1] + " (вес 1)");
        }
        out.println();

        FloydWarshallResult result = FloydWarshall.run(graph);

        out.println("Исходная матрица расстояний (INF — ребра нет):");
        out.print(result.formatMatrix(result.getInitialMatrix()));
        out.println();

        out.println("Итоговая матрица кратчайших расстояний:");
        out.print(result.formatMatrix(result.getFinalMatrix()));
        out.println();

        out.println("Отрицательный цикл: "
                + (result.hasNegativeCycle() ? "обнаружен" : "не обнаружен"));

        OptionalInt weight = result.getShortestWeight("A", "F");
        Optional<List<String>> path = result.getPath("A", "F");
        if (weight.isPresent() && path.isPresent()) {
            out.println("Кратчайший путь A -> F: " + String.join(" -> ", path.get()));
            out.println("Вес пути A -> F: " + weight.getAsInt());
        } else {
            out.println("Путь A -> F отсутствует или не определён из-за отрицательного цикла");
        }
    }

    /** Строит граф варианта D22: все рёбра неориентированные, вес 1. */
    public static Graph createVariantGraph() {
        Graph graph = new Graph();
        for (String name : VERTEX_NAMES) {
            graph.addVertex(name);
        }
        for (String[] edge : EDGES) {
            graph.addUndirectedEdge(edge[0], edge[1], 1);
        }
        return graph;
    }
}
