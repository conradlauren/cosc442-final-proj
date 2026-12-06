package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

//Zaynab
//Task 5: Conversations only had 10 of 138 lines covered. These walk each quest giver through start, progress, turn in, and done.
public class ConversationsFlowTest {

    private GameSession game;

    @BeforeEach
    public void setUp() {

        game = new GameSession(1L, new FixedFloorSource().add("Hub", "#######", "#@....#", "#######"), "Tester");
    }

    private String talk(Npc.Role role) {
        return Conversations.talk(game, new Npc(role, new Position(2, 1)));
    }

    private Quest quest(Quest.Id id) {
        return game.quests().get(id);
    }

    private int gold() {
        return game.playerView().gold();
    }

    private boolean hasItem(Class<? extends Item> type) {

        for (Item item : game.playerView().inventory().items()) {
            if (type.isInstance(item)) {
                return true;
            }
        }
        return false;
    }

    //Zaynab
    //Archivist: first talk starts the pages quest, then reports how many pages you have
    @Test
    void archivist_StartsQuestThenShowsProgress() {

        talk(Npc.Role.ARCHIVIST);
        game.addPlayerItem(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 2));
        game.quests().update(game);

        String reply = talk(Npc.Role.ARCHIVIST);

        assertEquals(Quest.State.ACTIVE, quest(Quest.Id.LOST_REQUIREMENTS).state());
        assertTrue(reply.contains("2 of 3 pages"));
    }

    //Zaynab
    //Archivist: turning in 3 pages takes the pages, pays 100 gold, and gives a refactoring scroll
    @Test
    void archivist_TurnInThreePages() {

        talk(Npc.Role.ARCHIVIST);
        game.addPlayerItem(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3));
        game.quests().update(game);
        int before = gold();

        talk(Npc.Role.ARCHIVIST);

        assertEquals(Quest.State.COMPLETED, quest(Quest.Id.LOST_REQUIREMENTS).state());
        assertEquals(before + Conversations.REQUIREMENTS_GOLD, gold());
        assertEquals(0, QuestLog.countQuestItems(game.playerView().inventory(), QuestItem.Kind.REQUIREMENTS_PAGE));
        assertTrue(game.identification().isKnown(Scroll.Kind.REFACTORING));
        assertTrue(talk(Npc.Role.ARCHIVIST).contains("safe in the archive"));
    }

    //Zaynab
    //Loremaster: start, then the reward is 60 gold and a vitality potion once 3 floors are explored
    @Test
    void loremaster_FullQuest() {

        assertTrue(talk(Npc.Role.LOREMASTER).contains("three floors"));
        quest(Quest.Id.CARTOGRAPHY).setProgress(1);
        assertTrue(talk(Npc.Role.LOREMASTER).contains("1 of 3 floors"));
        quest(Quest.Id.CARTOGRAPHY).setProgress(3);
        int before = gold();

        talk(Npc.Role.LOREMASTER);

        assertEquals(Quest.State.COMPLETED, quest(Quest.Id.CARTOGRAPHY).state());
        assertEquals(before + Conversations.SURVEY_GOLD, gold());
        assertTrue(game.identification().isKnown(Potion.Kind.VITALITY));
        assertTrue(talk(Npc.Role.LOREMASTER).contains("already on my desk"));
    }

    //Zaynab
    //Locksmith: start, progress, then 80 gold and a master key for 3 vaults
    @Test
    void locksmith_FullQuest() {

        talk(Npc.Role.LOCKSMITH);
        quest(Quest.Id.SECURE_VAULTS).setProgress(2);
        assertTrue(talk(Npc.Role.LOCKSMITH).contains("2 of 3 vaults"));
        quest(Quest.Id.SECURE_VAULTS).setProgress(3);
        int before = gold();

        talk(Npc.Role.LOCKSMITH);

        assertEquals(Quest.State.COMPLETED, quest(Quest.Id.SECURE_VAULTS).state());
        assertEquals(before + Conversations.VAULT_GOLD, gold());
        assertTrue(hasItem(KeyItem.class));
    }

    //Zaynab
    //Scribe: deciphering costs 30 gold, and is refused if you cant pay
    @Test
    void scribe_DecipherCostsGold() {

        talk(Npc.Role.SCRIBE);
        game.addPlayerItem(new Scroll(Scroll.Kind.REFACTORING, 1));
        game.spendPlayerGold(gold());

        String broke = talk(Npc.Role.SCRIBE);
        game.addPlayerGold(Conversations.DECIPHER_PRICE);
        talk(Npc.Role.SCRIBE);

        assertTrue(broke.contains("You have 0"));
        assertEquals(0, gold());
        assertTrue(game.identification().isKnown(Scroll.Kind.REFACTORING));
    }

    //Zaynab
    //Scribe: once the translation quest is done, deciphering is free
    @Test
    void scribe_FreeAfterQuest() {

        talk(Npc.Role.SCRIBE);
        quest(Quest.Id.TRANSLATION).setProgress(5);
        talk(Npc.Role.SCRIBE);
        game.addPlayerItem(new Scroll(Scroll.Kind.REFACTORING, 1));
        int before = gold();

        talk(Npc.Role.SCRIBE);

        assertEquals(Quest.State.COMPLETED, quest(Quest.Id.TRANSLATION).state());
        assertEquals(before, gold());
        assertTrue(game.identification().isKnown(Scroll.Kind.REFACTORING));
    }

    //Zaynab
    //Talking to the Tinkerer opens the shop, and the simple NPCs just talk
    @Test
    void otherNpcs_ShopAndSmallTalk() {

        talk(Npc.Role.TINKERER);

        assertTrue(game.isShopOpen());
        assertTrue(talk(Npc.Role.ZOMBIE_KID).contains("turtles"));
        assertFalse(talk(Npc.Role.NOTICE_BOARD).isEmpty());
    }
}
