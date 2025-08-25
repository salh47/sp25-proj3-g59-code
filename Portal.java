package core;

import tileengine.Tileset;

public class Portal extends Tile {
    int cost;

    public Portal(int x, int y, int cost) {
        this.x = x;
        this.y = y;
        this.cost = cost;
        tile = Tileset.UNLOCKED_DOOR;
        info = "where you can ascend | costs " + cost + " coins";
    }
}
