package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_STest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to treat integers as Long and build the options
        ReadOptions options = builder.integerTypeLong().build();

        // Assert: the integer type option should now be Long.class
        assertEquals("The integer type should be configured to Long.class",
                     Long.class, options.getIntegerType());

        // Additionally, verify that the default (before configuration) is not Long
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertNotEquals("Default integer type should not be Long.class",
                        Long.class, defaultOptions.getIntegerType());
    }
}
