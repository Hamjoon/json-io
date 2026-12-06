package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SBUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // 1. Verify the default value (should be false)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("Default writeLongsAsStrings should be false",
                defaultOptions.isWriteLongsAsStrings());

        // 2. Verify that enabling the flag works
        WriteOptions enabledOptions = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        assertTrue("writeLongsAsStrings should be true when set to true",
                enabledOptions.isWriteLongsAsStrings());

        // 3. Verify that explicitly disabling the flag works
        WriteOptions disabledOptions = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        assertFalse("writeLongsAsStrings should be false when set to false",
                disabledOptions.isWriteLongsAsStrings());
    }
}
