package jp.co.jri.internship.fintech_sample1;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CharacterProgressionTest {
    @Test
    public void changesAtEveryFiveDaysAndStopsAtThirty() {
        for (int stage = 0; stage <= 6; stage++) {
            int firstDay = stage * 5;
            assertEquals(stage, CharacterProgression.stageFor(firstDay));
            if (stage < 6) {
                assertEquals(stage, CharacterProgression.stageFor(firstDay + 4));
            }
        }
        assertEquals(6, CharacterProgression.stageFor(31));
        assertEquals(30, CharacterProgression.displayedDays(31));
        assertEquals(0, CharacterProgression.stageFor(-1));
    }
}
