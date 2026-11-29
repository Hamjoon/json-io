package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_16_SBTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable short meta‑keys
        builder.shortMetaKeys(true);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("Options object should not be null after builder creation", options);

        // Reach the private 'shortMetaKeys' flag inside the options object
        Field shortMetaField = options.getClass().getDeclaredField("shortMetaKeys");
        shortMetaField.setAccessible(true);
        boolean enabled = (boolean) shortMetaField.get(options);
        assertTrue("shortMetaKeys should be true after calling shortMetaKeys(true)", enabled);

        // Act again: disable short meta‑keys
        builder.shortMetaKeys(false);
        boolean disabled = (boolean) shortMetaField.get(options);
        assertFalse("shortMetaKeys should be false after calling shortMetaKeys(false)", disabled);
    }
}
