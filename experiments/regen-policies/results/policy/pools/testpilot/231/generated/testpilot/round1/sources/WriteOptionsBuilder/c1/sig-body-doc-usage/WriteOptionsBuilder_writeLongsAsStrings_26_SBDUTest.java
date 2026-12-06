package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SBDUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // Test that enabling the option results in a WriteOptions with writeLongsAsStrings == true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        assertNotNull("WriteOptions should not be null", optionsTrue);
        // The field is public in WriteOptions; if it were private we could use reflection.
        assertTrue("writeLongsAsStrings should be true when set to true", optionsTrue.writeLongsAsStrings);

        // Test that disabling the option results in a WriteOptions with writeLongsAsStrings == false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        assertNotNull("WriteOptions should not be null", optionsFalse);
        assertFalse("writeLongsAsStrings should be false when set to false", optionsFalse.writeLongsAsStrings);
    }
}
