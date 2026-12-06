package com.cedarsoftware.io;

import org.junit.Test;
import java.io.StringWriter;
import static org.junit.Assert.*;

public class JsonWriter_write_10_SDUTest {

    @Test
    public void testWrite() {
        // Arrange: a simple primitive array – JsonWriter should serialize it to a JSON array.
        int[] numbers = new int[] { 1, 2, 3 };

        // Act: use JsonWriter to write the array into a StringWriter.
        StringWriter sw = new StringWriter();
        JsonWriter.write(numbers, sw);          // JsonWriter.write is an instance method that writes to a Writer
        String json = sw.toString();           // retrieve the generated JSON text

        // Assert: the result must be the exact JSON representation of the array.
        assertEquals("[1,2,3]", json);
    }
}
