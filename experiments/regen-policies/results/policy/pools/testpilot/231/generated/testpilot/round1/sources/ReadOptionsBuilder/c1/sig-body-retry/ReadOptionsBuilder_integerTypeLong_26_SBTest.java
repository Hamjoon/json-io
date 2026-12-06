package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

public class ReadOptionsBuilder_integerTypeLong_26_SBTest {

    @Test
    public void testIntegerTypeLong() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the integer type to LONG and build the options
        ReadOptions options = builder.integerTypeLong().build();

        // Assert: the integer type should be LONG
        // Use reflection to obtain the private field because the accessor is not public
        Field integerTypeField = options.getClass().getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerTypeValue = integerTypeField.get(options);

        assertEquals(ReadOptions.Integers.LONG, integerTypeValue);
    }
}
