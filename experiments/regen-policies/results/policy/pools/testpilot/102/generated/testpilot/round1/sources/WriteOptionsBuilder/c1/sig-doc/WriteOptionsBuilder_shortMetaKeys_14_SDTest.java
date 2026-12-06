package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_14_SDTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // Obtain a fresh builder instance
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // By default the short‑meta‑keys flag should be false (the library defaults to long keys)
        assertFalse("Default shortMetaKeys should be false", getShortMetaKeysFlag(builder));

        // Enable short meta‑keys and verify the internal flag changes
        builder.shortMetaKeys(true);
        assertTrue("shortMetaKeys(true) should set the flag to true", getShortMetaKeysFlag(builder));

        // Disable short meta‑keys again and verify
        builder.shortMetaKeys(false);
        assertFalse("shortMetaKeys(false) should set the flag back to false", getShortMetaKeysFlag(builder));
    }

    /**
     * Uses reflection to read the private {@code shortMetaKeys} field from {@link WriteOptionsBuilder}.
     *
     * @param builder the builder instance to inspect
     * @return the current value of the shortMetaKeys flag
     * @throws Exception if the field cannot be accessed
     */
    private static boolean getShortMetaKeysFlag(WriteOptionsBuilder builder) throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("shortMetaKeys");
        field.setAccessible(true);
        return (boolean) field.get(builder);
    }
}
