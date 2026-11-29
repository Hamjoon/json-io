package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_24_SBDTest {

    @Test
    public void testSkipNullFields() {
        // Verify that enabling skipNullFields results in the option being true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.skipNullFields(true).build();
        assertTrue("skipNullFields should be true when set to true", optionsTrue.isSkipNullFields());

        // Verify that disabling skipNullFields results in the option being false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.skipNullFields(false).build();
        assertFalse("skipNullFields should be false when set to false", optionsFalse.isSkipNullFields());
    }
}
