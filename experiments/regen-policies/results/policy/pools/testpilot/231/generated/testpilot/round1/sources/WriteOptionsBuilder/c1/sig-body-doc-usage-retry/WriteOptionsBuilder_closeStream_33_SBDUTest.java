package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link WriteOptionsBuilder#closeStream(boolean)} method.
 */
public class WriteOptionsBuilder_closeStream_33_SBDUTest {

    @Test
    public void testCloseStream() {
        // Default behaviour – closeStream should be true
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();

        // Explicitly set closeStream to false
        WriteOptions falseOptions = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        // Verify the flag via the public accessor (if present) or via reflection fallback
        boolean defaultClose = readCloseStreamFlag(defaultOptions);
        boolean falseClose   = readCloseStreamFlag(falseOptions);

        assertTrue("Default closeStream should be true", defaultClose);
        assertFalse("closeStream set to false should be reflected in the built options", falseClose);
    }

    /**
     * Reads the {@code closeStream} flag from a {@link WriteOptions} instance.
     * <p>
     * The JSON‑IO library exposes this flag either through an {@code isCloseStream()}
     * method or a {@code getCloseStream()} method.  If neither accessor is present,
     * the method falls back to direct field access via reflection.
     *
     * @param options the {@code WriteOptions} instance
     * @return the value of the {@code closeStream} flag
     */
    private static boolean readCloseStreamFlag(WriteOptions options) {
        try {
            // Preferred: public boolean isCloseStream()
            return (boolean) options.getClass()
                                    .getMethod("isCloseStream")
                                    .invoke(options);
        } catch (NoSuchMethodException ignored) {
            // Alternate public accessor: boolean getCloseStream()
            try {
                return (boolean) options.getClass()
                                        .getMethod("getCloseStream")
                                        .invoke(options);
            } catch (NoSuchMethodException ignored2) {
                // Last resort: direct field access (private field)
                try {
                    java.lang.reflect.Field field = options.getClass()
                                                          .getDeclaredField("closeStream");
                    field.setAccessible(true);
                    return (boolean) field.get(options);
                } catch (Exception e) {
                    throw new RuntimeException("Unable to read closeStream flag from WriteOptions", e);
                }
            } catch (Exception e) {
                throw new RuntimeException("Error invoking getCloseStream()", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error invoking isCloseStream()", e);
        }
    }
}
