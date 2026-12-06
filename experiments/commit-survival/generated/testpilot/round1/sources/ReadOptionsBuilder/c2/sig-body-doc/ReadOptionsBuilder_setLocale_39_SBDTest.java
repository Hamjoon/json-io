package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Locale;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_39_SBDTest {

    @Test
    public void testSetLocale() throws Exception {
        // Arrange
        Locale expectedLocale = Locale.JAPAN;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.setLocale(expectedLocale);

        // Assert that the builder returns itself for fluent chaining
        assertSame("setLocale should return the same builder instance for chaining", builder, returned);

        // Use reflection to reach the internal locale field
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object contains a ConverterOptions field named 'converterOptions'
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // Finally, the ConverterOptions holds the Locale in a field named 'locale'
        Field localeField = converterOptions.getClass().getDeclaredField("locale");
        localeField.setAccessible(true);
        Locale actualLocale = (Locale) localeField.get(converterOptions);

        // Verify that the locale was correctly stored
        assertEquals("Locale set via setLocale should be stored in the builder's options",
                expectedLocale, actualLocale);
    }
}
