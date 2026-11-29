package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_STest {

    @Test
    public void testSetLocale() throws Exception {
        // Arrange – create a builder and a distinct locale
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expectedLocale = Locale.CANADA_FRENCH;

        // Act – set the locale and build the options
        ReadOptionsBuilder returnedBuilder = builder.setLocale(expectedLocale);
        ReadOptions options = builder.build();

        // Assert – the builder should be returned for fluent usage
        assertSame("setLocale should return the same builder instance for chaining",
                builder, returnedBuilder);

        // Assert – the built ReadOptions must contain the locale we set.
        // ReadOptions does not expose a public getLocale() method, so we obtain it via reflection.
        assertNotNull("ReadOptions should not be null after build()", options);
        Field localeField = options.getClass().getDeclaredField("locale");
        localeField.setAccessible(true);
        Locale actualLocale = (Locale) localeField.get(options);
        assertEquals("Locale set on the builder must be reflected in the built ReadOptions",
                expectedLocale, actualLocale);
    }
}
