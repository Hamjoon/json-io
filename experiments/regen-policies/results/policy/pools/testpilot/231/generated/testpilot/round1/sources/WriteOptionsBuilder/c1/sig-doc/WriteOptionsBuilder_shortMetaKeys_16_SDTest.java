package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#shortMetaKeys(boolean)}.
 */
public class WriteOptionsBuilder_shortMetaKeys_16_SDTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // ----- shortMetaKeys(true) -----
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder();
        builderTrue.shortMetaKeys(true);
        Object optionsTrue = builderTrue.build();               // the WriteOptions instance
        boolean flagTrue = readShortMetaKeys(optionsTrue);
        assertTrue("shortMetaKeys(true) should result in true flag", flagTrue);

        // ----- shortMetaKeys(false) -----
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder();
        builderFalse.shortMetaKeys(false);
        Object optionsFalse = builderFalse.build();              // the WriteOptions instance
        boolean flagFalse = readShortMetaKeys(optionsFalse);
        assertFalse("shortMetaKeys(false) should result in false flag", flagFalse);
    }

    /**
     * Uses reflection to read the private {@code shortMetaKeys} field from the
     * WriteOptions instance produced by the builder.
     */
    private static boolean readShortMetaKeys(Object writeOptions) throws Exception {
        Field f = writeOptions.getClass().getDeclaredField("shortMetaKeys");
        f.setAccessible(true);
        return (Boolean) f.get(writeOptions);
    }
}
