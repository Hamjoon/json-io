package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class ReadOptionsBuilder_integerTypeLong_26_SBDTest {

    @Test
    public void testIntegerTypeLong() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returned = builder.integerTypeLong();

        // Assert: the builder returns itself (fluent API)
        assertSame("integerTypeLong() should return the same builder instance", builder, returned);

        // Build the options
        ReadOptions options = builder.build();

        // Verify the integer type is set to LONG.
        // The ReadOptions class does not expose a public getter for the integer type in this version,
        // so we obtain the value via reflection.
        Field integerTypeField = ReadOptions.class.getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        ReadOptions.Integers actual = (ReadOptions.Integers) integerTypeField.get(options);

        assertEquals("Integer type should be LONG after calling integerTypeLong()",
                ReadOptions.Integers.LONG, actual);
    }
}
