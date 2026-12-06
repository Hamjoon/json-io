package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code shortMetaKeys(boolean)} method of {@link WriteOptionsBuilder}.
 * The method should set the internal {@code shortMetaKeys} flag on the builder's
 * {@code WriteOptions} instance.
 */
public class WriteOptionsBuilder_shortMetaKeys_16_SBTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // Test with true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.shortMetaKeys(true);

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsTrue = optionsField.get(builderTrue);

        // Verify that the 'shortMetaKeys' flag inside the options object is true
        Field shortMetaField = optionsTrue.getClass().getDeclaredField("shortMetaKeys");
        shortMetaField.setAccessible(true);
        boolean shortMetaValueTrue = (boolean) shortMetaField.get(optionsTrue);
        assertTrue("shortMetaKeys should be true after calling shortMetaKeys(true)", shortMetaValueTrue);

        // Test with false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.shortMetaKeys(false);

        Object optionsFalse = optionsField.get(builderFalse);
        boolean shortMetaValueFalse = (boolean) shortMetaField.get(optionsFalse);
        assertFalse("shortMetaKeys should be false after calling shortMetaKeys(false)", shortMetaValueFalse);
    }
}
