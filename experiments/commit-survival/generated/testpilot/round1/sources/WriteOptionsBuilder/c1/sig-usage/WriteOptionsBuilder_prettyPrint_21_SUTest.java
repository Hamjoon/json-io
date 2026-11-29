package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_SUTest {

    @Test
    public void testPrettyPrint() {
        // Verify that prettyPrint(true) results in a WriteOptions with prettyPrint enabled
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        assertTrue("prettyPrint should be true when set via builder", optionsTrue.isPrettyPrint());

        // Verify that prettyPrint(false) results in a WriteOptions with prettyPrint disabled
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();
        assertFalse("prettyPrint should be false when set via builder", optionsFalse.isPrettyPrint());
    }
}
