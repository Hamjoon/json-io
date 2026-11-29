package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // When the flag is set to true, the built WriteOptions must report true
        WriteOptions optsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        assertTrue("writeLongsAsStrings should be true when set to true", optsTrue.isWriteLongsAsStrings());

        // When the flag is set to false, the built WriteOptions must report false
        WriteOptions optsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        assertFalse("writeLongsAsStrings should be false when set to false", optsFalse.isWriteLongsAsStrings());
    }
}
