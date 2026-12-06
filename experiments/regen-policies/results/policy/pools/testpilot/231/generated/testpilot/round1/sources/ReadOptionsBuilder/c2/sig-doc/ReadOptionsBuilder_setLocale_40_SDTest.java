package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SDTest {

    @Test
    public void testSetLocale() {
        // Arrange – create a specific locale
        Locale expectedLocale = Locale.FRANCE;

        // Act – set the locale on a new builder and verify chaining
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returnedBuilder = builder.setLocale(expectedLocale);
        assertSame("setLocale should return the same builder instance for chaining", builder, returnedBuilder);

        // Build the ReadOptions and verify the locale was stored
        ReadOptions options = builder.build();
        assertEquals("The locale stored in ReadOptions should match the one set on the builder",
                     expectedLocale, options.getLocale());

        // Act – set a null locale and verify that the resulting options reflect the null
        builder.setLocale(null);
        ReadOptions nullLocaleOptions = builder.build();
        assertNull("When a null locale is set, the resulting ReadOptions should contain a null locale",
                   nullLocaleOptions.getLocale());
    }
}
