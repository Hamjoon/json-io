package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SBDTest {

    @Test
    public void testWriteLongsAsStrings() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Enable writing longs as strings and verify the option is set
        builder.writeLongsAsStrings(true);
        WriteOptions optsTrue = builder.build();
        assertTrue("writeLongsAsStrings should be true after enabling it",
                optsTrue.isWriteLongsAsStrings());

        // Disable writing longs as strings and verify the option is cleared
        builder.writeLongsAsStrings(false);
        WriteOptions optsFalse = builder.build();
        assertFalse("writeLongsAsStrings should be false after disabling it",
                optsFalse.isWriteLongsAsStrings());
    }
}
