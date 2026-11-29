package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonWriter_write_10_SDUTest {

    @Test
    public void testWrite() {
        // Arrange: a simple primitive array – JsonWriter should serialize it to a JSON array.
        int[] numbers = new int[] { 1, 2, 3 };

        // Act: invoke the JsonWriter.write(Object) method.
        String json = JsonWriter.write(numbers);

        // Assert: the result must be the exact JSON representation of the array.
        assertEquals("[1,2,3]", json);
    }
}
