package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SBTest {

    @Test
    public void testSetLocale() throws Exception {
        // Create a builder and set a non‑null locale
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expected = Locale.GERMANY;

        // Verify fluent return
        ReadOptionsBuilder returned = builder.setLocale(expected);
        assertSame("setLocale should return the same builder instance", builder, returned);

        // Build the ReadOptions and inspect the locale stored inside
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions must not be null", options);

        Locale actual = extractLocale(options);
        assertEquals("Locale set via builder must be stored in ReadOptions", expected, actual);

        // Now set a null locale and verify that the stored value becomes null
        builder.setLocale(null);
        options = builder.build();
        actual = extractLocale(options);
        assertNull("Setting a null locale should result in a null value in ReadOptions", actual);
    }

    /**
     * Extract the Locale from a ReadOptions instance.
     * <p>
     * The internal representation of the locale has changed across versions of json‑io.
     * In older versions it lived inside a {@code converterOptions} field; in newer versions
     * it is stored directly in the {@code ReadOptions} instance.  This helper tries both
     * approaches using reflection, avoiding any casts to internal types such as
     * {@code ClassValueMap}.
     *
     * @param options the ReadOptions instance created by the builder
     * @return the Locale that was configured (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static Locale extractLocale(ReadOptions options) throws Exception {
        // First try the direct field (newer versions)
        try {
            return (Locale) getField(options, "locale");
        } catch (NoSuchFieldException ignored) {
            // Fall back to the older nested structure
        }

        // Older versions keep the locale inside a ConverterOptions object
        Object converterOptions = getField(options, "converterOptions");
        return (Locale) getField(converterOptions, "locale");
    }

    // Helper to read a private field via reflection
    private static Object getField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
