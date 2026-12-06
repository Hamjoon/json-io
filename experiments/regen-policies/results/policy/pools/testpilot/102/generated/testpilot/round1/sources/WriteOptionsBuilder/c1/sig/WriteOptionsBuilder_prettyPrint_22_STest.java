package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_22_STest {

    @Test
    public void testPrettyPrint() {
        // Test that enabling pretty‑print results in a true flag in the built options
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder();
        WriteOptions optionsTrue = builderTrue.prettyPrint(true).build();
        assertTrue("prettyPrint(true) should set the flag to true", optionsTrue.isPrettyPrint());

        // Test that disabling pretty‑print results in a false flag in the built options
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder();
        WriteOptions optionsFalse = builderFalse.prettyPrint(false).build();
        assertFalse("prettyPrint(false) should set the flag to false", optionsFalse.isPrettyPrint());
    }
}
