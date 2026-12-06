package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_SBUTest {

    @Test
    public void testPrettyPrint() {
        // Verify that enabling pretty‑print results in the option being true
        WriteOptions prettyEnabled = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        assertTrue("prettyPrint should be true when set to true", prettyEnabled.isPrettyPrint());

        // Verify that disabling pretty‑print results in the option being false
        WriteOptions prettyDisabled = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();
        assertFalse("prettyPrint should be false when set to false", prettyDisabled.isPrettyPrint());
    }
}
