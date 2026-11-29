package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SBDUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // When the flag is set to true the built WriteOptions must reflect it
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        assertTrue("writeLongsAsStrings should be true when enabled via builder",
                optionsTrue.writeLongsAsStrings());

        // When the flag is set to false the built WriteOptions must reflect it
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        assertFalse("writeLongsAsStrings should be false when disabled via builder",
                optionsFalse.writeLongsAsStrings());
    }
}
