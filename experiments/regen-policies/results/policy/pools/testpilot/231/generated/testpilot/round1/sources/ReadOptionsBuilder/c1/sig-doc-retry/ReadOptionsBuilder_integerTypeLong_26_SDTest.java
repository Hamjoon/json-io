package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_SDTest {

    @Test
    public void testIntegerTypeLong() throws Exception {
        // Build a ReadOptions instance with the integer type forced to Long
        ReadOptions options = new ReadOptionsBuilder()
                                    .integerTypeLong()
                                    .build();

        // Verify that the options object is not null
        assertNotNull("ReadOptions should not be null", options);

        // Use reflection to obtain the private integerType field from ReadOptions
        Field integerTypeField = options.getClass().getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerType = integerTypeField.get(options);

        // Verify that the integer type configured by the builder is Long.class
        assertEquals("Integer type should be Long when integerTypeLong() is used",
                     Long.class,
                     integerType);
    }
}
