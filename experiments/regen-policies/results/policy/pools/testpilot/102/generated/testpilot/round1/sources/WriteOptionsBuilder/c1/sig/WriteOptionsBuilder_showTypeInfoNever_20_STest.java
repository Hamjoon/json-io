package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_20_STest {

    @Test
    public void testShowTypeInfoNever() {
        // Build a WriteOptions instance with type‑info explicitly disabled
        WriteOptions options = WriteOptionsBuilder.builder()
                                                  .showTypeInfoNever()
                                                  .build();

        // The WriteOptions should report that type information is never shown
        assertEquals("TypeInfo should be set to NEVER when showTypeInfoNever() is used",
                     WriteOptions.TypeInfo.NEVER,
                     options.getTypeInfo());
    }
}
