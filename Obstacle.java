package core;

import tileengine.Tileset;

import static core.Main.World;

public class Obstacle extends Tile {
    int damage = 1;

    public Obstacle(int x, int y) {
        super(x, y);
    }

    private boolean checkCloseness() {
        int obstcs = 0;

        if (World.tileMap[x - 1][y - 1].tile == Tileset.WALL) {
            obstcs++;
        }
        if (World.tileMap[x - 1][y].tile == Tileset.WALL) {
            obstcs++;
        }
        if (World.tileMap[x - 1][y + 1].tile == Tileset.WALL) {
            obstcs++;
        }
        if (World.tileMap[x][y - 1].tile == Tileset.WALL) {
            obstcs++;
        }
        if (World.tileMap[x][y + 1].tile == Tileset.WALL) {
            obstcs++;
        }
        if (World.tileMap[x + 1][y + 1].tile == Tileset.WALL) {
            obstcs++;
        }
        if (World.tileMap[x + 1][y].tile == Tileset.WALL) {
            obstcs++;
        }
        if (World.tileMap[x + 1][y - 1].tile == Tileset.WALL) {
            obstcs++;
        }

        return obstcs >= 2;
    }

    @Override
    public void show() {
        visible = true;
        seen = true;
    }
}
