package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#prettyPrint(boolean)}.
 */
public class WriteOptionsBuilder_prettyPrint_24_SDTest {

    @Test
    public void testPrettyPrint() {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Turn pretty‑print on and verify the built options reflect the change
        builder.prettyPrint(true);
        WriteOptions optsOn = builder.build();
        assertTrue("prettyPrint should be true after calling prettyPrint(true)", optsOn.isPrettyPrint());

        // Turn pretty‑print off and verify the built options reflect the change again
        builder.prettyPrint(false);
        WriteOptions optsOff = builder.build();
        assertFalse("prettyPrint should be false after calling prettyPrint(false)", optsOff.isPrettyPrint());
    }
}
