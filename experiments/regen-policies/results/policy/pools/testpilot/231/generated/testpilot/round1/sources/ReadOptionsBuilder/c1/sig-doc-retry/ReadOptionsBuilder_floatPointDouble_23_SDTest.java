package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SDTest {

    @Test
    public void testFloatPointDouble() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options
        ReadOptions options = builder.floatPointDouble().build();

        // Assert: the resulting ReadOptions must have the flag set to true.
        // Use reflection to avoid depending on the exact getter name, which may vary
        // between library versions.
        boolean flag;
        try {
            java.lang.reflect.Field field = options.getClass()
                                                   .getDeclaredField("floatPointDouble");
            field.setAccessible(true);
            flag = field.getBoolean(options);
        } catch (NoSuchFieldException e) {
            fail("ReadOptions does not contain a field named 'floatPointDouble': " + e);
            return; // unreachable, but keeps the compiler happy
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'floatPointDouble' field: " + e);
            return;
        }

        assertTrue("floatPointDouble() should enable double handling for floating‑point values",
                flag);
    }
}
