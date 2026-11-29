package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_27_SBDTest {

    @Test
    public void testIntegerTypeBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BOTH integer types and build the options object
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the resulting ReadOptions must have its integerType set to BOTH
        assertNotNull("ReadOptions should not be null", options);

        // The integerType field may be package‑private or private; use reflection to read it safely
        Field integerTypeField = ReadOptions.class.getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerTypeValue = integerTypeField.get(options);

        assertEquals("integerType should be set to BOTH",
                ReadOptions.Integers.BOTH,
                integerTypeValue);
    }
}
