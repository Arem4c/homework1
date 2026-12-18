package ru.guu.homework1;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Неизменяемый результат алгоритма Флойда–Уоршелла:
 * исходная и итоговая матрицы, матрица следующей вершины для восстановления
 * пути и диагностика отрицательного цикла.
 */
public final class FloydWarshallResult {
    /** Согласованное значение бесконечности (ребра нет / путь не существует). */
    public static final int INF = 1_000_000_000;

    private final String[] vertexNames;
    private final int[][] initialDistances;
    private final int[][] distances;
    private final int[][] next;
    private final boolean negativeCycle;

    FloydWarshallResult(String[] vertexNames, int[][] initialDistances,
                        int[][] distances, int[][] next, boolean negativeCycle) {
        this.vertexNames = vertexNames.clone();
        this.initialDistances = copyMatrix(initialDistances);
        this.distances = copyMatrix(distances);
        this.next = copyMatrix(next);
        this.negativeCycle = negativeCycle;
    }

    public List<String> getVertexNames() {
        return List.of(vertexNames);
    }

    public int[][] getInitialMatrix() {
        return copyMatrix(initialDistances);
    }

    public int[][] getFinalMatrix() {
        return copyMatrix(distances);
    }

    public int getInitialDistance(String from, String to) {
        return initialDistances[indexOf(from)][indexOf(to)];
    }

    /** Итоговое значение из матрицы (INF для недостижимой пары). */
    public int getDistance(String from, String to) {
        return distances[indexOf(from)][indexOf(to)];
    }

    public boolean hasNegativeCycle() {
        return negativeCycle;
    }

    /**
     * Пара (from, to) затронута отрицательным циклом, если существует
     * вершина k с отрицательным значением на диагонали, достижимая из from
     * и из которой достижима to.
     */
    public boolean isAffectedByNegativeCycle(String from, String to) {
        if (!negativeCycle) {
            return false;
        }
        int fromIndex = indexOf(from);
        int toIndex = indexOf(to);
        for (int k = 0; k < vertexNames.length; k++) {
            if (distances[k][k] < 0
                    && distances[fromIndex][k] != INF
                    && distances[k][toIndex] != INF) {
                return true;
            }
        }
        return false;
    }

    /**
     * Есть ли обычный конечный кратчайший путь для пары.
     * Для пар, затронутых отрицательным циклом, возвращает false.
     */
    public boolean hasPath(String from, String to) {
        int fromIndex = indexOf(from);
        int toIndex = indexOf(to);
        return distances[fromIndex][toIndex] != INF
                && !isAffectedByNegativeCycle(from, to);
    }

    /** Вес кратчайшего пути или пустой Optional, если пути нет/он не определён. */
    public OptionalInt getShortestWeight(String from, String to) {
        if (!hasPath(from, to)) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(distances[indexOf(from)][indexOf(to)]);
    }

    /**
     * Восстанавливает путь по матрице next. Возвращает пустой Optional,
     * если пути нет или пара затронута отрицательным циклом.
     */
    public Optional<List<String>> getPath(String from, String to) {
        int fromIndex = indexOf(from);
        int toIndex = indexOf(to);
        if (!hasPath(from, to)) {
            return Optional.empty();
        }
        List<String> path = new ArrayList<>();
        int current = fromIndex;
        path.add(vertexNames[current]);
        int guard = 0;
        while (current != toIndex) {
            int nextVertex = next[current][toIndex];
            if (nextVertex < 0 || nextVertex == current || ++guard > vertexNames.length) {
                throw new IllegalStateException("Не удалось восстановить путь: повреждена матрица next");
            }
            current = nextVertex;
            path.add(vertexNames[current]);
        }
        return Optional.of(List.copyOf(path));
    }

    public String formatDistance(int value) {
        return value == INF ? "INF" : Integer.toString(value);
    }

    /** Форматирует матрицу в виде текстовой таблицы с заголовками вершин. */
    public String formatMatrix(int[][] matrix) {
        if (matrix == null || matrix.length != vertexNames.length) {
            throw new IllegalArgumentException("Матрица не соответствует числу вершин");
        }
        StringBuilder builder = new StringBuilder();
        builder.append(String.format("%4s", ""));
        for (String name : vertexNames) {
            builder.append(String.format("%5s", name));
        }
        builder.append(System.lineSeparator());
        for (int i = 0; i < vertexNames.length; i++) {
            builder.append(String.format("%4s", vertexNames[i]));
            for (int j = 0; j < vertexNames.length; j++) {
                builder.append(String.format("%5s", formatDistance(matrix[i][j])));
            }
            builder.append(System.lineSeparator());
        }
        return builder.toString();
    }

    private int indexOf(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Имя вершины не может быть null");
        }
        for (int i = 0; i < vertexNames.length; i++) {
            if (vertexNames[i].equals(name)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Вершина не найдена в результате: " + name);
    }

    private static int[][] copyMatrix(int[][] source) {
        int[][] copy = new int[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i].clone();
        }
        return copy;
    }
}
