package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#writeLongsAsStrings(boolean)}.
 */
public class WriteOptionsBuilder_writeLongsAsStrings_26_SBUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // true case
        WriteOptions optsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        // Use the public accessor rather than reflection
        assertTrue("writeLongsAsStrings should be true when set to true",
                optsTrue.isWriteLongsAsStrings());

        // false case
        WriteOptions optsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        assertFalse("writeLongsAsStrings should be false when set to false",
                optsFalse.isWriteLongsAsStrings());
    }
}
