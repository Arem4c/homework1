package ru.guu.homework1;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Реализация алгоритма Флойда–Уоршелла для графа с целочисленными весами.
 * Алгоритм не изменяет граф и не печатает данные: возвращает объект результата.
 */
public final class FloydWarshall {
    private FloydWarshall() {
    }

    public static FloydWarshallResult run(Graph graph) {
        Objects.requireNonNull(graph, "Граф не может быть null");
        List<Vertex> vertices = graph.getVertices();
        int n = vertices.size();

        Map<Vertex, Integer> indexByVertex = new LinkedHashMap<>();
        String[] names = new String[n];
        for (int i = 0; i < n; i++) {
            Vertex vertex = vertices.get(i);
            indexByVertex.put(vertex, i);
            names[i] = vertex.getName();
        }

        int[][] distances = new int[n][n];
        int[][] next = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                distances[i][j] = (i == j) ? 0 : FloydWarshallResult.INF;
                next[i][j] = (i == j) ? i : -1;
            }
        }

        // Начальная матрица: существующие дуги получают свой вес.
        // При нескольких дугах между парой берётся минимальный вес.
        for (int i = 0; i < n; i++) {
            Vertex from = vertices.get(i);
            for (Edge edge : from.getEdges()) {
                Integer toIndex = indexByVertex.get(edge.getTarget());
                if (toIndex == null) {
                    throw new IllegalArgumentException(
                            "Ребро ведёт в вершину, не принадлежащую графу: " + edge.getTarget());
                }
                int j = toIndex;
                if (edge.getWeight() < distances[i][j]) {
                    distances[i][j] = edge.getWeight();
                    next[i][j] = j;
                }
            }
        }

        int[][] initial = new int[n][];
        for (int i = 0; i < n; i++) {
            initial[i] = distances[i].clone();
        }

        // Основной тройной цикл Флойда–Уоршелла.
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                if (distances[i][k] == FloydWarshallResult.INF) {
                    continue;
                }
                for (int j = 0; j < n; j++) {
                    if (distances[k][j] == FloydWarshallResult.INF) {
                        continue;
                    }
                    long candidate = (long) distances[i][k] + distances[k][j];
                    if (candidate < distances[i][j] && candidate > Integer.MIN_VALUE) {
                        distances[i][j] = (int) candidate;
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        boolean negativeCycle = false;
        for (int i = 0; i < n; i++) {
            if (distances[i][i] < 0) {
                negativeCycle = true;
                break;
            }
        }

        return new FloydWarshallResult(names, initial, distances, next, negativeCycle);
    }
}
