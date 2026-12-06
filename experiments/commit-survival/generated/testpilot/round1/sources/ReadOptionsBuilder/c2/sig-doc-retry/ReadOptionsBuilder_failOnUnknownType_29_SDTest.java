package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_29_SDTest {

    @Test
    public void testFailOnUnknownType() {
        // ----- true case ----------------------------------------------------
        ReadOptions optionsTrue = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();

        assertTrue("failOnUnknownType should be true when set to true",
                optionsTrue.isFailOnUnknownType());

        // ----- false case ---------------------------------------------------
        ReadOptions optionsFalse = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();

        assertFalse("failOnUnknownType should be false when set to false",
                optionsFalse.isFailOnUnknownType());
    }
}
