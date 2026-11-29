package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // When the flag is set to true, the built WriteOptions should reflect that.
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        assertTrue("writeLongsAsStrings should be true when set to true", optionsTrue.isWriteLongsAsStrings());

        // When the flag is set to false, the built WriteOptions should reflect that.
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        assertFalse("writeLongsAsStrings should be false when set to false", optionsFalse.isWriteLongsAsStrings());
    }
}
