package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_24_SDTest {

    @Test
    public void testSkipNullFields() {
        // Test that enabling skipNullFields results in the option being true
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder();
        builderTrue.skipNullFields(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("skipNullFields should be true when set to true", optionsTrue.isSkipNullFields());

        // Test that disabling skipNullFields results in the option being false
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder();
        builderFalse.skipNullFields(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("skipNullFields should be false when set to false", optionsFalse.isSkipNullFields());
    }
}
