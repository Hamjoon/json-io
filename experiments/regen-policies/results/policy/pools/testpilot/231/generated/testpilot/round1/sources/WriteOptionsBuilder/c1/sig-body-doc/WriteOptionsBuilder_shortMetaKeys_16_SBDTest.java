package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_shortMetaKeys_16_SBDTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // Create a new builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Enable short meta‑keys
        builder.shortMetaKeys(true);

        // Use reflection to obtain the internal Options object
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Verify that the shortMetaKeys flag inside Options is true
        Field shortMetaField = options.getClass().getDeclaredField("shortMetaKeys");
        shortMetaField.setAccessible(true);
        assertTrue("shortMetaKeys should be true after enabling", (Boolean) shortMetaField.get(options));

        // Disable short meta‑keys
        builder.shortMetaKeys(false);

        // Re‑read the flag to ensure it was updated
        assertFalse("shortMetaKeys should be false after disabling", (Boolean) shortMetaField.get(options));
    }
}
