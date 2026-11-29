package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBUTest {

    @Test
    public void testToJava() {
        // Arrange: create a JsonReader instance (uses default ReadOptions)
        JsonReader reader = new JsonReader();

        // Act: invoke toJava with a null root object
        Object result = reader.toJava(String.class, null);

        // Assert: the method should return null when the root argument is null
        assertNull("toJava should return null when the root argument is null", result);
    }
}
