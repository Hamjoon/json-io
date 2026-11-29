package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#shortMetaKeys(boolean)}.
 */
public class WriteOptionsBuilder_shortMetaKeys_13_SBDTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Enable short meta‑keys and verify the internal state
        builder.shortMetaKeys(true);
        Object options = getPrivateField(builder, "options");
        boolean shortEnabled = (Boolean) getPrivateField(options, "shortMetaKeys");
        assertTrue("shortMetaKeys should be true after enabling it", shortEnabled);

        // Disable short meta‑keys and verify the change
        builder.shortMetaKeys(false);
        options = getPrivateField(builder, "options");
        boolean shortDisabled = (Boolean) getPrivateField(options, "shortMetaKeys");
        assertFalse("shortMetaKeys should be false after disabling it", shortDisabled);
    }

    /**
     * Utility to read a private field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
