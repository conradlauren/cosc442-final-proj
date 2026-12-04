package edu.towson.cosc442.halls7800.world;

import java.util.ArrayList;
import java.util.List;

//Lauren
//Captures floor data so GameSession consumers cannot mutate the live map through a view.
public final class FloorSnapshot implements FloorView {

    private final int width;
    private final int height;
    private final int depth;
    private final String name;
    private final Terrain[][] terrain;
    private final boolean[][] visible;
    private final boolean[][] explored;
    private final Position entrance;
    private final Position exit;
    private final List<Room> rooms;

    public FloorSnapshot(Floor floor) {
        width = floor.width();
        height = floor.height();
        depth = floor.depth();
        name = floor.name();
        terrain = new Terrain[height][width];
        visible = new boolean[height][width];
        explored = new boolean[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position position = new Position(x, y);
                terrain[y][x] = floor.terrainAt(position);
                visible[y][x] = floor.isVisible(position);
                explored[y][x] = floor.isExplored(position);
            }
        }
        entrance = floor.entrance();
        exit = floor.exit();
        rooms = floor.rooms().stream().map(Room::copy).toList();
    }

    @Override public int width() { return width; }
    @Override public int height() { return height; }
    @Override public int depth() { return depth; }
    @Override public String name() { return name; }

    @Override
    public boolean isInBounds(Position p) {
        return p.x() >= 0 && p.y() >= 0 && p.x() < width && p.y() < height;
    }

    @Override
    public Terrain terrainAt(Position p) {
        return isInBounds(p) ? terrain[p.y()][p.x()] : Terrain.WALL;
    }

    @Override
    public boolean isVisible(Position p) {
        return isInBounds(p) && visible[p.y()][p.x()];
    }

    @Override
    public boolean isExplored(Position p) {
        return isInBounds(p) && explored[p.y()][p.x()];
    }

    @Override public Position entrance() { return entrance; }
    @Override public Position exit() { return exit; }

    @Override
    public boolean canStep(Position from, Direction direction, boolean allowClosedDoors) {
        Position to = from.step(direction);
        if (!isInBounds(to) || !terrainAt(to).isTraversable(allowClosedDoors)) {
            return false;
        }
        if (!direction.isDiagonal()) {
            return true;
        }
        if (terrainAt(from).isDoor() || terrainAt(to).isDoor()) {
            return false;
        }
        Position sideA = from.offset(direction.dx(), 0);
        Position sideB = from.offset(0, direction.dy());
        return !terrainAt(sideA).isSolid() && !terrainAt(sideB).isSolid();
    }

    @Override
    public boolean isPassable(Position p) {
        return isInBounds(p) && terrainAt(p).isPassable();
    }

    @Override
    public boolean blocksSight(Position p) {
        return !isInBounds(p) || terrainAt(p).blocksSight();
    }

    @Override
    public List<Room> rooms() {
        return rooms.stream().map(Room::copy).toList();
    }

    @Override
    public Room roomWithRole(Room.Role role) {
        return rooms.stream().filter(room -> room.role() == role).findFirst().map(Room::copy).orElse(null);
    }

    @Override
    public List<Position> passablePositions() {
        List<Position> result = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position position = new Position(x, y);
                if (isPassable(position)) {
                    result.add(position);
                }
            }
        }
        return List.copyOf(result);
    }
}
