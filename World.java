package core;
import static core.Input.level;
import static core.Main.*;

import tileengine.TETile;
import tileengine.Tileset;

import java.util.*;

public class World {
    TETile[][] world;
    List<Room> roomList;
    Set<Tile> wallSet;
    Tile[][] tileMap;
    Set<Coin> coinTiles;
    final int numOfRooms;
    TilePathFinder pf;
    List<Goblin> goblinList;


    public World() {
        world = new TETile[WORLD_WIDTH][WORLD_HEIGHT];
        roomList = new ArrayList<>();
        wallSet = new HashSet<>();
        tileMap = new Tile[WORLD_WIDTH][WORLD_HEIGHT];
        coinTiles = new HashSet<>();
        numOfRooms = RANDOM.nextInt(18, 31);
        goblinList = new ArrayList<>();
        pf = new TilePathFinder(tileMap, goblinList);
    }

    public void fillWorld(TETile[][] world, TETile tile) {
        for (int x = 0; x < world.length; x++) {
            for (int y = 0; y < world[0].length; y++) {
                world[x][y] = tile;
                tileMap[x][y] = new Tile(x, y, Tileset.NOTHING);
            }
        }
    }

    public TETile[][] makeWorld() {
        fillWorld(world, Tileset.NOTHING);

        List<Room> roomList = makeRandomRooms();

        Graph graph = new Graph(roomList);
        KruskalMST mst = new KruskalMST(graph);
        for (Edge edge : mst.getMST()) {
            Hallway newHallway = makeHallway(edge.from.center, edge.to.center);
            drawRoom(newHallway);
            drawWalls(newHallway);
        }
        coinTiles = makeRandomCoinTiles();
        drawSpecialTiles(coinTiles);
        makeRandomPortalTile();
        makeRandomMines();
        makeRandomGoblins();
        makeRandomShopTile();

        return world;
    }

    // Makes a hallway composed of FLOOR and WALL tiles
    // Randomized whether it goes along x or y first
    public Hallway makeHallway(Tile from, Tile to) {
        Hallway newHallway = new Hallway(new Tile(from.x, from.y), World);

        switch (RANDOM.nextInt(0, 2)) {
            case 0:
                hallwayHelperX(newHallway, from.x, from.y, to.x);
                hallwayHelperY(newHallway, to.x, from.y, to.y);
                break;
            case 1:
                hallwayHelperY(newHallway, from.x, from.y, to.y);
                hallwayHelperX(newHallway, from.x, to.y, to.x);
                break;
        }

        return newHallway;
    }

    private static void hallwayHelperX(Hallway hallway, int x, int y, int maxX) {
        while (x != maxX) {
            hallway.addFloorTile(x, y);
            if (x < maxX) {
                x += 1;
            } else {
                x -= 1;
            }
        }
    }

    private static void hallwayHelperY(Hallway hallway, int x, int y, int maxY) {
        while (y != maxY) {
            hallway.addFloorTile(x, y);
            if (y < maxY) {
                y += 1;
            } else {
                y -= 1;
            }
        }
    }

    // Makes an xLength * yLength rectangle room where center coords are at (centerX, centerY)
    public Room makeRectangleRoom(int centerX, int centerY, int xLength, int yLength) {
        Room newRoom = new Room(new Tile(centerX, centerY), World);
        int startX = centerX - xLength / 2;
        int startY = centerY - yLength / 2;
        for (int x = startX; x < startX + xLength; x++) {
            for (int y = startY; y < startY + yLength; y++) {
                newRoom.addFloorTile(x, y);
            }
        }

        return newRoom;
    }

    // Draws all the FLOOR tiles of a Room on the world
    public void drawRoom(Room room) {
        for (Tile t : room.floorTiles) {
            //world[t.x][t.y] = Tileset.FLOOR;
            tileMap[t.x][t.y] = t;
        }
        wallSet.removeAll(room.floorTiles);
    }

    // Draws all the WALL tiles of a Room on the world
    // Only draws a WALL tile if the Tile it would be on is NOTHING
    public void drawWalls(Room room) {
        for (Tile t : room.wallTiles) {
            if (tileMap[t.x][t.y].tile == Tileset.NOTHING) {
                //world[t.x][t.y] = Tileset.WALL;
                tileMap[t.x][t.y] = t;
                wallSet.add(t);
            }
        }
    }

    // Draws tiles of special Tiles on the world
    public void drawSpecialTiles(Set<? extends Tile> tiles) {
        for (Tile t : tiles) {
            //world[t.x][t.y] = t.tile;
            tileMap[t.x][t.y] = t;
        }
    }

    public List<Room> makeRandomRooms() {
        // adds points as nodes to RoomList
        // forms rectangle rooms, can change later on
        for (int i = 0; i < numOfRooms; i++) {
            int xLength = RANDOM.nextInt(3, 10);
            int yLength = RANDOM.nextInt(3, 10);
            int x = RANDOM.nextInt(xLength / 2 + 1, WORLD_WIDTH - xLength + 1);
            int y = RANDOM.nextInt(yLength / 2 + 1, WORLD_HEIGHT - yLength + 1);
            Room newRoom = makeRectangleRoom(x, y, xLength, yLength);

            // Ensures no room spawns in when completely enveloped by another
            // A 10% chance for newRoom to be allowed to spawn in overlapping with FLOOR tiles of another Room
            // Also allows for more diverse room types with just rectangles
            if (newRoom.allFloorOverlaps(roomList) || (RANDOM.nextInt(1, 11) <= 9 && newRoom.floorOverlaps(roomList))) {
                i--;
                continue;
            }
            drawRoom(newRoom);
            drawWalls(newRoom);
            newRoom.id = i;
            roomList.add(newRoom);
        }

        return roomList;
    }

    public Set<Coin> makeRandomCoinTiles() {
        Set<Coin> coinTiles = new HashSet<>();

        int numOfCoins = numOfRooms - RANDOM.nextInt(0, 11);
        for (int i = 0; i < numOfCoins; i++) {
            int valueOfCoin = 1;
            Tile randomTile = getAndRemoveRandomFloorTile();
            //randomRoom.floorTiles.remove(randomTile);
            Coin coin = new Coin(randomTile.x, randomTile.y, valueOfCoin);
            coinTiles.add(coin);
            tileMap[coin.x][coin.y] = coin;
        }

        return coinTiles;
    }

    public void makeRandomPortalTile() {
        Tile portalTile = getAndRemoveRandomFloorTile();
        int cost = (int) (coinTiles.size() / RANDOM.nextDouble(1.0, 5.0));
        //randomRoom.floorTiles.remove(doorTile);
        Portal portal = new Portal(portalTile.x, portalTile.y, cost);
        tileMap[portal.x][portal.y] = portal;
    }

    public void makeRandomMines() {
        int maxDamage = RANDOM.nextInt(numOfRooms, numOfRooms*5 + 1);
        while (maxDamage > 0) {
            Tile randomTile = getAndRemoveRandomMineTile();
            //randomRoom.floorTiles.remove(doorTile);
            Mine mine = new Mine(randomTile.x, randomTile.y, RANDOM.nextInt(1, Math.min(4, maxDamage + 1)));
            tileMap[mine.x][mine.y] = mine;
            maxDamage -= mine.damage;
        }
    }

    public Tile getAndRemoveRandomFloorTile() {
        Room randomRoom = roomList.get(RANDOM.nextInt(0, roomList.size()));
        List<Tile> floorTiles = new ArrayList<>(randomRoom.floorTiles);
        Tile randomTile = floorTiles.get(RANDOM.nextInt(0, floorTiles.size()));

        while (randomTile.tile != Tileset.FLOOR) {
            randomRoom = roomList.get(RANDOM.nextInt(0, roomList.size()));
            floorTiles = new ArrayList<>(randomRoom.floorTiles);
            randomTile = floorTiles.get(RANDOM.nextInt(0, floorTiles.size()));
        }
        randomRoom.floorTiles.remove(randomTile);
        return randomTile;
    }

    public void makeRandomGoblins() {
        int numOfGoblins = level;
        for (int i = 0; i < numOfGoblins; i++) {
            Tile randomTile = getAndRemoveRandomFloorTile();
            Goblin goblin = new Goblin(randomTile);
            goblinList.add(goblin);
        }
    }

    public Tile getAndRemoveRandomMineTile() {
        Room randomRoom = roomList.get(RANDOM.nextInt(0, roomList.size()));
        List<Tile> floorTiles = new ArrayList<>(randomRoom.floorTiles);
        Tile randomTile = floorTiles.get(RANDOM.nextInt(0, floorTiles.size()));

        while (randomTile.tile != Tileset.FLOOR || randomTile.betweenTwoWalls()) {
            randomRoom = roomList.get(RANDOM.nextInt(0, roomList.size()));
            floorTiles = new ArrayList<>(randomRoom.floorTiles);
            randomTile = floorTiles.get(RANDOM.nextInt(0, floorTiles.size()));
        }
        randomRoom.floorTiles.remove(randomTile);
        return randomTile;
    }

    public void makeRandomShopTile() {
        Tile randomTile = getAndRemoveRandomFloorTile();
        ShopTile shopTile = new ShopTile(randomTile.x, randomTile.y);
        tileMap[shopTile.x][shopTile.y] = shopTile;
    }
}
