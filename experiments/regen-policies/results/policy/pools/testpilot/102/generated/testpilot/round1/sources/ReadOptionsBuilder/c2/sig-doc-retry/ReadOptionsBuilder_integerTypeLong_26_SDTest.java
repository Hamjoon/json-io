package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.IntegerType;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@link ReadOptionsBuilder#integerTypeLong()} configures the resulting {@code ReadOptions}
 * to use {@link Long} for integer values.
 */
public class ReadOptionsBuilder_integerTypeLong_26_SDTest {

    @Test
    public void testIntegerTypeLong() throws Exception {
        // Build a ReadOptions instance with integerTypeLong() explicitly set
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.integerTypeLong();               // the method under test
        Object readOptions = builder.build();    // the resulting options object

        // Try to obtain the configured integer type via a public getter first
        Class<?> optionsClass = readOptions.getClass();
        Object integerType;
        try {
            Method getter = optionsClass.getMethod("getIntegerType");
            integerType = getter.invoke(readOptions);
        } catch (NoSuchMethodException e) {
            // Fallback to direct field access if the getter does not exist
            Field field = optionsClass.getDeclaredField("integerType");
            field.setAccessible(true);
            integerType = field.get(readOptions);
        }

        // Verify that the integer type is set to the LONG enum constant
        assertEquals(IntegerType.LONG, integerType);
    }
}
