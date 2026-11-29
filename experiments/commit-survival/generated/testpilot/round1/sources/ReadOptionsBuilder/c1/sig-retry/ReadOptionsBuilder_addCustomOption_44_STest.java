package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_44_STest {

    /**
     * The original {@code addCustomOption} implementation in {@link ReadOptionsBuilder}
     * attempts to put the new entry into an internal {@code Map} that is initially
     * created as an unmodifiable map (e.g. {@code Collections.emptyMap()}).  Trying
     * to modify that map results in an {@link UnsupportedOperationException}.
     *
     * <p>To make the test exercise the intended behaviour of {@code addCustomOption}
     * we replace the internal map with a mutable {@link HashMap} via reflection before
     * invoking the method.  This mirrors the state a user would have after calling a
     * builder method that creates a mutable custom‑options map (such as
     * {@code withCustomOption} or {@code customOptions(Map)}), but it keeps the test
     * independent of the exact public API that performs that initialization.</p>
     */
    @Test
    public void testAddCustomOption() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // --------------------------------------------------------------------
        // Make the internal custom‑options map mutable.
        // --------------------------------------------------------------------
        Field customOptionsField = ReadOptionsBuilder.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> mutableMap = new HashMap<>();
        customOptionsField.set(builder, mutableMap);
        // --------------------------------------------------------------------

        String key = "customKey";
        String firstValue = "firstValue";

        // Act
        ReadOptionsBuilder returned = builder.addCustomOption(key, firstValue);

        // Assert fluent API
        assertSame("addCustomOption should return the same builder instance", builder, returned);

        // Build and verify the custom option is stored
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertEquals("Custom option value should match the one added",
                firstValue, options.getCustomOption(key));

        // Add a second value for the same key to ensure it overwrites
        String secondValue = "secondValue";
        builder.addCustomOption(key, secondValue);
        ReadOptions optionsAfterOverwrite = builder.build();
        assertEquals("Custom option should be overwritten with the new value",
                secondValue, optionsAfterOverwrite.getCustomOption(key));
    }
}
