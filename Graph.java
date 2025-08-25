package core;

import tileengine.TETile;

import java.util.ArrayList;
import java.util.List;

public class Graph {
    List<Room> rooms;
    List<Edge> edges;

    public Graph(List<Room> rooms) {
        this.rooms = rooms;
        this.edges = new ArrayList<>();

        for (int i = 0; i < rooms.size(); i++) {
            for (int j = i + 1; j < rooms.size(); j++) {
                Room from = rooms.get(i);
                Room to = rooms.get(j);
                int weight = from.center.distTo(to.center);
                this.edges.add(new Edge(from, to, weight));
            }
        }

    }
}
