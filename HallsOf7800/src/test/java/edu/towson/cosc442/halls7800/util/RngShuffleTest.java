package edu.towson.cosc442.halls7800.util;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

public class RngShuffleTest {

    //Zaynab
    //A real shuffle of 3 items should be able to give all 6 orders (the old one only gave 2)
    @Test
    void shuffle_AllSixOrders() {

        SplitMixRng rng = new SplitMixRng(42L);
        Set<List<Integer>> seen = new HashSet<>();

        for (int i = 0; i < 600; i++) {
            List<Integer> list = new ArrayList<>(List.of(0, 1, 2));
            rng.shuffle(list);
            seen.add(list);
        }

        assertEquals(6, seen.size());
    }
}
