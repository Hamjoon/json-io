package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#skipNullFields(boolean)}.
 */
public class WriteOptionsBuilder_skipNullFields_25_SBTest {

    @Test
    public void testSkipNullFields() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Helper to read the current value of the 'skipNullFields' flag
        java.util.function.Supplier<Boolean> getSkipFlag = () -> {
            try {
                Field skipField = options.getClass().getDeclaredField("skipNullFields");
                skipField.setAccessible(true);
                return (Boolean) skipField.get(options);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // By default the flag should be false (the library defaults to writing nulls)
        assertFalse("Default skipNullFields should be false", getSkipFlag.get());

        // Enable skipping of null fields and verify the flag changes
        builder.skipNullFields(true);
        assertTrue("skipNullFields should be true after calling skipNullFields(true)", getSkipFlag.get());

        // Disable again and verify
        builder.skipNullFields(false);
        assertFalse("skipNullFields should be false after calling skipNullFields(false)", getSkipFlag.get());
    }
}
