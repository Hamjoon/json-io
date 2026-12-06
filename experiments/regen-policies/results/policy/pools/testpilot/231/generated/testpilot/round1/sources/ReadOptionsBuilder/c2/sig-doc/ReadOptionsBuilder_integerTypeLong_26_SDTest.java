package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests that {@link ReadOptionsBuilder#integerTypeLong()} configures the resulting {@link ReadOptions}
 * to use {@link Long} for integer values.
 */
public class ReadOptionsBuilder_integerTypeLong_26_SDTest {

    @Test
    public void testIntegerTypeLong() throws Exception {
        // Build a ReadOptions instance with integerTypeLong() enabled
        ReadOptions options = new ReadOptionsBuilder()
                                    .integerTypeLong()
                                    .build();

        // The ReadOptions class stores the integer type in a private field named "integerType".
        // Use reflection to verify that the field is set to Long.class.
        Field integerTypeField = options.getClass().getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerType = integerTypeField.get(options);

        assertEquals("ReadOptions should be configured to use Long for integer values",
                     Long.class, integerType);
    }
}
