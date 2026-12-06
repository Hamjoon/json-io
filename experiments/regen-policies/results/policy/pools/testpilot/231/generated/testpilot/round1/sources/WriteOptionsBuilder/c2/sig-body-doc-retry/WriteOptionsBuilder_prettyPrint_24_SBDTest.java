package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_SBDTest {

    @Test
    public void testPrettyPrint() {
        // Verify that enabling pretty‑print sets the flag to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.prettyPrint(true).build();
        assertTrue("prettyPrint should be true when set to true", optionsTrue.isPrettyPrint());

        // Verify that disabling pretty‑print sets the flag to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.prettyPrint(false).build();
        assertFalse("prettyPrint should be false when set to false", optionsFalse.isPrettyPrint());
    }
}
