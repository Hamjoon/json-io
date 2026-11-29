package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_39_SBTest {

    @Test
    public void testSetLocale() {
        // Arrange: create a builder and a distinct locale
        Locale expectedLocale = Locale.FRANCE;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the locale on the builder
        builder.setLocale(expectedLocale);

        // Build the ReadOptions instance to inspect the internal state
        ReadOptions options = builder.build();

        // Assert: the locale stored inside the converter options matches the one we set
        assertNotNull("ReadOptions should not be null after build()", options);
        assertNotNull("ConverterOptions should not be null", options.converterOptions);
        assertEquals("Locale should be set correctly by setLocale()", expectedLocale,
                     options.converterOptions.locale);
    }
}
