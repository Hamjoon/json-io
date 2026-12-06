package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link WriteOptionsBuilder#prettyPrint(boolean)} method.
 */
public class WriteOptionsBuilder_prettyPrint_21_SBDUTest {

    @Test
    public void testPrettyPrint() {
        // Build options with prettyPrint = true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();

        // Build options with prettyPrint = false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();

        // Verify the values via the public accessor
        assertTrue("prettyPrint should be true when set to true", optionsTrue.isPrettyPrint());
        assertFalse("prettyPrint should be false when set to false", optionsFalse.isPrettyPrint());
    }
}
