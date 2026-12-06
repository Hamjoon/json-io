package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setLocale_40_SDTest {

    @Test
    public void testSetLocale() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale expectedLocale = Locale.FRANCE;

        // Act
        ReadOptionsBuilder returnedBuilder = builder.setLocale(expectedLocale);
        ReadOptions options = builder.build();

        // Assert
        // The builder should return itself for fluent chaining
        assertSame("setLocale should return the same builder instance for chaining", builder, returnedBuilder);
        // The locale stored in the built ReadOptions must match the one we set
        assertEquals("Locale set via setLocale should be reflected in the built ReadOptions", expectedLocale, options.getLocale());
    }
}
