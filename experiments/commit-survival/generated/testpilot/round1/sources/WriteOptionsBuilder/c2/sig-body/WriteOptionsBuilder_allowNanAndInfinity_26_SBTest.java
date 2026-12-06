package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#allowNanAndInfinity(boolean)}.
 */
public class WriteOptionsBuilder_allowNanAndInfinity_26_SBTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // 1) Enable the option and verify the internal state is true
        // -----------------------------------------------------------------
        builder.allowNanAndInfinity(true);

        // The builder holds a private field named "options" that contains the flag.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object has a field "allowNanAndInfinity" that should now be true.
        Field flagField = options.getClass().getDeclaredField("allowNanAndInfinity");
        flagField.setAccessible(true);
        boolean flagValue = (Boolean) flagField.get(options);
        assertTrue("allowNanAndInfinity should be true after enabling it", flagValue);

        // -----------------------------------------------------------------
        // 2) Disable the option and verify the internal state is false
        // -----------------------------------------------------------------
        builder.allowNanAndInfinity(false);
        // Re‑use the same reflective handles; the underlying object is the same.
        flagValue = (Boolean) flagField.get(options);
        assertFalse("allowNanAndInfinity should be false after disabling it", flagValue);
    }
}
