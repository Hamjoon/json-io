package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_24_STest {

    @Test
    public void testSkipNullFields() {
        // Test that the flag is honoured when set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.skipNullFields(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("skipNullFields should be true when set to true", optionsTrue.isSkipNullFields());

        // Test that the flag is honoured when set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.skipNullFields(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("skipNullFields should be false when set to false", optionsFalse.isSkipNullFields());
    }
}
