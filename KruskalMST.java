package core;

import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.WeightedQuickUnionUF;

import java.util.ArrayList;
import java.util.List;

public class KruskalMST {
    List<Edge> MST = new ArrayList<>();

    public KruskalMST(Graph G) {
        MinPQ<Edge> pq = new MinPQ<>();
        for (Edge e : G.edges) {
            pq.insert(e);
        }

        WeightedQuickUnionUF uf = new WeightedQuickUnionUF(G.rooms.size());

        while (!pq.isEmpty() && MST.size() < G.rooms.size() - 1) {
            Edge e = pq.delMin();
            int v = e.from.id;
            int w = e.to.id;
            if (!uf.connected(v, w)) {
                uf.union(v, w);
                MST.add(e);
            }
        }
    }

    public List<Edge> getMST() {
        return MST;
    }
}
