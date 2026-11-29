package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link ReadOptionsBuilder#integerTypeBoth()}.
 */
public class ReadOptionsBuilder_integerTypeBoth_27_SDTest {

    @Test
    public void testIntegerTypeBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use both integer representations and build the options
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the resulting ReadOptions must report the BOTH integer type.
        // Use reflection to avoid compile‑time coupling to the exact enum type name.
        Method getIntegerTypeMethod = options.getClass().getMethod("getIntegerType");
        Object integerType = getIntegerTypeMethod.invoke(options);

        assertNotNull("Integer type should not be null", integerType);
        assertEquals("BOTH", integerType.toString());
    }
}
