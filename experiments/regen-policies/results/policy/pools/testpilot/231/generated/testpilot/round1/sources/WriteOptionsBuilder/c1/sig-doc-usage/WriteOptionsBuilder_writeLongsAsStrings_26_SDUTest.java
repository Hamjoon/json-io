package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SDUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // When the flag is set to true, the built WriteOptions must reflect that.
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        assertTrue("writeLongsAsStrings should be true when set to true", optionsTrue.isWriteLongsAsStrings());

        // When the flag is set to false, the built WriteOptions must reflect that.
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        assertFalse("writeLongsAsStrings should be false when set to false", optionsFalse.isWriteLongsAsStrings());
    }
}
