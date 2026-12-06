package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SDTest {

    @Test
    public void testWriteLongsAsStrings() {
        // Verify the default behaviour (should be false)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("Default writeLongsAsStrings should be false", defaultOptions.isWriteLongsAsStrings());

        // Enable writing longs as strings and verify the flag is set
        WriteOptions enabledOptions = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        assertTrue("writeLongsAsStrings(true) should enable the flag", enabledOptions.isWriteLongsAsStrings());

        // Explicitly disable writing longs as strings and verify the flag is cleared
        WriteOptions disabledOptions = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        assertFalse("writeLongsAsStrings(false) should disable the flag", disabledOptions.isWriteLongsAsStrings());
    }
}
