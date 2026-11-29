package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Locale;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SBDTest {

    @Test
    public void testSetLocale() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expectedLocale = Locale.FRANCE;

        // Act
        ReadOptionsBuilder returned = builder.setLocale(expectedLocale);

        // Assert that the builder is returned for fluent chaining
        assertSame("setLocale should return the same builder instance", builder, returned);

        // Use reflection to verify that the locale was stored inside the builder's options
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object contains a field named "converterOptions"
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // The converterOptions object contains a field named "locale"
        Field localeField = converterOptions.getClass().getDeclaredField("locale");
        localeField.setAccessible(true);
        Object actualLocale = localeField.get(converterOptions);

        assertEquals("Locale should be stored correctly in the builder", expectedLocale, actualLocale);
    }
}
