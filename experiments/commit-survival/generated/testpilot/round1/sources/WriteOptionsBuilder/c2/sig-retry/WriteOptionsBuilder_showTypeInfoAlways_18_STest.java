package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_18_STest {

    @Test
    public void testShowTypeInfoAlways() {
        // Build a default options instance and verify that the default type‑info setting is NOT ALWAYS.
        WriteOptions defaultOptions = new WriteOptionsBuilder()
                .build();
        assertNotEquals(WriteOptionsBuilder.TypeInfo.ALWAYS, defaultOptions.getTypeInfo());

        // Build an options instance with showTypeInfoAlways() and verify the setting.
        WriteOptions alwaysOptions = new WriteOptionsBuilder()
                .showTypeInfoAlways()
                .build();

        assertEquals(WriteOptionsBuilder.TypeInfo.ALWAYS, alwaysOptions.getTypeInfo());
    }
}
