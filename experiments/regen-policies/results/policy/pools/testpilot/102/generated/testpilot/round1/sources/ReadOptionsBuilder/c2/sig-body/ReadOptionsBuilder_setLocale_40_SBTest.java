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

        // The locale is stored inside ReadOptions.converterOptions.locale.
        // Access it via reflection to avoid depending on package‑private visibility.
        Object converterOptions = getField(options, "converterOptions");
        Locale actual = (Locale) getField(converterOptions, "locale");
        assertEquals("Locale set via builder must be stored in ReadOptions", expected, actual);

        // Now set a null locale and verify that the stored value becomes null
        builder.setLocale(null);
        options = builder.build();
        converterOptions = getField(options, "converterOptions");
        actual = (Locale) getField(converterOptions, "locale");
        assertNull("Setting a null locale should result in a null value in ReadOptions", actual);
    }

    // Helper to read a private field via reflection
    private static Object getField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
