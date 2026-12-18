package search_algorithms;

import graph_utils.Edge;
import graph_utils.Graph;
import graph_utils.Node;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Finds a least-cost path for nonnegative edge costs and an admissible heuristic
 * whose value at the goal is zero.
 *
 * @author Joao Rabuge
 */
public class AStar extends SearchAlgorithm {
    private static final class Candidate {
        final Node node;
        final long cost;

        Candidate(Node node, long cost) {
            this.node = node;
            this.cost = cost;
        }

        long estimatedTotal() {
            return cost + node.getHeuristic();
        }
    }

    public AStar(Graph graph) {
        super(graph);
    }

    /** Returns the path in traversal order, or null if the goal is unreachable. */
    @Override
    public List<Node> start(Node start, Node goal) {
        Map<Node, Long> bestCost = new HashMap<>();
        Map<Node, Node> predecessor = new HashMap<>();
        PriorityQueue<Candidate> frontier =
                new PriorityQueue<>(Comparator.comparingLong(Candidate::estimatedTotal));
        bestCost.put(start, 0L);
        frontier.add(new Candidate(start, 0));

        while (!frontier.isEmpty()) {
            Candidate current = frontier.remove();
            // A cheaper candidate can enter the queue before the old one is removed.
            if (current.cost != bestCost.get(current.node)) {
                continue;
            }
            if (current.node.equals(goal)) {
                List<Node> path = new ArrayList<>();
                for (Node node = current.node; node != null; node = predecessor.get(node)) {
                    path.add(node);
                }
                Collections.reverse(path);
                return path;
            }
            for (Edge edge : adjacencyList.getOrDefault(current.node, Collections.emptyList())) {
                if (edge.getCost() < 0) {
                    throw new IllegalArgumentException("A* requires nonnegative edge costs");
                }
                Node next = edge.getN1();
                long cost = current.cost + edge.getCost();
                if (cost < bestCost.getOrDefault(next, Long.MAX_VALUE)) {
                    bestCost.put(next, cost);
                    predecessor.put(next, current.node);
                    frontier.add(new Candidate(next, cost));
                }
            }
        }
        return null;
    }
}
