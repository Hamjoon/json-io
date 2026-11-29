package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_22_SBTest {

    @Test
    public void testPrettyPrint() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify method chaining returns the same builder instance
        WriteOptionsBuilder returned = builder.prettyPrint(true);
        assertSame("prettyPrint should return the same builder instance", builder, returned);

        // Build the options and verify the flag is set to true
        WriteOptions optsTrue = builder.build();
        assertTrue("prettyPrint flag should be true after setting true", optsTrue.isPrettyPrint());

        // Change the flag to false and verify the change is reflected
        builder.prettyPrint(false);
        WriteOptions optsFalse = builder.build();
        assertFalse("prettyPrint flag should be false after setting false", optsFalse.isPrettyPrint());
    }
}
