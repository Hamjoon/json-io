package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateTimeFormat_42_STest {

    @Test
    public void testIsoDateTimeFormat() {
        // Arrange – create a fresh builder and enable ISO‑date‑time formatting
        WriteOptions options = new WriteOptionsBuilder()
                                    .isoDateTimeFormat()
                                    .build();

        // Assert – the public accessor should report that ISO‑date‑time formatting is enabled
        assertTrue("isoDateTimeFormat should be enabled after calling isoDateTimeFormat()",
                   options.isIsoDateTimeFormat());
    }
}
