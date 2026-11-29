package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SBDUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // Test that enabling the flag results in a WriteOptions with writeLongsAsStrings == true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.writeLongsAsStrings(true).build();
        assertTrue("writeLongsAsStrings should be true when set to true", optionsTrue.isWriteLongsAsStrings());

        // Test that disabling the flag results in a WriteOptions with writeLongsAsStrings == false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.writeLongsAsStrings(false).build();
        assertFalse("writeLongsAsStrings should be false when set to false", optionsFalse.isWriteLongsAsStrings());
    }
}
