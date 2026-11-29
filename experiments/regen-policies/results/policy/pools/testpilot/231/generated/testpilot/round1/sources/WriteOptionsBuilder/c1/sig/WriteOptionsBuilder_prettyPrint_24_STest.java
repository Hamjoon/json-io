package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_STest {

    @Test
    public void testPrettyPrint() {
        // Build with default settings (prettyPrint should be false by default)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        boolean defaultPretty = defaultOptions.isPrettyPrint();

        // Explicitly enable pretty‑print
        WriteOptions prettyEnabled = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        assertTrue("prettyPrint(true) should enable pretty printing", prettyEnabled.isPrettyPrint());

        // Explicitly disable pretty‑print
        WriteOptions prettyDisabled = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();
        assertFalse("prettyPrint(false) should disable pretty printing", prettyDisabled.isPrettyPrint());

        // Verify that the explicit true value actually changes the default (if the default was false)
        if (!defaultPretty) {
            assertNotEquals("Enabling prettyPrint should differ from the default", defaultPretty, prettyEnabled.isPrettyPrint());
        } else {
            // If the library defaults to true, disabling should differ
            assertNotEquals("Disabling prettyPrint should differ from the default", defaultPretty, prettyDisabled.isPrettyPrint());
        }
    }
}
