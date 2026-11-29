package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SBDTest {

    @Test
    public void testSetLocale() {
        // Arrange: create a builder and a test locale
        Locale testLocale = Locale.CANADA_FRENCH;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the locale on the builder and build the options
        builder.setLocale(testLocale);
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions must contain the locale we set.
        // The locale is stored directly inside ReadOptions (no public getter).
        // Use reflection to access it.
        try {
            // Access the private 'locale' field of ReadOptions
            java.lang.reflect.Field localeField = ReadOptions.class.getDeclaredField("locale");
            localeField.setAccessible(true);
            Locale actualLocale = (Locale) localeField.get(options);

            assertEquals("The locale set via the builder should be stored in the options",
                         testLocale, actualLocale);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying locale: " + e);
        }
    }
}
