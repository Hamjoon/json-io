package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBTest {

    @Test
    public void testToJava_NullRoot_ReturnsNull() {
        // Arrange: create a JsonReader instance (using the default factory method)
        JsonReader reader = JsonReader.jsonReader();

        // Act: invoke toJava with a non‑null target type but a null root object
        Object result = reader.toJava(String.class, null);

        // Assert: the method should return null for a null root, regardless of the target type
        assertNull("toJava should return null when the root argument is null", result);
    }
}
