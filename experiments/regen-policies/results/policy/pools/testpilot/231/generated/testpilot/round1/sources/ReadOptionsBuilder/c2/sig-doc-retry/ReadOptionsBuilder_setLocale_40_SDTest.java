package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SDTest {

    @Test
    public void testSetLocale() throws Exception {
        // Arrange – create a specific locale
        Locale expectedLocale = Locale.FRANCE;

        // Act – set the locale on a new builder and verify chaining
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returnedBuilder = builder.setLocale(expectedLocale);
        assertSame("setLocale should return the same builder instance for chaining",
                   builder, returnedBuilder);

        // Build the ReadOptions and verify the locale was stored (using reflection)
        ReadOptions options = builder.build();
        Field localeField = ReadOptions.class.getDeclaredField("locale");
        localeField.setAccessible(true);
        Object actualLocale = localeField.get(options);
        assertEquals("The locale stored in ReadOptions should match the one set on the builder",
                     expectedLocale, actualLocale);

        // Act – set a null locale and verify that the resulting options reflect the null
        builder.setLocale(null);
        ReadOptions nullLocaleOptions = builder.build();
        Object nullLocale = localeField.get(nullLocaleOptions);
        assertNull("When a null locale is set, the resulting ReadOptions should contain a null locale",
                   nullLocale);
    }
}
