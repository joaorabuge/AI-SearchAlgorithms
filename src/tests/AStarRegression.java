package tests;

import graph_utils.Graph;
import graph_utils.Node;
import search_algorithms.AStar;

import java.util.Arrays;
import java.util.List;

public class AStarRegression {
    private static void expectPath(List<Node> actual, Node... expected) {
        if (!Arrays.asList(expected).equals(actual)) {
            throw new AssertionError("Unexpected path, expected " + expected.length + " nodes");
        }
    }

    public static void main(String[] args) {
        Node start = new Node("start");
        Node a = new Node("a");
        Node b = new Node("b", 3);
        Node goal = new Node("goal");
        Graph graph = new Graph();
        graph.addEdge(start, a, 3);
        graph.addEdge(start, b, 1);
        graph.addEdge(b, a, 1);
        graph.addEdge(a, b, 0);
        graph.addEdge(a, goal, 2);

        // b's admissible heuristic delays it until after a has been expanded.
        AStar search = new AStar(graph);
        expectPath(search.startSearch(start, new Node("goal")), start, b, a, goal);
        expectPath(search.startSearch(b, goal), b, a, goal);
        expectPath(search.start(goal, new Node("goal")), goal);
        if (search.startSearch(goal, start) != null) {
            throw new AssertionError("No edges leave the goal");
        }

        Graph large = new Graph();
        large.addEdge(start, a, 1);
        large.addEdge(a, b, Integer.MAX_VALUE);
        large.addEdge(b, goal, 10);
        large.addEdge(start, goal, Integer.MAX_VALUE - 1);
        expectPath(new AStar(large).startSearch(start, goal), start, goal);
    }
}
