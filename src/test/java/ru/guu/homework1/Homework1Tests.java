package ru.guu.homework1;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Homework1Tests {

    @Test
    void variantGraph_matrixPathAndWeight() {
        Graph graph = Main.createVariantGraph();
        FloydWarshallResult result = FloydWarshall.run(graph);

        assertFalse(result.hasNegativeCycle());
        assertEquals(List.of("A", "B", "C", "D", "E", "F"), result.getVertexNames());

        // Исходная матрица: диагональ 0, существующие рёбра 1, остальное INF.
        assertEquals(0, result.getInitialDistance("A", "A"));
        assertEquals(1, result.getInitialDistance("A", "B"));
        assertEquals(1, result.getInitialDistance("B", "A"));
        assertEquals(1, result.getInitialDistance("E", "F"));
        assertEquals(1, result.getInitialDistance("F", "E"));
        assertEquals(FloydWarshallResult.INF, result.getInitialDistance("A", "F"));
        assertEquals(FloydWarshallResult.INF, result.getInitialDistance("C", "D"));

        int[][] expected = {
                {0, 1, 2, 2, 2, 3},
                {1, 0, 1, 1, 1, 2},
                {2, 1, 0, 2, 1, 2},
                {2, 1, 2, 0, 1, 2},
                {2, 1, 1, 1, 0, 1},
                {3, 2, 2, 2, 1, 0}
        };
        assertArrayEquals(expected, result.getFinalMatrix());

        assertEquals(OptionalInt.of(3), result.getShortestWeight("A", "F"));
        assertEquals(Optional.of(List.of("A", "B", "E", "F")), result.getPath("A", "F"));
        assertEquals(Optional.of(List.of("F", "E", "B", "A")), result.getPath("F", "A"));
        assertTrue(result.hasPath("A", "F"));
    }

    @Test
    void singleVertex_pathToItself() {
        Graph graph = new Graph();
        graph.addVertex("A");

        FloydWarshallResult result = FloydWarshall.run(graph);

        assertEquals(0, result.getDistance("A", "A"));
        assertEquals(OptionalInt.of(0), result.getShortestWeight("A", "A"));
        assertEquals(Optional.of(List.of("A")), result.getPath("A", "A"));
        assertFalse(result.hasNegativeCycle());
        assertThrows(IllegalArgumentException.class, () -> result.getDistance("A", "B"));
    }

    @Test
    void unreachableTarget() {
        Graph graph = new Graph();
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("E");
        graph.addVertex("F");
        graph.addUndirectedEdge("A", "B", 1);
        graph.addUndirectedEdge("E", "F", 1);

        FloydWarshallResult result = FloydWarshall.run(graph);

        assertEquals(FloydWarshallResult.INF, result.getDistance("A", "F"));
        assertEquals(OptionalInt.empty(), result.getShortestWeight("A", "F"));
        assertEquals(Optional.empty(), result.getPath("A", "F"));
        assertFalse(result.hasPath("A", "F"));
        assertFalse(result.hasPath("B", "E"));
        assertTrue(result.hasPath("A", "B"));
    }

    @Test
    void graphWithCycle_shortestPaths() {
        Graph graph = directedGraph("A", "B", "C");
        graph.addEdge("A", "B", 4);
        graph.addEdge("B", "C", 1);
        graph.addEdge("C", "A", 1);

        FloydWarshallResult result = FloydWarshall.run(graph);

        assertFalse(result.hasNegativeCycle());
        assertEquals(5, result.getDistance("A", "C"));
        assertEquals(Optional.of(List.of("A", "B", "C")), result.getPath("A", "C"));
        assertEquals(4, result.getDistance("A", "B"));
        assertEquals(Optional.of(List.of("A", "B")), result.getPath("A", "B"));
        assertEquals(5, result.getDistance("C", "B"));
        assertEquals(Optional.of(List.of("C", "A", "B")), result.getPath("C", "B"));
        assertEquals(1, result.getDistance("C", "A"));
        assertEquals(Optional.of(List.of("C", "A")), result.getPath("C", "A"));
        assertEquals(0, result.getDistance("C", "C"));
        assertEquals(Optional.of(List.of("C")), result.getPath("C", "C"));
    }

    @Test
    void acyclicTree_paths() {
        Graph graph = directedGraph("A", "B", "C", "D", "E");
        graph.addEdge("A", "B", 2);
        graph.addEdge("B", "C", 3);
        graph.addEdge("A", "D", 10);
        graph.addEdge("D", "E", 1);

        FloydWarshallResult result = FloydWarshall.run(graph);

        assertFalse(result.hasNegativeCycle());
        assertEquals(OptionalInt.of(5), result.getShortestWeight("A", "C"));
        assertEquals(Optional.of(List.of("A", "B", "C")), result.getPath("A", "C"));
        assertEquals(OptionalInt.of(11), result.getShortestWeight("A", "E"));
        assertEquals(Optional.of(List.of("A", "D", "E")), result.getPath("A", "E"));
        assertEquals(FloydWarshallResult.INF, result.getDistance("C", "E"));
        assertEquals(FloydWarshallResult.INF, result.getDistance("E", "A"));
    }

    @Test
    void negativeCycleDetectedAffectedPairsRejected() {
        Graph graph = directedGraph("A", "B", "C", "D", "E");
        graph.addEdge("A", "B", 1);
        graph.addEdge("B", "C", -3);
        graph.addEdge("C", "B", 1);
        graph.addEdge("B", "D", 5);

        FloydWarshallResult result = FloydWarshall.run(graph);

        assertTrue(result.hasNegativeCycle());
        assertTrue(result.isAffectedByNegativeCycle("B", "B"));
        assertTrue(result.isAffectedByNegativeCycle("A", "D"));
        assertTrue(result.isAffectedByNegativeCycle("C", "D"));

        assertFalse(result.hasPath("A", "D"));
        assertEquals(OptionalInt.empty(), result.getShortestWeight("A", "D"));
        assertEquals(Optional.empty(), result.getPath("A", "D"));
        assertEquals(Optional.empty(), result.getPath("B", "C"));

        // Изолированная вершина не затронута отрицательным циклом.
        assertFalse(result.isAffectedByNegativeCycle("E", "E"));
        assertTrue(result.hasPath("E", "E"));
        assertEquals(Optional.of(List.of("E")), result.getPath("E", "E"));
    }

    @Test
    void repeatedRunOnSameGraphIsDeterministicAndDoesNotMutateGraph() {
        Graph graph = Main.createVariantGraph();
        FloydWarshallResult first = FloydWarshall.run(graph);
        FloydWarshallResult second = FloydWarshall.run(graph);

        assertArrayEquals(first.getFinalMatrix(), second.getFinalMatrix());
        assertEquals(first.getPath("A", "F"), second.getPath("A", "F"));
        assertEquals(6, graph.vertexCount());
        assertEquals(4, graph.getEdgesFrom("B").size());
        assertEquals(1, graph.getEdgesFrom("A").size());
        assertEquals(1, graph.getEdgesFrom("F").size());
    }

    @Test
    void tieKeepsFirstFoundPath() {
        Graph graph = directedGraph("A", "B", "C", "D");
        graph.addEdge("A", "B", 1);
        graph.addEdge("A", "C", 1);
        graph.addEdge("B", "D", 1);
        graph.addEdge("C", "D", 1);

        FloydWarshallResult result = FloydWarshall.run(graph);

        assertEquals(2, result.getDistance("A", "D"));
        assertEquals(Optional.of(List.of("A", "B", "D")), result.getPath("A", "D"));
    }

    @Test
    void model_addEdgesAndValidation() {
        Graph graph = new Graph();
        Vertex a = graph.addVertex("A");
        Vertex b = graph.addVertex("B");
        graph.addUndirectedEdge(a, b, 1);
        graph.addEdge("A", "B", 2);

        assertEquals(2, a.getEdges().size());
        assertEquals(1, b.getEdges().size());
        assertEquals(1, a.getEdges().get(0).getWeight());
        assertEquals("B", a.getEdges().get(0).getTarget().getName());

        assertThrows(IllegalArgumentException.class, () -> graph.addVertex("A"));
        assertThrows(IllegalArgumentException.class, () -> graph.addVertex(new Vertex("A")));
        assertThrows(IllegalArgumentException.class, () -> graph.getVertex("Z"));
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge("A", "Z", 1));
        assertThrows(IllegalArgumentException.class, () -> new Vertex("  "));
    }

    @Test
    void resultIsImmutableAndMatrixFormattingUsesInf() {
        FloydWarshallResult result = FloydWarshall.run(Main.createVariantGraph());

        int[][] finalMatrix = result.getFinalMatrix();
        finalMatrix[0][5] = 999;
        assertEquals(3, result.getDistance("A", "F"));

        int[][] initialMatrix = result.getInitialMatrix();
        initialMatrix[0][1] = 123;
        assertEquals(1, result.getInitialDistance("A", "B"));

        String initialText = result.formatMatrix(result.getInitialMatrix());
        assertTrue(initialText.contains("INF"));
        assertTrue(initialText.lines().findFirst().orElseThrow().contains("A"));
        assertTrue(initialText.lines().findFirst().orElseThrow().contains("F"));
        assertEquals("INF", result.formatDistance(FloydWarshallResult.INF));
        assertEquals("-5", result.formatDistance(-5));
    }

    private static Graph directedGraph(String... names) {
        Graph graph = new Graph();
        for (String name : names) {
            graph.addVertex(name);
        }
        return graph;
    }
}
