package core;

import tileengine.TETile;
import tileengine.Tileset;

import java.awt.*;

public class Coin extends Tile {
    int value;

    public Coin(int x, int y, int value) {
        super(x, y);
        this.value = value;
        tile = new TETile('$', Color.YELLOW, Color.BLACK, "coin", 0);
        this.info = "a coin with " + value + " value";
    }
}
