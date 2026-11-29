package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_39_STest {

    @Test
    public void testSetLocale() {
        // Arrange: create a specific locale
        Locale expectedLocale = Locale.FRANCE;

        // Act: build a ReadOptions instance with the locale set via the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setLocale(expectedLocale);
        ReadOptions options = builder.build();

        // Assert: the locale stored in the resulting ReadOptions matches the one we set
        assertNotNull("ReadOptions should not be null", options);
        // The ReadOptions class exposes the locale via the locale() accessor (not getLocale())
        assertEquals("Locale should be the one set via the builder",
                     expectedLocale, options.locale());
    }
}
