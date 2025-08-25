package core;

public class Hallway extends Room {

    public Hallway(int id, Tile center, World World) {
        super(id, center, World);
    }

    public Hallway(Tile center, World World) {
        super(center, World);
    }


}
