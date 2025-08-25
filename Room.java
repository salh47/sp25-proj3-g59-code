package core;

import tileengine.Tileset;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Room {
    int id;
    Tile center;
    public Set<Tile> floorTiles = new HashSet<>();
    public Set<Tile> wallTiles = new HashSet<>();
    Tile[][] tileMap;

    public Room(Tile center, World World) {
        this.center = center;
        this.tileMap = World.tileMap;
    }

    public Room(int id, Tile center, World World) {
        this.id = id;
        this.center = center;
        this.tileMap = World.tileMap;
    }

    public void addWallTile(int x, int y) {
        Tile wallTile = new Tile(x, y, Tileset.WALL);
        wallTiles.add(wallTile);
        if (tileMap[x][y].tile != Tileset.FLOOR) {
            //tileMap[x][y] = wallTile;
        }
    }

    public Tile getFloorTile(Tile tile) {
        for (Tile t : floorTiles) {
            if (t.equals(tile)) {
                return t;
            }
        }
        return tile;
    }

    // When adding a floor tile, automatically make adjacent walls around it (no corners)
    public void addFloorTile(int x, int y) {
        Tile floorTile = new Tile(x, y, Tileset.FLOOR);
        floorTiles.add(floorTile);
        //tileMap[x][y] = floorTile;
        addWallTile(x - 1, y);
        addWallTile(x + 1, y);
        addWallTile(x, y - 1);
        addWallTile(x, y + 1);
        wallTiles.removeAll(floorTiles);
    }

    // checks if any FLOOR tiles overlap between this and otherRoom
    public boolean floorOverlaps(Room otherRoom) {
        for (Tile t: floorTiles) {
            if (otherRoom.floorTiles.contains(t)) {
                return true;
            }
        }
        return false;
    }

    // check floorOverlaps with all Rooms in rooms
    public boolean floorOverlaps(List<Room> rooms) {
        for (Room r : rooms) {
            if (floorOverlaps(r)) {
                return true;
            }
        }
        return false;
    }

    // Returns true if either this Room or otherRoom is fully enveloped by the other
    public boolean allFloorOverlaps(Room otherRoom) {
        return floorTiles.containsAll(otherRoom.floorTiles) || otherRoom.floorTiles.containsAll(floorTiles);
    }

    // check allFloorOverlaps with all Rooms in rooms
    public boolean allFloorOverlaps(List<Room> rooms) {
        for (Room r : rooms) {
            if (allFloorOverlaps(r)) {
                return true;
            }
        }
        return false;
    }
}
