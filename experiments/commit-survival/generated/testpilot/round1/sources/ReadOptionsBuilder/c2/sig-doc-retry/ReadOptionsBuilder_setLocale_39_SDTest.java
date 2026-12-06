package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_39_SDTest {

    @Test
    public void testSetLocale() throws Exception {
        // Arrange: create a locale that is clearly different from the default (US)
        Locale expectedLocale = Locale.GERMANY;

        // Act: build a ReadOptions instance with the locale set via the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setLocale(expectedLocale);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions must retain the same locale that was set.
        // ReadOptions does not expose a public getter for the locale, so we obtain it via reflection.
        Field localeField = ReadOptions.class.getDeclaredField("locale");
        localeField.setAccessible(true);
        Locale actualLocale = (Locale) localeField.get(options);

        assertEquals("The locale set in the builder should be retained in the built ReadOptions",
                     expectedLocale, actualLocale);
    }
}
