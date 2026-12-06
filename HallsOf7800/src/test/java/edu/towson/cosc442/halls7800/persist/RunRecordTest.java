package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

//Zaynab
//Task 5: RunRecord is what gets written for Continue, so if this breaks the player loses their run
public class RunRecordTest {

    private RunRecord sample() {
        return new RunRecord(42L, Difficulty.GRADUATE, "Zaynab", List.of("M:EAST", "W", "T:2"));
    }

    //Zaynab
    //Writing a record out and reading it back should give the exact same record
    @Test
    void toTextThenParse_SameRecord() {

        RunRecord record = sample();

        RunRecord loaded = RunRecord.parse(record.toText());

        assertEquals(record, loaded);
    }

    //Zaynab
    //Windows line endings and blank lines shouldnt break loading
    @Test
    void parse_WindowsLineEndingsAndBlankLines() {

        String text = sample().toText().replace("\n", "\r\n") + "\r\n\r\n";

        RunRecord loaded = RunRecord.parse(text);

        assertEquals(sample(), loaded);
    }

    //Zaynab
    //A newline in the name gets turned into a space so it cant break the file format
    @Test
    void toText_NameWithNewline() {

        RunRecord record = new RunRecord(1L, Difficulty.FRESHMAN, "Za\nynab", List.of());

        RunRecord loaded = RunRecord.parse(record.toText());

        assertEquals("Za ynab", loaded.playerName());
    }

    //Zaynab
    //Files that arent run records get rejected instead of loading garbage
    @Test
    void parse_RejectsBadFiles() {

        assertThrows(IllegalArgumentException.class, () -> RunRecord.parse("hello"));
        assertThrows(IllegalArgumentException.class, () -> RunRecord.parse("NOT-A-RUN 1\nseed=1\ndifficulty=FRESHMAN\nname=a\n"));
        assertThrows(IllegalArgumentException.class, () -> RunRecord.parse("HALLS7800-RUN 99\nseed=1\ndifficulty=FRESHMAN\nname=a\n"));
        assertThrows(IllegalArgumentException.class, () -> RunRecord.parse("HALLS7800-RUN 1\nname=a\ndifficulty=FRESHMAN\nseed=1\n"));
    }

    //Zaynab
    //The record copies the action list so changing the original list later doesnt change the save
    @Test
    void constructor_CopiesActions() {

        List<String> actions = new ArrayList<>(List.of("W"));
        RunRecord record = new RunRecord(1L, Difficulty.FRESHMAN, "a", actions);

        actions.add("W");

        assertEquals(1, record.actions().size());
    }
}
