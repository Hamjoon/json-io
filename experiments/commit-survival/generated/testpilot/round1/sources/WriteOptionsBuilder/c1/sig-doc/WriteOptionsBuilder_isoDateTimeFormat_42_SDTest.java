package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateTimeFormat_42_SDTest {

    @Test
    public void testIsoDateTimeFormat() {
        // Build options with the ISO date‑time format applied
        WriteOptions options = new WriteOptionsBuilder()
                                   .isoDateTimeFormat()
                                   .build();

        // Verify that the options object is not null
        assertNotNull("WriteOptions should not be null", options);

        // Verify that the ISO date‑time pattern has been set correctly
        assertEquals("yyyy-MM-dd'T'HH:mm:ss",
                     options.getDateTimeFormat());
    }
}
