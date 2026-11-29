package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SBUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // true case
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        // Use the public accessor rather than reflection
        assertTrue("writeLongsAsStrings should be true when set to true",
                optionsTrue.isWriteLongsAsStrings());

        // false case
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        assertFalse("writeLongsAsStrings should be false when set to false",
                optionsFalse.isWriteLongsAsStrings());
    }
}
