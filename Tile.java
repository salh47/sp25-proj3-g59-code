package core;

import static core.Main.World;

import tileengine.TETile;
import tileengine.Tileset;

import java.util.Arrays;

public class Tile {
    int x;
    int y;
    public TETile tile;
    String info;
    boolean visible;
    boolean seen;

    public Tile(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Tile(int x, int y, TETile tile) {
        this(x, y);
        this.tile = tile;
        info = tile.description();
    }

    public Tile() {

    }

    public int distTo(Tile tile) {
        // Manhattan distance for edge weights
        return Math.abs(this.x - tile.x) + Math.abs(this.y - tile.y);
    }

    public void show() {
        visible = true;
        seen = true;
        /*if (tile != Tileset.NOTHING && tile != Tileset.FLOOR && tile != Tileset.WALL) {
            Draw.specialSeenTiles.add(this);
        }*/
    }

    public boolean betweenTwoWalls() {
        int walls = 0;

        if (World.tileMap[x - 1][y - 1].tile == Tileset.WALL) {
            walls++;
        }
        if (World.tileMap[x - 1][y].tile == Tileset.WALL) {
            walls++;
        }
        if (World.tileMap[x - 1][y + 1].tile == Tileset.WALL) {
            walls++;
        }
        if (World.tileMap[x][y - 1].tile == Tileset.WALL) {
            walls++;
        }
        if (World.tileMap[x][y + 1].tile == Tileset.WALL) {
            walls++;
        }
        if (World.tileMap[x + 1][y + 1].tile == Tileset.WALL) {
            walls++;
        }
        if (World.tileMap[x + 1][y].tile == Tileset.WALL) {
            walls++;
        }
        if (World.tileMap[x + 1][y - 1].tile == Tileset.WALL) {
            walls++;
        }

        return walls >= 2;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Tile otherTile) {
            return otherTile.x == this.x && otherTile.y == this.y;
        }
        return false;
    }

    @Override
    public int hashCode() {
        int[] coords = {this.x, this.y};
        return Arrays.hashCode(coords);
    }
}
