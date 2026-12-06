package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Locale;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SBDTest {

    @Test
    public void testSetLocale() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expected = Locale.FRANCE;

        // Act
        builder.setLocale(expected);

        // Use reflection to reach the internal state set by setLocale
        // 1. Get the private 'options' field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        // 2. From the ReadOptions instance, get the private 'converterOptions' field
        Field converterOptionsField = readOptions.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(readOptions);

        // 3. Finally, obtain the 'locale' field from the ConverterOptions instance
        Field localeField = converterOptions.getClass().getDeclaredField("locale");
        localeField.setAccessible(true);
        Locale actual = (Locale) localeField.get(converterOptions);

        // Assert
        assertEquals("Locale should be set correctly by setLocale()", expected, actual);
    }
}
