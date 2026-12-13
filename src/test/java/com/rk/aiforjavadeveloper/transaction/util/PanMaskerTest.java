package com.rk.aiforjavadeveloper.transaction.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class PanMaskerTest {

    @Test
    void keepsFirstSixAndLastFour() {
        assertEquals("411111******1111", PanMasker.mask("4111111111111111"));
    }

    @Test
    void nullAndBlankGiveNull() {
        assertNull(PanMasker.mask(null));
        assertNull(PanMasker.mask("  "));
    }

    @Test
    void shortNumbersAreFullyMasked() {
        assertEquals("****", PanMasker.mask("1234"));
    }
}
