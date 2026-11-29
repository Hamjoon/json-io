package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_shortMetaKeys_13_SBTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // Create a builder and enable short meta keys
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.shortMetaKeys(true);

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Verify that the 'shortMetaKeys' flag inside the options object is true
        Field shortMetaField = options.getClass().getDeclaredField("shortMetaKeys");
        shortMetaField.setAccessible(true);
        boolean shortMetaValue = (boolean) shortMetaField.get(options);
        assertTrue("shortMetaKeys should be true after calling shortMetaKeys(true)", shortMetaValue);

        // Now disable short meta keys and verify the flag flips to false
        builder.shortMetaKeys(false);
        // Re‑read the flag (the same options instance is reused)
        shortMetaValue = (boolean) shortMetaField.get(options);
        assertFalse("shortMetaKeys should be false after calling shortMetaKeys(false)", shortMetaValue);
    }
}
