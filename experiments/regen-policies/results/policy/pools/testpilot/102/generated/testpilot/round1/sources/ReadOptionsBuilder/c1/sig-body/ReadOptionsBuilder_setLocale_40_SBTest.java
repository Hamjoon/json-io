package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.util.Locale;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SBTest {

    @Test
    public void testSetLocale() {
        // Arrange
        Locale expectedLocale = Locale.CANADA_FRENCH;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.setLocale(expectedLocale);

        // Assert that the builder returns itself (fluent API)
        assertSame("setLocale should return the same builder instance", builder, returned);

        // Use reflection to verify that the internal options have the locale set
        try {
            // Access the private 'options' field of the builder
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // Access the private 'converterOptions' field of the options object
            Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
            converterOptionsField.setAccessible(true);
            Object converterOptions = converterOptionsField.get(options);

            // Access the private 'locale' field of the converterOptions object
            Field localeField = converterOptions.getClass().getDeclaredField("locale");
            localeField.setAccessible(true);
            Locale actualLocale = (Locale) localeField.get(converterOptions);

            // Verify the locale was correctly set
            assertEquals("Locale should be set correctly in the builder's options", expectedLocale, actualLocale);
        } catch (Exception e) {
            fail("Reflection failed while verifying locale: " + e);
        }
    }
}
