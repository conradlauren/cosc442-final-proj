package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.quest.Quest;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

public class MutationTrialTest {

    //Zaynab
    //Theres only 3 mutants so one that burns to death still has to count or the quest cant be finished
    @Test
    void mutantBurnsToDeath_CountsForQuest() {

        GameSession game = new GameSession(1L, new FixedFloorSource().add("Hub", "#########", "#@......#", "#########"), "Tester");
        game.quests().get(Quest.Id.MUTATION_TRIAL).start();
        Monster mutant = new Monster(MonsterType.MUTANT, new Position(6, 1), false);
        mutant.takeDamage(mutant.hp() - 1);
        mutant.applyEffect(EffectType.BURNING, 3, 2);
        game.addMonster(mutant);

        game.submit(new WaitCommand());
        game.submit(new WaitCommand());

        assertTrue(game.monsters().isEmpty());
        assertEquals(1, game.quests().mutantsKilled());
    }
}
