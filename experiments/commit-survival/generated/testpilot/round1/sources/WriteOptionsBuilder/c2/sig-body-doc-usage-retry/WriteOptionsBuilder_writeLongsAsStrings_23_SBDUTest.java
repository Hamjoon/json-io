package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SBDUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // true case
        WriteOptions trueOpts = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        // The WriteOptions class exposes the flag via a getter.
        assertTrue("writeLongsAsStrings should be true when set to true", trueOpts.isWriteLongsAsStrings());

        // false case
        WriteOptions falseOpts = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        assertFalse("writeLongsAsStrings should be false when set to false", falseOpts.isWriteLongsAsStrings());
    }
}
