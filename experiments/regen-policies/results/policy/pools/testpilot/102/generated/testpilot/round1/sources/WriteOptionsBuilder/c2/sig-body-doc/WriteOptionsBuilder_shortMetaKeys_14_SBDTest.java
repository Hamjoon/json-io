package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#shortMetaKeys(boolean)}.
 */
public class WriteOptionsBuilder_shortMetaKeys_14_SBDTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // Create a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify that the method returns the same builder (fluent API)
        WriteOptionsBuilder returned = builder.shortMetaKeys(true);
        assertSame("shortMetaKeys should return the same builder instance", builder, returned);

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", options);

        // Verify that the shortMetaKeys flag was set to true
        Field shortMetaKeysField = options.getClass().getDeclaredField("shortMetaKeys");
        shortMetaKeysField.setAccessible(true);
        boolean flag = (boolean) shortMetaKeysField.get(options);
        assertTrue("shortMetaKeys flag should be true after calling shortMetaKeys(true)", flag);

        // Change the flag to false and verify
        builder.shortMetaKeys(false);
        boolean flagAfter = (boolean) shortMetaKeysField.get(options);
        assertFalse("shortMetaKeys flag should be false after calling shortMetaKeys(false)", flagAfter);
    }
}
