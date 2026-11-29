package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SDTest {

    /**
     * Retrieves the value of the {@code writeLongsAsStrings} flag from a {@link WriteOptionsBuilder}
     * instance.  The flag may be stored directly in the builder (older versions) or inside the
     * internal {@code WriteOptions} object (newer versions).  This helper abstracts away the
     * reflection details so the test remains valid across library versions.
     *
     * @param builder the builder to inspect
     * @return the current value of the {@code writeLongsAsStrings} flag
     * @throws Exception if reflection fails
     */
    private static boolean getWriteLongsAsStringsFlag(WriteOptionsBuilder builder) throws Exception {
        // First try the direct field (older versions of json‑io)
        try {
            Field direct = WriteOptionsBuilder.class.getDeclaredField("writeLongsAsStrings");
            direct.setAccessible(true);
            return (Boolean) direct.get(builder);
        } catch (NoSuchFieldException ignored) {
            // Field not present – fall back to the nested WriteOptions instance (newer versions)
        }

        // Locate the internal WriteOptions instance (commonly named "options")
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Now read the flag from the WriteOptions class
        Field flagField = writeOptions.getClass().getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);
        return (Boolean) flagField.get(writeOptions);
    }

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // --- enable the option -------------------------------------------------
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptionsBuilder returnedTrue = builderTrue.writeLongsAsStrings(true);

        // The method should return the same builder instance (fluent API)
        assertSame("writeLongsAsStrings should return the same builder instance",
                builderTrue, returnedTrue);

        // Verify the internal flag is set to true
        assertTrue("writeLongsAsStrings flag should be true after enabling",
                getWriteLongsAsStringsFlag(builderTrue));

        // --- disable the option ------------------------------------------------
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptionsBuilder returnedFalse = builderFalse.writeLongsAsStrings(false);
        assertSame("writeLongsAsStrings should return the same builder instance",
                builderFalse, returnedFalse);

        // Verify the internal flag is set to false
        assertFalse("writeLongsAsStrings flag should be false after disabling",
                getWriteLongsAsStringsFlag(builderFalse));
    }
}
