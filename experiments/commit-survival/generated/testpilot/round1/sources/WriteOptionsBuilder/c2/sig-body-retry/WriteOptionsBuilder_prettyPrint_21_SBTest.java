package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_SBTest {

    @Test
    public void testPrettyPrint() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable pretty‑print
        builder.prettyPrint(true);
        WriteOptions optsTrue = builder.build();

        // Assert – the flag should be true
        assertTrue("prettyPrint should be true after calling prettyPrint(true)",
                optsTrue.isPrettyPrint());

        // Act – disable pretty‑print
        builder.prettyPrint(false);
        WriteOptions optsFalse = builder.build();

        // Assert – the flag should be false
        assertFalse("prettyPrint should be false after calling prettyPrint(false)",
                optsFalse.isPrettyPrint());
    }
}
