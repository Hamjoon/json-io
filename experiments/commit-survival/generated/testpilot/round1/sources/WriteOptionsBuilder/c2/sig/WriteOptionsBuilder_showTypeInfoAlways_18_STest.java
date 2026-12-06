package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_18_STest {

    @Test
    public void testShowTypeInfoAlways() {
        // Build a default options instance and verify that the default type‑info setting is NOT ALWAYS.
        WriteOptions defaultOptions = WriteOptionsBuilder.builder()
                .build();
        assertNotEquals(WriteOptions.TypeInfo.ALWAYS, defaultOptions.getTypeInfo());

        // Build an options instance with showTypeInfoAlways() and verify the setting.
        WriteOptions alwaysOptions = WriteOptionsBuilder.builder()
                .showTypeInfoAlways()
                .build();

        assertEquals(WriteOptions.TypeInfo.ALWAYS, alwaysOptions.getTypeInfo());
    }
}
