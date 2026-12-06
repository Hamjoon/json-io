package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SDTest {

    @Test
    public void testSetLocale() {
        // Arrange – create a builder and a specific locale
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expectedLocale = Locale.CANADA_FRENCH;

        // Act – set the locale and capture the returned builder (fluent API)
        ReadOptionsBuilder returnedBuilder = builder.setLocale(expectedLocale);

        // Assert – the builder returns itself for chaining
        assertSame("setLocale should return the same builder instance for chaining", builder, returnedBuilder);

        // Build the ReadOptions and verify the locale was stored correctly
        ReadOptions options = builder.build();
        assertEquals("The locale stored in ReadOptions should match the one set on the builder",
                     expectedLocale, options.getLocale());

        // Additional check – setting a null locale should clear the value
        builder.setLocale(null);
        ReadOptions optionsAfterNull = builder.build();
        assertNull("Setting a null locale should result in a null locale in the built options",
                   optionsAfterNull.getLocale());
    }
}
