package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SBTest {

    @Test
    public void testSetLocale() throws Exception {
        // Arrange: create a builder and a distinct locale
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expectedLocale = Locale.GERMANY; // any non‑default locale

        // Act: set the locale and build the options
        ReadOptions options = builder.setLocale(expectedLocale).build();

        // Assert: the locale stored inside the built ReadOptions matches the one we set.
        // The internal representation of the locale may have changed over versions.
        // First try to read a private field named "locale". If it does not exist,
        // fall back to a public getter method "getLocale()".
        Locale actualLocale;
        try {
            Field localeField = ReadOptions.class.getDeclaredField("locale");
            localeField.setAccessible(true);
            actualLocale = (Locale) localeField.get(options);
        } catch (NoSuchFieldException nsfe) {
            // No direct field – try the getter method
            Method getLocaleMethod = ReadOptions.class.getMethod("getLocale");
            actualLocale = (Locale) getLocaleMethod.invoke(options);
        }

        assertEquals("Locale should be set correctly by setLocale()", expectedLocale, actualLocale);
    }
}
