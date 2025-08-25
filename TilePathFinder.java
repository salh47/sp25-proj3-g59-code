package core;

import tileengine.Tileset;
import java.util.*;

public class TilePathFinder {
    final Tile[][] world;
    List<Goblin> goblinList;
    Agent agent;
    final int width;
    final int height;

    // First use; can walk anywhere and avoids all goblins
    public TilePathFinder(Tile[][] world, List<Goblin> goblinList) {
        this.world = world;
        this.goblinList = goblinList;
        this.width = world.length;
        this.height = world[0].length;
    }

    // Second use; for Goblins to avoid other Goblins
    public TilePathFinder(Tile[][] world, List<Goblin> goblinList, Agent agent) {
        this.world = world;
        this.goblinList = goblinList;
        this.agent = agent;
        this.width = world.length;
        this.height = world[0].length;
    }

    // True if can step onto this Tile t
    private boolean isWalkable(Tile t) {
        if (t == null) {
            return false;
        }

        for (Goblin goblin : goblinList) {
            if (t.x == goblin.tile.x && t.y == goblin.tile.y && goblin.health > 0 && !agentEquals(goblin)) {
                return false;
            }
        }

        return t.tile != Tileset.WALL && t.tile != Tileset.NOTHING;
    }

    private boolean agentEquals(Agent otherAgent) {
        if (agent != null) {
            return agent == otherAgent;
        }
        return false;
    }

    // Helper Node class
    private static class Node implements Comparable<Node> {
        final Tile tile;
        final Node parent;
        final double g; // cost so far
        final double f; // g + heuristic

        public Node(Tile tile, Node parent, double g, double f) {
            this.tile = tile;
            this.parent = parent;
            this.g = g;
            this.f = f;
        }

        // Compare the costs of Nodes
        @Override
        public int compareTo(Node other) {
            return Double.compare(this.f, other.f);
        }
    }

    // Walks back up the parent chain to build the path list
    private void buildPath(Node endNode, Agent agent) {
        LinkedList<Tile> path = new LinkedList<>();
        for (Node n = endNode; n != null; n = n.parent) {
            path.addFirst(n.tile);
        }
        agent.setPathFindPath(path);
    }

    // When this class already has an agent for the global variable
    public void findPath(Tile start, Tile goal) {
        findPath(start, goal, agent);
    }

    // Finds a path from start -> goal (inclusive), if exists
    public void findPath(Tile start, Tile goal, Agent agent) {
        PriorityQueue<Node> openSet = new PriorityQueue<>();
        Map<Tile, Double> gScore = new HashMap<>();
        Set<Tile> closedSet = new HashSet<>();

        // Track the best node seen so far
        Node bestSoFar = new Node(start, null, 0.0, start.distTo(goal));

        gScore.put(start, 0.0);
        openSet.add(bestSoFar);

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            if (!closedSet.add(current.tile)) {
                continue;
            }

            if (current.tile.distTo(goal) < bestSoFar.tile.distTo(goal)) {
                bestSoFar = current;
            }

            if (current.tile.equals(goal)) {
                buildPath(current, agent);
                return;
            }

            // Check the adjacent tiles to this tile
            for (int[] d : new int[][]{{1,0}, {-1,0}, {0,1}, {0,-1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) {
                int nx = current.tile.x + d[0], ny = current.tile.y + d[1];
                if (nx < 0 || ny < 0 || nx >= width || ny >= height) {
                    continue;
                }

                Tile neighbor = world[nx][ny];
                if (!isWalkable(neighbor) && !neighbor.equals(goal)) {
                    continue;
                }

                double stepCost = agent.getStepCost(neighbor);
                double tentativeG = current.g + stepCost; // cost per step = 1
                double bestG = gScore.getOrDefault(neighbor, Double.POSITIVE_INFINITY);
                if (tentativeG < bestG) {
                    gScore.put(neighbor, tentativeG);
                    double fScore = tentativeG + neighbor.distTo(goal);
                    openSet.add(new Node(neighbor, current, tentativeG, fScore));
                }
            }
        }

        // No path found
        buildPath(bestSoFar, agent);
    }
}
