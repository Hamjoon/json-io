package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_STest {

    @Test
    public void testReturnAsJavaObjects() {
        // Verify default behavior (should be false)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("By default, returnAsJavaObjects should be false",
                getReturnAsJavaObjectsViaReflection(defaultOptions));

        // Apply the returnAsJavaObjects setting
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsJavaObjects(); // enable the flag

        // Build the options and verify the flag is now true
        ReadOptions options = builder.build();
        assertTrue("After calling returnAsJavaObjects(), the flag should be true",
                getReturnAsJavaObjectsViaReflection(options));

        // Verify method chaining works (return value should be the same builder instance)
        ReadOptionsBuilder chained = new ReadOptionsBuilder();
        ReadOptionsBuilder result = chained.returnAsJavaObjects();
        assertSame("returnAsJavaObjects() should return the same builder instance for chaining",
                chained, result);
    }

    /**
     * Helper that uses reflection to read the private {@code returnAsJavaObjects}
     * field from a {@link ReadOptions} instance. This avoids a direct dependency
     * on a getter that may not exist in the library version under test.
     */
    private static boolean getReturnAsJavaObjectsViaReflection(ReadOptions options) {
        try {
            java.lang.reflect.Field field = ReadOptions.class.getDeclaredField("returnAsJavaObjects");
            field.setAccessible(true);
            return (Boolean) field.get(options);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access returnAsJavaObjects field", e);
        }
    }
}
