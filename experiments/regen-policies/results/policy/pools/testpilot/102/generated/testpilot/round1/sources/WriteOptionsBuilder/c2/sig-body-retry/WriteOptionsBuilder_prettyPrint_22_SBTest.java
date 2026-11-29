package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_22_SBTest {

    @Test
    public void testPrettyPrint() {
        // Verify fluent return
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.prettyPrint(true);
        assertSame("prettyPrint should return the same builder instance", builder, returned);

        // Verify that prettyPrint(true) sets the flag
        WriteOptions optionsTrue = builder.build();
        assertTrue("prettyPrint flag should be true after calling prettyPrint(true)",
                optionsTrue.isPrettyPrint());

        // Verify that prettyPrint(false) clears the flag
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        builder2.prettyPrint(false);
        WriteOptions optionsFalse = builder2.build();
        assertFalse("prettyPrint flag should be false after calling prettyPrint(false)",
                optionsFalse.isPrettyPrint());
    }
}
