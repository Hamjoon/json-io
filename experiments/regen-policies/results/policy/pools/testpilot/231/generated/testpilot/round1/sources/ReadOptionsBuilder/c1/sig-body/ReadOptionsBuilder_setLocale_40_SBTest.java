package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.util.Locale;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SBTest {

    @Test
    public void testSetLocale() throws Exception {
        // Arrange: create a builder and a distinct locale
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expectedLocale = Locale.GERMANY; // any non‑default locale

        // Act: set the locale and build the options
        ReadOptions options = builder.setLocale(expectedLocale).build();

        // Assert: the locale stored inside the built ReadOptions matches the one we set
        // The internal structure is: ReadOptions -> converterOptions -> locale
        Field converterOptionsField = ReadOptions.class.getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field localeField = converterOptions.getClass().getDeclaredField("locale");
        localeField.setAccessible(true);
        Object actualLocale = localeField.get(converterOptions);

        assertEquals("Locale should be set correctly by setLocale()", expectedLocale, actualLocale);
    }
}
