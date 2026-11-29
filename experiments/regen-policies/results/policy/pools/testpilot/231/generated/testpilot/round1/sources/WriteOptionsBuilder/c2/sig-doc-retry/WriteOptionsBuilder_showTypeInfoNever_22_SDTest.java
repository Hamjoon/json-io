package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_22_SDTest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange: obtain a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: configure the builder to never show type information
        builder.showTypeInfoNever();
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must have type‑info disabled
        // (the public API exposes this via isShowTypeInfo())
        assertFalse(options.isShowTypeInfo());
    }
}
