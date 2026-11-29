package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_39_SDTest {

    @Test
    public void testSetLocale() {
        // Arrange: create a locale that is clearly different from the default (US)
        Locale expectedLocale = Locale.GERMANY;

        // Act: build a ReadOptions instance with the locale set via the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setLocale(expectedLocale);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions must expose the same locale that was set
        assertEquals("The locale set in the builder should be retained in the built ReadOptions",
                     expectedLocale, options.getLocale());
    }
}
