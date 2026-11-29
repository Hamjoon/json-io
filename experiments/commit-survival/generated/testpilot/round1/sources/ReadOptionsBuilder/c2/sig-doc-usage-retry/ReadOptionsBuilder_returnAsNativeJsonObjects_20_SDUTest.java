package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test that the {@link ReadOptionsBuilder} correctly toggles the
 * {@code returnAsNativeJsonObjects} flag in the resulting {@link ReadOptions}
 * instance.  The test uses reflection to obtain the flag value because the
 * exact getter name may differ between library versions (e.g. {@code isReturnAsNativeJsonObjects}
 * or {@code getReturnAsNativeJsonObjects}).
 */
public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SDUTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Default builder should produce a ReadOptions with the flag disabled
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("By default, returnAsNativeJsonObjects should be false",
                getReturnAsNativeJsonObjects(defaultOptions));

        // After invoking returnAsNativeJsonObjects(), the flag must be enabled
        ReadOptions nativeOptions = new ReadOptionsBuilder()
                .returnAsNativeJsonObjects()
                .build();
        assertTrue("After calling returnAsNativeJsonObjects(), the flag must be true",
                getReturnAsNativeJsonObjects(nativeOptions));
    }

    /**
     * Retrieves the value of the {@code returnAsNativeJsonObjects} flag from a
     * {@link ReadOptions} instance using reflection.  This works with both
     * {@code isReturnAsNativeJsonObjects()} and {@code getReturnAsNativeJsonObjects()}
     * getter naming conventions.
     *
     * @param options the ReadOptions instance
     * @return the flag value
     */
    private static boolean getReturnAsNativeJsonObjects(ReadOptions options) {
        try {
            // Preferred Java‑bean style getter
            Method m = options.getClass().getMethod("isReturnAsNativeJsonObjects");
            return (boolean) m.invoke(options);
        } catch (NoSuchMethodException e) {
            try {
                // Alternate naming used in some versions
                Method m = options.getClass().getMethod("getReturnAsNativeJsonObjects");
                return (boolean) m.invoke(options);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to read returnAsNativeJsonObjects flag", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to read returnAsNativeJsonObjects flag", e);
        }
    }
}
