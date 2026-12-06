package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Locale;
import java.lang.reflect.Method;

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
        try {
            Method getLocaleMethod = readOptions.getClass().getMethod("getLocale");
            Locale actualLocale = (Locale) getLocaleMethod.invoke(readOptions);
            assertEquals("Locale set via builder should be retained in ReadOptions", expectedLocale, actualLocale);
        } catch (Exception e) {
            fail("Failed to retrieve locale from ReadOptions: " + e);
        }
    }
}
