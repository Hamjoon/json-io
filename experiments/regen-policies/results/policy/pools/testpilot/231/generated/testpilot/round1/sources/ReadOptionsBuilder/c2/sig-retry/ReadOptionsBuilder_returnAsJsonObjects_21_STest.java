package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_STest {

    @Test
    public void testReturnAsJsonObjects() {
        // Build a ReadOptions instance with the returnAsJsonObjects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Verify that the flag is indeed set to true using reflection
        assertTrue("returnAsJsonObjects should be true after invoking the builder method",
                getReturnAsJsonObjects(options));

        // Also verify that a newly built ReadOptions without the flag defaults to false
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("returnAsJsonObjects should be false by default",
                getReturnAsJsonObjects(defaultOptions));
    }

    /**
     * Retrieves the value of the private {@code returnAsJsonObjects} field from a {@link ReadOptions}
     * instance using reflection. This approach works regardless of the presence (or absence) of a
     * public accessor method.
     *
     * @param options the ReadOptions instance
     * @return the value of the {@code returnAsJsonObjects} flag
     */
    private static boolean getReturnAsJsonObjects(ReadOptions options) {
        try {
            Field field = options.getClass().getDeclaredField("returnAsJsonObjects");
            field.setAccessible(true);
            return (Boolean) field.get(options);
        } catch (NoSuchFieldException e) {
            // If the field name changes in future versions, fall back to a conventional getter if it exists
            try {
                return (Boolean) options.getClass()
                        .getMethod("isReturnAsJsonObjects")
                        .invoke(options);
            } catch (Exception ignored) {
                // No accessible method; rethrow the original exception for clarity
                throw new RuntimeException("Unable to determine returnAsJsonObjects flag", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to access returnAsJsonObjects flag via reflection", e);
        }
    }
}
