package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Locale;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_STest {

    @Test
    public void testSetLocale() {
        // Arrange – create a locale we will set on the builder
        Locale expectedLocale = Locale.GERMANY;

        // Act – configure the builder and obtain the built ReadOptions instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setLocale(expectedLocale);

        Object readOptions;
        // The concrete method name may be "build" or "create" depending on library version.
        // Use reflection to stay compatible with either.
        try {
            Method buildMethod = ReadOptionsBuilder.class.getMethod("build");
            readOptions = buildMethod.invoke(builder);
        } catch (NoSuchMethodException e) {
            try {
                Method createMethod = ReadOptionsBuilder.class.getMethod("create");
                readOptions = createMethod.invoke(builder);
            } catch (Exception ex) {
                fail("Neither build() nor create() method exists on ReadOptionsBuilder: " + ex);
                return; // unreachable, but keeps compiler happy
            }
        } catch (Exception e) {
            fail("Exception while invoking builder method: " + e);
            return;
        }

        assertNotNull("ReadOptions instance should not be null", readOptions);

        // Assert – the locale stored in the resulting ReadOptions matches what we set
        Locale actualLocale = null;
        try {
            // First try a public getter
            Method getLocaleMethod = readOptions.getClass().getMethod("getLocale");
            actualLocale = (Locale) getLocaleMethod.invoke(readOptions);
        } catch (NoSuchMethodException ignored) {
            // If no getter, fall back to direct field access
            try {
                Field localeField = readOptions.getClass().getDeclaredField("locale");
                localeField.setAccessible(true);
                actualLocale = (Locale) localeField.get(readOptions);
            } catch (Exception ex) {
                fail("Unable to retrieve locale from ReadOptions: " + ex);
            }
        } catch (Exception e) {
            fail("Failed to invoke getLocale on ReadOptions: " + e);
        }

        assertNotNull("Locale retrieved from ReadOptions should not be null", actualLocale);
        assertEquals("Locale set via builder should be retained in ReadOptions",
                expectedLocale, actualLocale);
    }
}
