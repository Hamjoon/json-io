package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Locale;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_39_SBTest {

    @Test
    public void testSetLocale() throws Exception {
        // Arrange
        Locale expected = Locale.CANADA_FRENCH;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        builder.setLocale(expected);

        // Use reflection to reach the private 'options' field inside the builder,
        // then the nested 'converterOptions' field, and finally the 'locale' field.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field localeField = converterOptions.getClass().getDeclaredField("locale");
        localeField.setAccessible(true);
        Locale actual = (Locale) localeField.get(converterOptions);

        // Assert
        assertEquals("Locale set via ReadOptionsBuilder#setLocale should be stored correctly",
                     expected, actual);
    }
}
