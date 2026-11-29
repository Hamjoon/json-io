package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_39_SDTest {

    @Test
    public void testSetLocale() {
        // Arrange: create a builder and a distinct locale
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale testLocale = Locale.FRANCE; // a locale different from the default

        // Act: set the locale on the builder and build the options
        builder.setLocale(testLocale);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions should contain the locale we set
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Locale set on builder should be reflected in ReadOptions",
                     testLocale, options.getLocale());
    }
}
