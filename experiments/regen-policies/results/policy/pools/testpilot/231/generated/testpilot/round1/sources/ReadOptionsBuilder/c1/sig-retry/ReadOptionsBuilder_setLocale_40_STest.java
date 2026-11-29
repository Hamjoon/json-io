package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_STest {

    @Test
    public void testSetLocale() {
        // Arrange: create a builder and a specific locale
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expectedLocale = Locale.FRANCE; // any non‑default locale

        // Act: set the locale and build the ReadOptions instance
        ReadOptions options = builder.setLocale(expectedLocale).build();

        // Assert: the built options should retain the locale we set
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Locale set in builder should be present in ReadOptions",
                     expectedLocale, options.getLocale());

        // Additionally verify that the builder returns itself for chaining
        ReadOptionsBuilder returnedBuilder = builder.setLocale(Locale.GERMANY);
        assertSame("setLocale should return the same builder instance for chaining",
                   builder, returnedBuilder);
    }
}
