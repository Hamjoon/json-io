package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SDTest {

    @Test
    public void testWriteLongsAsStrings() {
        // Test that enabling the flag results in the option being true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.writeLongsAsStrings(true).build();
        assertTrue("writeLongsAsStrings(true) should set the option to true", optionsTrue.isWriteLongsAsStrings());

        // Test that disabling the flag results in the option being false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.writeLongsAsStrings(false).build();
        assertFalse("writeLongsAsStrings(false) should set the option to false", optionsFalse.isWriteLongsAsStrings());
    }
}
