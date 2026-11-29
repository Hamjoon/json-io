package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_shortMetaKeys_16_SDTest {

    @Test
    public void testShortMetaKeys() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        try {
            // The internal flag that stores the short‑meta‑key setting
            Field shortMetaField = WriteOptionsBuilder.class.getDeclaredField("shortMetaKeys");
            shortMetaField.setAccessible(true);

            // By default the flag should be false (long meta‑keys)
            assertFalse("Default shortMetaKeys should be false", (Boolean) shortMetaField.get(builder));

            // Enable short meta‑keys and verify the internal state changes
            builder.shortMetaKeys(true);
            assertTrue("shortMetaKeys should be true after enabling", (Boolean) shortMetaField.get(builder));

            // Disable short meta‑keys again and verify
            builder.shortMetaKeys(false);
            assertFalse("shortMetaKeys should be false after disabling", (Boolean) shortMetaField.get(builder));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on WriteOptionsBuilder failed: " + e);
        }
    }
}
