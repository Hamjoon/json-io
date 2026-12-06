package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_SBDUTest {

    @Test
    public void testPrettyPrint() {
        // Verify that prettyPrint(true) sets the flag to true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        assertTrue("prettyPrint should be true when set to true", optionsTrue.isPrettyPrint());

        // Verify that prettyPrint(false) sets the flag to false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();
        assertFalse("prettyPrint should be false when set to false", optionsFalse.isPrettyPrint());

        // Verify that a later call overrides an earlier one
        WriteOptions optionsOverride = new WriteOptionsBuilder()
                .prettyPrint(true)   // first set to true
                .prettyPrint(false)  // then override to false
                .build();
        assertFalse("prettyPrint should reflect the last call (false)", optionsOverride.isPrettyPrint());
    }
}
