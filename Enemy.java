package core;

import java.util.LinkedList;

public class Enemy {
    LinkedList<Tile> path = new LinkedList<>();
    int damage = 1;
    int health = 5;
    Tile tile;

    public Enemy(Tile tile) {
        this.tile = tile;
    }
}
