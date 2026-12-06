package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_24_SBDTest {

    @Test
    public void testSkipNullFields() {
        // Verify the default value (should be false)
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = defaultBuilder.build();
        assertFalse("By default skipNullFields should be false", defaultOptions.isSkipNullFields());

        // Verify that enabling the flag works
        WriteOptionsBuilder trueBuilder = new WriteOptionsBuilder();
        WriteOptions trueOptions = trueBuilder.skipNullFields(true).build();
        assertTrue("skipNullFields should be true after calling skipNullFields(true)", trueOptions.isSkipNullFields());

        // Verify that disabling the flag works
        WriteOptionsBuilder falseBuilder = new WriteOptionsBuilder();
        WriteOptions falseOptions = falseBuilder.skipNullFields(false).build();
        assertFalse("skipNullFields should be false after calling skipNullFields(false)", falseOptions.isSkipNullFields());
    }
}
