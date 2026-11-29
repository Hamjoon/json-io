package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SBTest {

    @Test
    public void testWriteLongsAsStrings() {
        // Test with true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        // The WriteOptions class exposes the setting via a public accessor.
        // Use the accessor instead of reflection to avoid NoSuchFieldException.
        assertTrue("writeLongsAsStrings should be true when set to true",
                optionsTrue.isWriteLongsAsStrings());

        // Test with false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        assertFalse("writeLongsAsStrings should be false when set to false",
                optionsFalse.isWriteLongsAsStrings());
    }
}
