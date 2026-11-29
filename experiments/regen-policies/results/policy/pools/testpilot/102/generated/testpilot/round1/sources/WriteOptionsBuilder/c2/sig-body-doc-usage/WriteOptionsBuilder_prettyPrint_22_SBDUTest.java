package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_22_SBDUTest {

    @Test
    public void testPrettyPrint() {
        // Verify that enabling pretty‑print results in a WriteOptions with prettyPrint == true
        WriteOptions optionsEnabled = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        assertTrue("prettyPrint should be true when enabled", optionsEnabled.isPrettyPrint());

        // Verify that disabling pretty‑print results in a WriteOptions with prettyPrint == false
        WriteOptions optionsDisabled = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();
        assertFalse("prettyPrint should be false when disabled", optionsDisabled.isPrettyPrint());
    }
}
