package ru.guu.homework1;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Граф со списком вершин и списками смежности.
 * Для неориентированного графа (тип 2) связь добавляется в обе стороны
 * методом {@link #addUndirectedEdge(Vertex, Vertex, int)}.
 */
public class Graph {
    private final List<Vertex> vertices;
    private final Map<String, Vertex> indexByName;

    public Graph() {
        this.vertices = new ArrayList<>();
        this.indexByName = new LinkedHashMap<>();
    }

    public Vertex addVertex(Vertex vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Вершина не может быть null");
        }
        if (indexByName.containsKey(vertex.getName())) {
            throw new IllegalArgumentException("Вершина уже добавлена: " + vertex.getName());
        }
        vertices.add(vertex);
        indexByName.put(vertex.getName(), vertex);
        return vertex;
    }

    public Vertex addVertex(String name) {
        Vertex vertex = new Vertex(name);
        addVertex(vertex);
        return vertex;
    }

    /** Добавляет ориентированное ребро from -> to. */
    public void addEdge(Vertex from, Vertex to, int weight) {
        requireKnown(from);
        requireKnown(to);
        from.addEdge(new Edge(weight, to));
    }

    public void addEdge(String fromName, String toName, int weight) {
        addEdge(getVertex(fromName), getVertex(toName), weight);
    }

    /**
     * Добавляет неориентированное ребро: две дуги одинакового веса.
     * Для петли (from == to) добавляется одна дуга.
     */
    public void addUndirectedEdge(Vertex from, Vertex to, int weight) {
        requireKnown(from);
        requireKnown(to);
        from.addEdge(new Edge(weight, to));
        if (!from.getName().equals(to.getName())) {
            to.addEdge(new Edge(weight, from));
        }
    }

    public void addUndirectedEdge(String fromName, String toName, int weight) {
        addUndirectedEdge(getVertex(fromName), getVertex(toName), weight);
    }

    public Vertex getVertex(String name) {
        Vertex vertex = indexByName.get(name);
        if (vertex == null) {
            throw new IllegalArgumentException("Вершина не найдена: " + name);
        }
        return vertex;
    }

    public List<Vertex> getVertices() {
        return Collections.unmodifiableList(vertices);
    }

    public List<Edge> getEdgesFrom(String name) {
        return getVertex(name).getEdges();
    }

    public int vertexCount() {
        return vertices.size();
    }

    /** Печать списков смежности (используется в демонстрационных целях). */
    public void printGraph() {
        for (Vertex vertex : vertices) {
            System.out.print("Вершина " + vertex.getName() + ": ");
            for (Edge edge : vertex.getEdges()) {
                System.out.print(edge + " ");
            }
            System.out.println();
        }
    }

    private void requireKnown(Vertex vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Вершина не может быть null");
        }
        Vertex known = indexByName.get(vertex.getName());
        if (known == null || known != vertex) {
            throw new IllegalArgumentException("Вершина не принадлежит этому графу: " + vertex.getName());
        }
    }
}
