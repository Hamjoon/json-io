package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_STest {

    /**
     * Retrieves the value of the private {@code returnAsJavaObjects} field from a {@link ReadOptions}
     * instance using reflection. This approach works regardless of the public accessor method
     * name (or its absence) in the library version under test.
     *
     * @param options the {@link ReadOptions} instance
     * @return the value of the {@code returnAsJavaObjects} flag
     */
    private static boolean getReturnAsJavaObjects(ReadOptions options) {
        try {
            Field field = ReadOptions.class.getDeclaredField("returnAsJavaObjects");
            field.setAccessible(true);
            return (boolean) field.get(options);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("ReadOptions does not contain a field named 'returnAsJavaObjects'", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access the 'returnAsJavaObjects' field", e);
        }
    }

    @Test
    public void testReturnAsJavaObjects() {
        // Verify the default behaviour (should be false)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("By default, returnAsJavaObjects should be false",
                getReturnAsJavaObjects(defaultOptions));

        // Enable the flag via the builder
        ReadOptions javaObjectOptions = new ReadOptionsBuilder()
                                            .returnAsJavaObjects()
                                            .build();

        // Verify that the flag is now true
        assertTrue("After calling returnAsJavaObjects(), the flag should be true",
                getReturnAsJavaObjects(javaObjectOptions));
    }
}
