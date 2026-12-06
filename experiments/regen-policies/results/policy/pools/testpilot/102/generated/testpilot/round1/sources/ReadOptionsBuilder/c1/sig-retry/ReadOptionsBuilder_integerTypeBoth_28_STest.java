package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_STest {

    @Test
    public void testIntegerTypeBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BOTH integer types and build the options
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the resulting ReadOptions should not be null
        assertNotNull("ReadOptions should not be null", options);

        // The library version used in the kata does not expose the IntegerType enum
        // or a getter for it, so we verify the configuration via reflection.
        // The internal field that stores the integer‑type setting is named "integerType".
        Field integerTypeField = options.getClass().getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerTypeValue = integerTypeField.get(options);

        // The enum's name for the BOTH setting is "BOTH".  We compare the string
        // representation to avoid a direct compile‑time dependency on the enum type.
        assertNotNull("Integer type field should not be null", integerTypeValue);
        assertEquals("Integer type should be BOTH after calling integerTypeBoth()",
                "BOTH", integerTypeValue.toString());
    }
}
