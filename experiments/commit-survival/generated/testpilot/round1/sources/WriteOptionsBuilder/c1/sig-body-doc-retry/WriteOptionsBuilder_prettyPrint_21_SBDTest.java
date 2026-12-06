package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_SBDTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // prettyPrint set to false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();
        assertFalse(getPrettyPrintFlag(optionsFalse));

        // prettyPrint set to true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        assertTrue(getPrettyPrintFlag(optionsTrue));
    }

    /**
     * Retrieves the pretty‑print flag from a {@link WriteOptions} instance.
     * <p>
     * The original test accessed a private field named {@code prettyPrint},
     * but recent versions of json‑io expose the flag via a public accessor
     * {@code isPrettyPrint()}. This helper first tries to invoke that accessor;
     * if it is not present (for older library versions) it falls back to
     * reflective field access.
     *
     * @param options the {@link WriteOptions} instance
     * @return the value of the pretty‑print flag
     */
    private static boolean getPrettyPrintFlag(WriteOptions options) {
        try {
            // Preferred: use the public accessor if it exists
            Method accessor = WriteOptions.class.getMethod("isPrettyPrint");
            return (Boolean) accessor.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // Older versions may not have the accessor – fall back to field access
            try {
                Field field = WriteOptions.class.getDeclaredField("prettyPrint");
                field.setAccessible(true);
                return (Boolean) field.get(options);
            } catch (Exception e) {
                throw new RuntimeException("Unable to obtain prettyPrint flag", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error invoking isPrettyPrint()", e);
        }
    }
}
