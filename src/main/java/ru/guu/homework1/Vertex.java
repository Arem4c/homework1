package ru.guu.homework1;

import java.util.LinkedList;
import java.util.List;

/**
 * Вершина графа. Хранит имя и список исходящих рёбер.
 * Класс доработан по сравнению с ЛЗ5: добавлена проверка имени,
 * защищённый доступ к списку рёбер и удобное строковое представление.
 */
public class Vertex {
    private final String name;
    private final LinkedList<Edge> edgeList;

    public Vertex(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя вершины не может быть пустым");
        }
        this.name = name.trim();
        this.edgeList = new LinkedList<>();
    }

    public String getName() {
        return name;
    }

    /** Исходящие рёбра вершины в порядке добавления (только для чтения). */
    public List<Edge> getEdges() {
        return List.copyOf(edgeList);
    }

    void addEdge(Edge edge) {
        if (edge == null) {
            throw new IllegalArgumentException("Ребро не может быть null");
        }
        edgeList.add(edge);
    }

    @Override
    public String toString() {
        return name;
    }
}
