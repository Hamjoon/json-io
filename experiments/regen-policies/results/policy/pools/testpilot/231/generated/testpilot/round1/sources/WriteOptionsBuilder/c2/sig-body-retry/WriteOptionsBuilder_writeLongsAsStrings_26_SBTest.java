package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SBTest {

    @Test
    public void testWriteLongsAsStrings() {
        // Verify that enabling the flag works
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.writeLongsAsStrings(true);
        WriteOptions options = builder.build();
        assertTrue("writeLongsAsStrings should be true when set to true", options.isWriteLongsAsStrings());

        // Verify that disabling the flag works
        builder = new WriteOptionsBuilder();
        builder.writeLongsAsStrings(false);
        options = builder.build();
        assertFalse("writeLongsAsStrings should be false when set to false", options.isWriteLongsAsStrings());
    }
}
