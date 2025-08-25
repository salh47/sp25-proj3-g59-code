package core;

import java.util.List;

// Interface so we can utilize Agents; anything that moves will be an Agent
public interface Agent {

    void setPathFindPath(List<Tile> path);

    List<Tile> getPathFindPath();

    int getStepCost(Tile t);
}
