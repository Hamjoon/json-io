package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_25_STest {

    @Test
    public void testSkipNullFields() {
        // Test that enabling skip‑null‑fields results in the flag being true in the built options
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder();
        builderTrue.skipNullFields(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("skipNullFields should be true when set to true", optionsTrue.isSkipNullFields());

        // Test that disabling skip‑null‑fields results in the flag being false in the built options
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder();
        builderFalse.skipNullFields(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("skipNullFields should be false when set to false", optionsFalse.isSkipNullFields());
    }
}
