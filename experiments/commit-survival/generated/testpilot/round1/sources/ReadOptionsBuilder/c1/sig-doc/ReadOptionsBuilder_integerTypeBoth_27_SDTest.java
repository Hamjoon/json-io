package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ReadOptionsBuilder#integerTypeBoth()}.
 */
public class ReadOptionsBuilder_integerTypeBoth_27_SDTest {

    @Test
    public void testIntegerTypeBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use both integer representations and build the options
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the resulting ReadOptions must report the BOTH integer type
        assertEquals("The integer type should be BOTH after calling integerTypeBoth()",
                ReadOptions.IntegerType.BOTH,
                options.getIntegerType());
    }
}
