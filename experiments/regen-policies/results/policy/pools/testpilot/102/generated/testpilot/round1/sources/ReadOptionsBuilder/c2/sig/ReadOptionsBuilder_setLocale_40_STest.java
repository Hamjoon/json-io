package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_STest {

    @Test
    public void testSetLocale() {
        // Arrange: create a specific locale
        Locale expectedLocale = Locale.US;

        // Act: set the locale on the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Verify that the builder returns itself for fluent chaining
        assertSame("setLocale should return the same builder instance for chaining",
                builder, builder.setLocale(expectedLocale));

        ReadOptions options = builder.build();

        // Assert: the built ReadOptions should contain the locale we set
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Locale set on builder should be reflected in ReadOptions",
                expectedLocale, options.getLocale());
    }
}
