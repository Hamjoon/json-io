package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SDUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // Build WriteOptions with writeLongsAsStrings set to true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        // Build WriteOptions with writeLongsAsStrings set to false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        // Verify that the flag reflects the value supplied to the builder
        assertTrue("writeLongsAsStrings should be true when set to true", optionsTrue.isWriteLongsAsStrings());
        assertFalse("writeLongsAsStrings should be false when set to false", optionsFalse.isWriteLongsAsStrings());
    }
}
