package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateTimeFormat_42_STest {

    @Test
    public void testIsoDateTimeFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable ISO‑date‑time formatting and build the options object
        builder.isoDateTimeFormat();
        WriteOptions options = builder.build();

        // Assert – the internal flag that controls ISO date‑time formatting must be true.
        // The flag is private, so we reach in via reflection.
        Field isoFlag = options.getClass().getDeclaredField("isoDateTimeFormat");
        isoFlag.setAccessible(true);
        boolean isoEnabled = (boolean) isoFlag.get(options);

        assertTrue("isoDateTimeFormat should be enabled after calling isoDateTimeFormat()", isoEnabled);
    }
}
