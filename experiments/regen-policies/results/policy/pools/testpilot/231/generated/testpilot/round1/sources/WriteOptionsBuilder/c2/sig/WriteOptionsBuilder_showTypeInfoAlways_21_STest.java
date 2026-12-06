package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_21_STest {

    @Test
    public void testShowTypeInfoAlways() {
        // Build a WriteOptions instance with the showTypeInfoAlways flag enabled
        WriteOptions options = WriteOptionsBuilder.builder()
                                                  .showTypeInfoAlways()
                                                  .build();

        // The WriteOptions should now be configured to always include type information.
        // The enum value is WriteOptions.TypeInfo.ALWAYS (as defined in the library).
        assertEquals("TypeInfo should be set to ALWAYS when showTypeInfoAlways() is called",
                     WriteOptions.TypeInfo.ALWAYS,
                     options.getTypeInfo());
    }
}
