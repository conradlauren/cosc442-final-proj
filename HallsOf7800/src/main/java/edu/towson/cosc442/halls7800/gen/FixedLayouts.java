package edu.towson.cosc442.halls7800.gen;

import java.util.List;

/**
 * Hand-drawn floor layouts. Symbols are those of
 * {@link edu.towson.cosc442.halls7800.world.Terrain}; {@code @} marks the arrival point.
 */
public final class FixedLayouts {

    /**
     * The Atrium of 7800: the hub at depth 0. The adventurer starts here, the up staircase at the
     * bottom leads back to the surface, and the down staircase in the east alcove leads into the
     * Halls. The side rooms are reserved for the hub's residents.
     */
    //Lauren
    //Keeps the shared Atrium template immutable so one floor cannot alter later runs.
    private static final List<String> ATRIUM = List.of(
        "#########################################",
        "#.......#...........................#...#",
        "#.......#..O.....O.....O.....O......#...#",
        "#.......+...........................+...#",
        "#.......#...........................#...#",
        "#########..O.....O.....O.....O......#####",
        "#.......#...........................#...#",
        "#.......#...........____............+.>.#",
        "#.......+...........____............#...#",
        "#.......#...........................#####",
        "#########..O.....O.....O.....O......#...#",
        "#.......#...........................#...#",
        "#.......+...........................+...#",
        "#.......#..O.....O.....O.....O......#...#",
        "#.......#.................@.........#...#",
        "######################<##################"
    );

    /**
     * The Sanctum at the bottom of the Halls: a pillared hall edged by chasms, with the Diploma's
     * altar in the north alcove. There is no down staircase.
     */
    //Lauren
    //Keeps the shared Sanctum template immutable so one floor cannot alter later runs.
    private static final List<String> SANCTUM = List.of(
        "#######################################",
        "################..._...################",
        "################.......################",
        "################.......################",
        "#::.................................::#",
        "#::...O.......O.......O.......O.....::#",
        "#::.................................::#",
        "#::.................................::#",
        "#::.................................::#",
        "#::...O.......O.......O.......O.....::#",
        "#::.................................::#",
        "#::.................................::#",
        "#::.................................::#",
        "#::...O.......O.......O.......O.....::#",
        "#::.................................::#",
        "################.......################",
        "################...<...################",
        "#######################################"
    );

    /**
     * Orientation: the tutorial floor. Five rooms in a row teach movement, doors, items, combat,
     * traps and searching (the last room is behind a secret door), ending at a down staircase.
     */
    //Lauren
    //Keeps the shared tutorial template immutable so one floor cannot alter later runs.
    private static final List<String> ORIENTATION = List.of(
        "####################################################",
        "#.........#..........#..........#...........#......#",
        "#.........#..........#..........#...........#......#",
        "#.........#..........#..........#...........#......#",
        "#..@......+..........+..........+.........>.S......#",
        "#.........#..........#..........#...........#......#",
        "#.........#..........#..........#...........#......#",
        "#.........#..........#..........#...........#......#",
        "####################################################"
    );

    private FixedLayouts() {
    }

    //Lauren
    //Returns a separate Atrium layout so floor changes cannot alter the shared template.
    public static String[] atrium() {
        return ATRIUM.toArray(String[]::new);
    }

    //Lauren
    //Returns a separate Sanctum layout so floor changes cannot alter the shared template.
    public static String[] sanctum() {
        return SANCTUM.toArray(String[]::new);
    }

    //Lauren
    //Returns a separate tutorial layout so floor changes cannot alter the shared template.
    public static String[] orientation() {
        return ORIENTATION.toArray(String[]::new);
    }
}
