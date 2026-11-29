package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests that {@link ReadOptionsBuilder#integerTypeBoth()} correctly configures the
 * {@link ReadOptions.Integers} setting to {@code BOTH}.
 */
public class ReadOptionsBuilder_integerTypeBoth_28_SBDTest {

    @Test
    public void testIntegerTypeBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.integerTypeBoth();

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should be an instance of ReadOptions; obtain its 'integerType' field
        Field integerTypeField = options.getClass().getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerType = integerTypeField.get(options);

        // Assert: the integer type is set to BOTH
        assertEquals(ReadOptions.Integers.BOTH, integerType);
    }
}
