package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.JsonWriter;
import com.cedarsoftware.util.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_46_SDTest {

    @Test
    public void testLongDateFormat() {
        // Arrange: a known date (milliseconds since epoch)
        java.util.Date date = new java.util.Date(123456789000L); // 123,456,789 seconds since epoch

        // Act: build WriteOptions with longDateFormat enabled and serialize the date
        WriteOptions options = new WriteOptionsBuilder()
                .longDateFormat()
                .build();

        String json = JsonWriter.objectToJson(date, options);

        // Assert: the JSON output should be the number of seconds since epoch (as a plain number string)
        long expectedSeconds = date.getTime() / 1000L;
        assertEquals(Long.toString(expectedSeconds), json);
    }
}
