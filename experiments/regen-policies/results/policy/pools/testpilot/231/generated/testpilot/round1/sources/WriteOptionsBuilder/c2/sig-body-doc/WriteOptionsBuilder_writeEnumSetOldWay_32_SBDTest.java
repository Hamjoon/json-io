package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code writeEnumSetOldWay(boolean)} method of {@link WriteOptionsBuilder}.
 * The method should set the internal {@code enumSetWrittenOldWay} flag in the
 * builder's options object.
 */
public class WriteOptionsBuilder_writeEnumSetOldWay_32_SBDTest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // Create a fresh builder instance.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // --------------------------------------------------------------------
        // First, enable the old‑way handling and verify the internal flag is true.
        // --------------------------------------------------------------------
        builder.writeEnumSetOldWay(true);

        // The builder keeps its configuration in a private field named "options".
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object there is a private boolean field
        // "enumSetWrittenOldWay" that should now be true.
        Field flagField = options.getClass().getDeclaredField("enumSetWrittenOldWay");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(options);
        assertTrue("enumSetWrittenOldWay should be true after writeEnumSetOldWay(true)", flagValue);

        // --------------------------------------------------------------------
        // Now, disable the old‑way handling and verify the flag becomes false.
        // --------------------------------------------------------------------
        builder.writeEnumSetOldWay(false);
        // Re‑read the flag (the same options instance is reused).
        flagValue = (boolean) flagField.get(options);
        assertFalse("enumSetWrittenOldWay should be false after writeEnumSetOldWay(false)", flagValue);
    }
}
