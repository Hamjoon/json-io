package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_39_STest {

    @Test
    public void testSetLocale() {
        // Arrange: create a builder and a specific locale
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expectedLocale = Locale.CANADA_FRENCH;

        // Act: set the locale and build the options
        builder.setLocale(expectedLocale);
        ReadOptions options = builder.build();

        // Assert: the built options should contain the locale we set
        assertEquals("Locale should be set to the value provided", expectedLocale, options.getLocale());

        // Act: set the locale to null and rebuild
        builder.setLocale(null);
        ReadOptions nullLocaleOptions = builder.build();

        // Assert: the locale in the options should now be null
        assertNull("Locale should be null after setting null", nullLocaleOptions.getLocale());
    }
}
