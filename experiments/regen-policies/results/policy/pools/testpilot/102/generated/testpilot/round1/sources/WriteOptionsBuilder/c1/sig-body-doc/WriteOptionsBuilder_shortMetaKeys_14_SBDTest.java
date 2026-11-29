package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#shortMetaKeys(boolean)}.
 */
public class WriteOptionsBuilder_shortMetaKeys_14_SBDTest {

    /**
     * Verifies that the {@code shortMetaKeys} flag is correctly stored in the internal
     * {@code WriteOptions} instance when the builder method is invoked.
     */
    @Test
    public void testShortMetaKeys() throws Exception {
        // Create a fresh builder instance.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ---- Test with shortMetaKeys = true ----
        builder.shortMetaKeys(true);
        // Access the private 'options' field inside the builder.
        Object optionsObj = getPrivateField(builder, "options");
        // Verify that the internal flag is true.
        boolean flagTrue = (boolean) getPrivateField(optionsObj, "shortMetaKeys");
        assertTrue("shortMetaKeys should be true after calling shortMetaKeys(true)", flagTrue);

        // ---- Test with shortMetaKeys = false ----
        builder.shortMetaKeys(false);
        // Re‑use the same internal options object (the builder does not replace it).
        boolean flagFalse = (boolean) getPrivateField(optionsObj, "shortMetaKeys");
        assertFalse("shortMetaKeys should be false after calling shortMetaKeys(false)", flagFalse);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
