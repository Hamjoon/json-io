package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_22_SDTest {

    @Test
    public void testPrettyPrint() {
        // Verify that prettyPrint(true) enables pretty‑printing and returns the same builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.prettyPrint(true);
        assertSame("prettyPrint should return the same builder for chaining", builder, returned);
        WriteOptions optsTrue = builder.build();
        assertTrue("prettyPrint(true) should enable pretty printing", optsTrue.isPrettyPrint());

        // Verify that prettyPrint(false) disables pretty‑printing and also returns the same builder
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        WriteOptionsBuilder returned2 = builder2.prettyPrint(false);
        assertSame("prettyPrint should return the same builder for chaining", builder2, returned2);
        WriteOptions optsFalse = builder2.build();
        assertFalse("prettyPrint(false) should disable pretty printing", optsFalse.isPrettyPrint());
    }
}
