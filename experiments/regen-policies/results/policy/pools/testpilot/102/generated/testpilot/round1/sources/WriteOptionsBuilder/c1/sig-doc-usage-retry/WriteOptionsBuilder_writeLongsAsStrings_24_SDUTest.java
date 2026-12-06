package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SDUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // Build options with writeLongsAsStrings set to true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        // Verify the flag is true via the public accessor
        assertTrue("writeLongsAsStrings should be true when set to true",
                optionsTrue.isWriteLongsAsStrings());

        // Build options with writeLongsAsStrings set to false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        // Verify the flag is false via the public accessor
        assertFalse("writeLongsAsStrings should be false when set to false",
                optionsFalse.isWriteLongsAsStrings());
    }
}
