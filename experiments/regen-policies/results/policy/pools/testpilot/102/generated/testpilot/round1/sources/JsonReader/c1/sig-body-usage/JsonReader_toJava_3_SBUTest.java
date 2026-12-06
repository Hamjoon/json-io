package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBUTest {

    @Test
    public void testToJava() {
        // Arrange – create a JsonReader with default read options
        ReadOptions options = new ReadOptionsBuilder().build();
        JsonReader reader = new JsonReader(options);

        // Act – ask the reader to convert a JSON primitive (String) to an Integer
        Object result = reader.toJava(Integer.class, "123");

        // Assert – the conversion should succeed and produce an Integer with the expected value
        assertTrue("Result should be an Integer", result instanceof Integer);
        assertEquals("Converted value should be 123", 123, ((Integer) result).intValue());
    }
}
