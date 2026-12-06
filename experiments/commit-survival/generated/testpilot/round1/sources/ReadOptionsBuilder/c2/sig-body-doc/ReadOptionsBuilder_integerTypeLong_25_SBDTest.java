package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_25_SBDTest {

    @Test
    public void testIntegerTypeLong() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set integer type to LONG
        builder.integerTypeLong();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to read the private 'integerType' field
        Field integerTypeField = ReadOptions.class.getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerTypeValue = integerTypeField.get(options);

        // Assert: the integer type should be LONG
        assertEquals("Integer type should be set to LONG",
                ReadOptions.Integers.LONG, integerTypeValue);
    }
}
