package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_46_STest {

    @Test
    public void testLongDateFormat() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke longDateFormat()
        WriteOptionsBuilder returned = builder.longDateFormat();

        // Assert: the builder returns itself for fluent chaining
        assertSame("longDateFormat should return the same builder instance for chaining", builder, returned);

        // Build the WriteOptions and verify that the long‑date flag is set
        WriteOptions options = builder.build();

        // The long date format flag should be true after calling longDateFormat()
        assertTrue("The longDateFormat call should enable the long‑date flag in WriteOptions",
                options.isLongDateFormat());
    }
}
