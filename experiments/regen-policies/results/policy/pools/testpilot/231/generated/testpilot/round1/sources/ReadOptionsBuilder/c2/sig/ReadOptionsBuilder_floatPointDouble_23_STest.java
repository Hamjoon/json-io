package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#floatPointDouble()}.
 */
public class ReadOptionsBuilder_floatPointDouble_23_STest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – enable the float‑point‑as‑double option
        ReadOptionsBuilder returned = builder.floatPointDouble();

        // Assert – the builder returns itself (fluent API)
        assertSame("floatPointDouble() should return the same builder instance", builder, returned);

        // Build the ReadOptions instance
        Object readOptions = builder.build();

        // Verify that the internal flag is set to true.
        // The flag name in ReadOptions is "floatPointDouble" (as per library convention).
        Field flagField = readOptions.getClass().getDeclaredField("floatPointDouble");
        flagField.setAccessible(true);
        Object flagValue = flagField.get(readOptions);

        assertTrue("The floatPointDouble flag should be true after calling floatPointDouble()", 
                   Boolean.TRUE.equals(flagValue));
    }
}
