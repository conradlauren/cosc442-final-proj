package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.entity.PlayerView;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ConversationsTest {

    //Lauren
    //Archivist dialogue must not request an unused player snapshot.
    @Test
    void archivistDoesNotRequestPlayerSnapshot() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Hub",
                        "#######",
                        "#@.+.>#",
                        "#######");
        int[] playerViewRequests = {0};
        GameSession game = new GameSession(1L, source, "Tester") {
            @Override
            public PlayerView playerView() {
                playerViewRequests[0]++;
                return super.playerView();
            }
        };

        String dialogue = Conversations.talk(game,
                new Npc(Npc.Role.ARCHIVIST, new Position(1, 1)));

        assertTrue(dialogue.contains("Welcome to the Halls"));
        assertEquals(1, playerViewRequests[0]);
    }
}
