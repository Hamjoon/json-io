package com.cedarsoftware.io;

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

        // Assert: the internal integer handling field must be set to ReadOptions.Integers.BOTH
        // The field in ReadOptions is named "integers"
        Field integersField = ReadOptions.class.getDeclaredField("integers");
        integersField.setAccessible(true);
        Object integerTypeValue = integersField.get(options);

        assertEquals("integerType should be BOTH after calling integerTypeBoth()",
                ReadOptions.Integers.BOTH, integerTypeValue);
    }
}
