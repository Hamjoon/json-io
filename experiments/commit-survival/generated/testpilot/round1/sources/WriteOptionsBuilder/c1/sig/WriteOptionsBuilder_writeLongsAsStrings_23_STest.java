package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_STest {

    @Test
    public void testWriteLongsAsStrings() {
        // Test that enabling the flag results in a WriteOptions with the flag set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeLongsAsStrings(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("writeLongsAsStrings should be true when set to true", optionsTrue.isWriteLongsAsStrings());

        // Test that disabling the flag results in a WriteOptions with the flag set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeLongsAsStrings(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("writeLongsAsStrings should be false when set to false", optionsFalse.isWriteLongsAsStrings());
    }
}
