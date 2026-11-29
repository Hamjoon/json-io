package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_24_STest {

    @Test
    public void testWriteLongsAsStrings() {
        // Default value (should be false)
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = defaultBuilder.build();
        assertFalse("Default writeLongsAsStrings should be false", defaultOptions.isWriteLongsAsStrings());

        // Explicitly enable the option
        WriteOptionsBuilder trueBuilder = new WriteOptionsBuilder().writeLongsAsStrings(true);
        WriteOptions trueOptions = trueBuilder.build();
        assertTrue("writeLongsAsStrings should be true when enabled", trueOptions.isWriteLongsAsStrings());

        // Explicitly disable the option
        WriteOptionsBuilder falseBuilder = new WriteOptionsBuilder().writeLongsAsStrings(false);
        WriteOptions falseOptions = falseBuilder.build();
        assertFalse("writeLongsAsStrings should be false when disabled", falseOptions.isWriteLongsAsStrings());
    }
}
