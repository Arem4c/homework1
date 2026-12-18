package ru.guu.homework1;

/**
 * Исходящее ребро графа: целевая вершина и вес.
 * Доработано по сравнению с ЛЗ5: поля неизменяемые, добавлены проверки.
 */
public class Edge {
    private final int weight;
    private final Vertex target;

    public Edge(int weight, Vertex target) {
        if (target == null) {
            throw new IllegalArgumentException("Целевая вершина не может быть null");
        }
        this.weight = weight;
        this.target = target;
    }

    public int getWeight() {
        return weight;
    }

    public Vertex getTarget() {
        return target;
    }

    @Override
    public String toString() {
        return "-> " + target.getName() + " (вес: " + weight + ")";
    }
}
