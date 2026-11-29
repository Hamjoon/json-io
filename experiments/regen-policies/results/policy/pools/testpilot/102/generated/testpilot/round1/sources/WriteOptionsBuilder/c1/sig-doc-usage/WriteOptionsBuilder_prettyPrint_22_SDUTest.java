package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_22_SDUTest {

    @Test
    public void testPrettyPrint() {
        // Test that enabling pretty‑print results in a WriteOptions with the flag set to true
        WriteOptions optionsEnabled = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        assertTrue("prettyPrint should be true when enabled", optionsEnabled.isPrettyPrint());

        // Test that disabling pretty‑print results in a WriteOptions with the flag set to false
        WriteOptions optionsDisabled = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();
        assertFalse("prettyPrint should be false when disabled", optionsDisabled.isPrettyPrint());
    }
}
