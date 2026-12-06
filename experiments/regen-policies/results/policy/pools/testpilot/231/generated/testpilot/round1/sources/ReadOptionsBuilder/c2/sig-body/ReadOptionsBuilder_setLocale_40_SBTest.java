package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SBTest {

    @Test
    public void testSetLocale() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expectedLocale = Locale.GERMAN;

        // Act
        ReadOptionsBuilder returnedBuilder = builder.setLocale(expectedLocale);
        ReadOptions readOptions = builder.build();   // build the options to inspect the internal state

        // Assert that the fluent API returns the same builder instance
        assertSame("setLocale should return the same builder instance", builder, returnedBuilder);

        // Use reflection to reach the private ConverterOptions.locale field
        Field converterOptionsField = readOptions.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(readOptions);

        Field localeField = converterOptions.getClass().getDeclaredField("locale");
        localeField.setAccessible(true);
        Locale actualLocale = (Locale) localeField.get(converterOptions);

        assertEquals("Locale set via setLocale should be stored in the built ReadOptions",
                     expectedLocale, actualLocale);
    }
}
