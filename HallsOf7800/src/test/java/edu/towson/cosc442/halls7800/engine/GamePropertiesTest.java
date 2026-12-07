package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.entity.Companion;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.persist.HighScoreTable;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Pathfinder;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;

//Zaynab
//Property-based tests (jqwik). Instead of one example, jqwik makes lots of random games and checks rules that should always be true.
public class GamePropertiesTest {

    //Zaynab
    //Random list of numbers that get turned into moves, item use, stairs, etc.
    @Provide
    Arbitrary<List<Integer>> actions() {
        return Arbitraries.integers().between(0, 99).list().ofMinSize(20).ofMaxSize(300);
    }

    //Zaynab
    //Plays a random game with Doc and checks the game rules after every single action
    @Property(tries = 60)
    void randomPlay_RulesAlwaysHold(@ForAll @LongRange(min = 1, max = 1_000_000) long seed,
            @ForAll("actions") List<Integer> actions) {

        GameSession game = GameFactory.newGame(seed, "Prop");
        game.recruitCompanion();

        for (int roll : actions) {
            if (game.phase() != GamePhase.PLAYING) {
                break;
            }
            takeAction(game, roll);
            checkRules(game);
        }
    }

    //Zaynab
    //Replaying the saved recording should rebuild the exact same game (this is what Continue does)
    @Property(tries = 40)
    void replay_RebuildsSameGame(@ForAll @LongRange(min = 1, max = 1_000_000) long seed,
            @ForAll("actions") List<Integer> actions) {

        GameSession game = GameFactory.newGame(seed, "Prop");
        for (int roll : actions) {
            if (game.phase() != GamePhase.PLAYING) {
                break;
            }
            takeAction(game, roll);
        }

        GameSession replay = GameFactory.newGame(seed, "Prop");
        for (String token : new ArrayList<>(game.recording())) {
            CommandCodec.apply(replay, token);
        }

        assertEquals(snapshot(game), snapshot(replay));
    }

    //Zaynab
    //Shuffling should only reorder a list, never add, lose or duplicate anything
    @Property
    void shuffle_KeepsSameItems(@ForAll List<@IntRange(min = 0, max = 20) Integer> list, @ForAll long seed) {

        List<Integer> shuffled = new ArrayList<>(list);
        new SplitMixRng(seed).shuffle(shuffled);

        List<Integer> a = new ArrayList<>(list);
        List<Integer> b = new ArrayList<>(shuffled);
        a.sort(null);
        b.sort(null);
        assertEquals(a, b);
    }

    //Zaynab
    //qualifies() has to give the same answer as add() for any table and any new run
    @Property
    void qualifies_AgreesWithAdd(@ForAll List<@IntRange(min = 0, max = 50) Integer> scores,
            @ForAll @IntRange(min = 0, max = 50) int score, @ForAll @IntRange(min = 1, max = 5) int depth) {

        HighScoreTable table = new HighScoreTable();
        for (int s : scores) {
            table.add(run(s, 1 + s % 5));
        }
        HighScoreTable.Entry candidate = run(score, depth);

        boolean qualifies = table.qualifies(candidate);
        int rank = table.add(candidate);

        assertEquals(qualifies, rank > 0);
    }

    private static HighScoreTable.Entry run(int score, int depth) {
        return new HighScoreTable.Entry(score, "Run", depth, GamePhase.DEAD, Difficulty.UNDERGRADUATE, 500, 1L, "2026-12-06");
    }

    //Zaynab
    //Turns a number from 0-99 into an action, mostly walking toward the stairs so the game actually goes deeper
    private static void takeAction(GameSession game, int roll) {

        Player p = game.player();
        if (!p.perkChoices().isEmpty()) {
            game.choosePerk(p.perkChoices().get(0));
            return;
        }
        if (game.isShopOpen()) {
            game.closeShop();
            return;
        }

        Floor floor = game.floor();
        Position here = p.position();
        int packSlot = roll % Math.max(1, p.inventory().size());
        Command command;

        if (floor.terrainAt(here) == Terrain.STAIRS_DOWN && roll < 70) {
            command = StairsCommand.descend();
        } else if (roll < 50) {
            command = new MoveCommand(towardStairs(floor, here, roll));
        } else if (roll < 75) {
            command = new MoveCommand(Direction.values()[roll % 8]);
        } else if (roll < 84) {
            command = new UseItemCommand(packSlot);
        } else if (roll < 88) {
            command = new ThrowCommand(packSlot);
        } else if (roll < 90) {
            command = new DropCommand(packSlot);
        } else if (roll < 93) {
            command = new PickUpCommand();
        } else if (roll < 95) {
            command = new SearchCommand();
        } else if (roll < 97) {
            command = CloseDoorCommand.nearest();
        } else {
            command = new WaitCommand();
        }
        game.submit(command);
    }

    private static Direction towardStairs(Floor floor, Position here, int roll) {

        List<Position> stairs = floor.positionsOf(Terrain.STAIRS_DOWN);
        if (!stairs.isEmpty()) {
            List<Position> path = Pathfinder.findPath(floor, here, stairs.get(0), true, pos -> false);
            if (!path.isEmpty()) {
                return Direction.toward(here, path.get(0)).orElse(Direction.values()[roll % 8]);
            }
        }
        return Direction.values()[roll % 8];
    }

    //Zaynab
    //The rules that should never break no matter what the player does
    private static void checkRules(GameSession game) {

        Player p = game.player();
        Floor floor = game.floor();

        assertTrue(p.hp() <= p.maxHp());
        assertTrue(game.playerView().gold() >= 0);
        assertTrue(p.inventory().size() <= p.inventory().capacity());
        for (Item item : p.inventory().items()) {
            assertTrue(item.quantity() >= 1);
        }

        Set<Position> taken = new HashSet<>();
        taken.add(p.position());
        if (game.phase() == GamePhase.PLAYING) {
            assertTrue(floor.terrainAt(p.position()).isPassable());
        }
        for (Monster m : game.monsters()) {
            assertTrue(m.isAlive());
            assertTrue(taken.add(m.position()), "two creatures on one tile");
        }
        Companion doc = game.companion();
        if (doc != null) {
            assertTrue(taken.add(doc.position()), "Doc is sharing a tile");
            assertTrue(floor.terrainAt(doc.position()).isPassable());
        }
    }

    private static String snapshot(GameSession game) {

        Player p = game.player();
        List<String> monsters = new ArrayList<>();
        for (Monster m : game.monsters()) {
            monsters.add(m.subject() + m.position() + m.hp());
        }
        monsters.sort(null);
        List<String> pack = new ArrayList<>();
        for (Item item : p.inventory().items()) {
            pack.add(game.describe(item));
        }
        Companion doc = game.companion();
        return "depth " + game.depth() + " turn " + game.turn() + " at " + p.position() + " hp " + p.hp()
                + " gold " + game.playerView().gold() + " doc " + (doc == null ? "none" : doc.position() + " " + doc.hp())
                + " monsters " + monsters + " pack " + pack;
    }
}
