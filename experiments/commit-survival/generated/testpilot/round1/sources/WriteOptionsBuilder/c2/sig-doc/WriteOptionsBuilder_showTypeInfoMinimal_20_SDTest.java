package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_20_SDTest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Call the method under test and verify it returns the same builder (fluent API)
        WriteOptionsBuilder returned = builder.showTypeInfoMinimal();
        assertSame("showTypeInfoMinimal() should return the same builder instance for chaining",
                builder, returned);

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // The minimal type‑info flag must be true
        assertTrue("Minimal type information should be enabled",
                options.isShowTypeInfoMinimal());

        // All other type‑info flags must be false
        assertFalse("Never type information should be disabled",
                options.isShowTypeInfoNever());
        assertFalse("Always type information should be disabled",
                options.isShowTypeInfoAlways());

        // The generic showTypeInfo flag should also be false when minimal is selected
        assertFalse("General showTypeInfo flag should be false when minimal is set",
                options.isShowTypeInfo());
    }
}
