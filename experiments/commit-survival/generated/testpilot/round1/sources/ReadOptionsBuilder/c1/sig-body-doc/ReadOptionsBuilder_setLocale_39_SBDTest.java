package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Locale;

import static org.junit.Assert.assertEquals;

public class ReadOptionsBuilder_setLocale_39_SBDTest {

    @Test
    public void testSetLocale() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expectedLocale = Locale.GERMANY;

        // Act
        builder.setLocale(expectedLocale);

        // Use reflection to reach the internal state that stores the locale.
        // The builder holds a private field named "options".
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The "options" object holds a field named "converterOptions".
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // Finally, the "converterOptions" object holds the "locale" field.
        Field localeField = converterOptions.getClass().getDeclaredField("locale");
        localeField.setAccessible(true);
        Locale actualLocale = (Locale) localeField.get(converterOptions);

        // Assert
        assertEquals("The locale set via the builder should be stored correctly.", expectedLocale, actualLocale);
    }
}
