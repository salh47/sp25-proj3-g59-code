package core;

public class Edge implements Comparable<Edge> {
    Room from;
    Room to;
    int weight;

    public Edge(Room from, Room to, int weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    @Override
    public int compareTo(Edge e) {
        return this.weight - e.weight;
    }
}
