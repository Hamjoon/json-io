package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_SBUTest {

    @Test
    public void testPrettyPrint() {
        // Test with prettyPrint = true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.prettyPrint(true);
        WriteOptions optionsTrue = builderTrue.build();

        assertTrue("prettyPrint should be true when set to true", optionsTrue.isPrettyPrint());

        // Test with prettyPrint = false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.prettyPrint(false);
        WriteOptions optionsFalse = builderFalse.build();

        assertFalse("prettyPrint should be false when set to false", optionsFalse.isPrettyPrint());
    }
}
