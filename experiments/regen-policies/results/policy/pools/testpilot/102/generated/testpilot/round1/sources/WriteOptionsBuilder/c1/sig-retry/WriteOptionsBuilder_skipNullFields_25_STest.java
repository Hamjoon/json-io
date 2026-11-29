package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_25_STest {

    @Test
    public void testSkipNullFields() {
        // Test that enabling skip‑null‑fields results in the flag being true in the built options
        WriteOptions optionsTrue = WriteOptions.builder()
                .skipNullFields(true)
                .build();
        assertTrue("skipNullFields should be true when set to true", optionsTrue.isSkipNullFields());

        // Test that disabling skip‑null‑fields results in the flag being false in the built options
        WriteOptions optionsFalse = WriteOptions.builder()
                .skipNullFields(false)
                .build();
        assertFalse("skipNullFields should be false when set to false", optionsFalse.isSkipNullFields());
    }
}
