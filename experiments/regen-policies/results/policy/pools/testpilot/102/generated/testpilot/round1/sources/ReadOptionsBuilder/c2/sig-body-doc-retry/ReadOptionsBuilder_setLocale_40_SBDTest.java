package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SBDTest {

    @Test
    public void testSetLocale() {
        // Arrange – create a locale that is easy to recognise
        Locale expectedLocale = Locale.CANADA_FRENCH;

        // Act – build a ReadOptions instance with the locale set via the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions readOptions = builder.setLocale(expectedLocale).build();

        // Assert – the locale stored inside the built ReadOptions matches the one we set
        assertNotNull("ReadOptions should not be null", readOptions);
        // ReadOptions exposes the locale via a getter
        assertEquals("Locale should be stored in the ReadOptions",
                     expectedLocale,
                     readOptions.getLocale());
    }
}
