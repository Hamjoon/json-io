package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBDUTest {

    @Test
    public void testToJava() {
        // Arrange: a JsonReader with default configuration
        JsonReader reader = new JsonReader(new ReadOptions());

        // The target type we want the JSON value to be converted to
        Type targetType = Integer.class;

        // A JSON primitive (as a String) that can be converted to the target type
        Object jsonRoot = "123";

        // Act: invoke the method under test
        Object result = reader.toJava(targetType, jsonRoot);

        // Assert: the result should be an Integer with the expected value
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an Integer", result instanceof Integer);
        assertEquals("Converted value should match expected integer", 123, ((Integer) result).intValue());
    }
}
