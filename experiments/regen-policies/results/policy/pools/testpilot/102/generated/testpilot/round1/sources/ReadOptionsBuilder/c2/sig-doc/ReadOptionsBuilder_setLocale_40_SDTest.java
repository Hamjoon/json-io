package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SDTest {

    @Test
    public void testSetLocale() {
        // Arrange: create a builder and a distinct locale
        Locale expectedLocale = Locale.FRANCE;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the locale (verify fluent return) and build the options
        ReadOptionsBuilder returnedBuilder = builder.setLocale(expectedLocale);
        ReadOptions options = builder.build();

        // Assert: the builder returns itself for chaining
        assertSame("setLocale should return the same builder instance for chaining", builder, returnedBuilder);
        // Assert: the built ReadOptions contains the locale we set
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Locale set in builder should be reflected in ReadOptions", expectedLocale, options.getLocale());
    }
}
