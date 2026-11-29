package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SDUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // true case
        WriteOptions optsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        // The WriteOptions API exposes the flag via isWriteLongsAsStrings()
        assertTrue("writeLongsAsStrings(true) should enable the flag", optsTrue.isWriteLongsAsStrings());

        // false case
        WriteOptions optsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        assertFalse("writeLongsAsStrings(false) should disable the flag", optsFalse.isWriteLongsAsStrings());
    }
}
