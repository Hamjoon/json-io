package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_integerTypeLong_26_SBDTest {

    @Test
    public void testIntegerTypeLong() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returned = builder.integerTypeLong();

        // Assert: the method should return the same builder (fluent API)
        assertSame("integerTypeLong() should return the same builder instance", builder, returned);

        // Build the options and verify the integer type is LONG
        ReadOptions options = builder.build();

        // Verify the integerType field via reflection (the getter is not public)
        Field field = options.getClass().getDeclaredField("integerType");
        field.setAccessible(true);
        Object value = field.get(options);
        assertEquals("Integer type should be LONG after calling integerTypeLong()",
                ReadOptions.Integers.LONG, value);
    }
}
