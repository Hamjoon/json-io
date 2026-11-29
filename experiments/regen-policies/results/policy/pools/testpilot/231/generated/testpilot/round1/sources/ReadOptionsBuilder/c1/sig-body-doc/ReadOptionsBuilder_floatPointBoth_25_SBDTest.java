package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_floatPointBoth_25_SBDTest {

    @Test
    public void testFloatPointBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.floatPointBoth();

        // Use reflection to obtain the private 'options' field inside the builder
        Object options = getPrivateField(builder, "options");

        // Use reflection again to obtain the private 'decimalType' field inside the options object
        Object decimalType = getPrivateField(options, "decimalType");

        // Assert: the decimal type should be set to ReadOptions.Decimals.BOTH
        assertEquals(ReadOptions.Decimals.BOTH, decimalType);
    }

    /**
     * Helper that makes a private field accessible and returns its value.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
