package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SBDTest {

    @Test
    public void testWriteLongsAsStrings() {
        // Create a fresh builder – the default for writeLongsAsStrings should be false
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = builder.build();
        assertFalse("Default writeLongsAsStrings should be false", defaultOptions.isWriteLongsAsStrings());

        // Enable writing longs as strings and verify the option is set
        builder.writeLongsAsStrings(true);
        WriteOptions trueOptions = builder.build();
        assertTrue("writeLongsAsStrings should be true after enabling it", trueOptions.isWriteLongsAsStrings());

        // Disable again and verify the option is cleared
        builder.writeLongsAsStrings(false);
        WriteOptions falseOptions = builder.build();
        assertFalse("writeLongsAsStrings should be false after disabling it", falseOptions.isWriteLongsAsStrings());
    }
}
