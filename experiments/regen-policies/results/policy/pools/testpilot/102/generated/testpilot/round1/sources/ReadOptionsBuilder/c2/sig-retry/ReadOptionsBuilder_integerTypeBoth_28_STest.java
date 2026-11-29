package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_STest {

    @Test
    public void testIntegerTypeBoth() throws Exception {
        // Build a ReadOptions instance with integerTypeBoth() enabled
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBoth()
                .build();

        // Use reflection to obtain the integer type (avoids compile‑time coupling to the exact API)
        java.lang.reflect.Method getIntegerTypeMethod = options.getClass().getMethod("getIntegerType");
        Object integerType = getIntegerTypeMethod.invoke(options);

        // Verify that the integer type handling is set to BOTH
        assertEquals(
                "integerTypeBoth() should configure the integer type to BOTH",
                ReadOptionsBuilder.IntegerType.BOTH,
                integerType
        );
    }
}
