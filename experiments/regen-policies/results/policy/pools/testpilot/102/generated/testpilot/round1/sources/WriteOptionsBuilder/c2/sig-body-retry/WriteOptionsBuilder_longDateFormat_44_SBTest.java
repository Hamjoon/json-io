package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_44_SBTest {

    @Test
    public void testLongDateFormat() {
        // Arrange – create a Date instance with a known epoch value
        Date date = new Date(1_234_567_890L);

        // Act – build WriteOptions with the long‑date format enabled
        WriteOptions options = new WriteOptionsBuilder()
                                   .longDateFormat()
                                   .build();

        // Serialize the Date using the options
        String json = JsonWriter.objectToJson(date, options);

        // Assert – the JSON output must be the numeric epoch value (no quotes)
        assertEquals("Date should be written as its long epoch value",
                     String.valueOf(date.getTime()), json);
    }
}
