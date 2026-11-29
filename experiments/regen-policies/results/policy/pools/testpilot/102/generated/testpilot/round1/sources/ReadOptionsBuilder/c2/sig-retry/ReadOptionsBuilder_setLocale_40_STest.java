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

        // Verify that the builder now holds the expected locale
        assertEquals("Builder should store the locale that was set",
                expectedLocale, builder.getLocale());

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions should not be null
        assertNotNull("ReadOptions should not be null", options);
        // (ReadOptions does not expose a getLocale() method, so we only verify the builder state.)
    }
}
