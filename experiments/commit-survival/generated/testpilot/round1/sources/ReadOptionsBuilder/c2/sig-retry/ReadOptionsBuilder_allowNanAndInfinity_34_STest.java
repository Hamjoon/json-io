package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_34_STest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Verify fluent API returns the same builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.allowNanAndInfinity(true);
        assertSame("allowNanAndInfinity should return the same builder instance", builder, returned);

        // Build options with true value
        ReadOptionsBuilder trueBuilder = new ReadOptionsBuilder().allowNanAndInfinity(true);
        Object optsTrue = trueBuilder.build();

        // Build options with false value
        ReadOptionsBuilder falseBuilder = new ReadOptionsBuilder().allowNanAndInfinity(false);
        Object optsFalse = falseBuilder.build();

        // Use reflection to inspect the private field 'allowNanAndInfinity' in the built options
        Field field = optsTrue.getClass().getDeclaredField("allowNanAndInfinity");
        field.setAccessible(true);

        assertTrue("allowNanAndInfinity should be true when set to true", (Boolean) field.get(optsTrue));
        assertFalse("allowNanAndInfinity should be false when set to false", (Boolean) field.get(optsFalse));
    }
}
