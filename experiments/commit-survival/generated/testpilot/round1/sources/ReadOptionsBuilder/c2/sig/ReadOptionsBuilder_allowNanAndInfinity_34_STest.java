package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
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

        // Build options with true and false values
        Object optsTrue = builder.allowNanAndInfinity(true).build();
        Object optsFalse = builder.allowNanAndInfinity(false).build();

        // Use reflection to inspect the private field 'allowNanAndInfinity'
        Field field = optsTrue.getClass().getDeclaredField("allowNanAndInfinity");
        field.setAccessible(true);

        assertTrue("allowNanAndInfinity should be true when set to true", (Boolean) field.get(optsTrue));
        assertFalse("allowNanAndInfinity should be false when set to false", (Boolean) field.get(optsFalse));
    }
}
