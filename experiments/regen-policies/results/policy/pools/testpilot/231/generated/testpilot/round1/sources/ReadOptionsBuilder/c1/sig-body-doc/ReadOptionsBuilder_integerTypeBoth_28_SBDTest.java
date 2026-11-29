package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SBDTest {

    @Test
    public void testIntegerTypeBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BOTH integer handling and build the options
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the internal integerType field must be set to ReadOptions.Integers.BOTH
        // (use reflection in case the field is package‑private or lacks a public getter)
        Field integerTypeField = ReadOptions.class.getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerTypeValue = integerTypeField.get(options);

        assertEquals("integerType should be BOTH after calling integerTypeBoth()",
                ReadOptions.Integers.BOTH, integerTypeValue);
    }
}
