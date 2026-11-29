package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_isoDateFormat_45_STest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable ISO‑8601 date formatting
        builder.isoDateFormat();

        // Build the WriteOptions instance that actually holds the configuration
        WriteOptions options = builder.build();

        // Assert – the internal date format field is set to an ISO‑8601 pattern
        Field dateFormatField = WriteOptions.class.getDeclaredField("dateFormat");
        dateFormatField.setAccessible(true);
        Object value = dateFormatField.get(options);

        assertNotNull("dateFormat should not be null after isoDateFormat()", value);
        assertThat("dateFormat should contain an ISO‑8601 pattern",
                value.toString(),
                both(containsString("yyyy-MM-dd"))
                        .and(containsString("HH"))
                        .and(containsString("mm"))
                        .and(containsString("ss")));
    }
}
