package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getJavaType_11_STest {

    @Test
    public void testGetJavaType() {
        // Arrange: create a JsonValue with a known Java type (String.class)
        JsonValue jsonValue = new JsonValue("sample text", String.class);

        // Act: retrieve the Java type from the JsonValue
        Class<?> javaType = jsonValue.getJavaType();

        // Assert: the returned type should be exactly the one supplied at construction
        assertEquals("The Java type returned by getJavaType() should match the constructor argument",
                     String.class, javaType);
    }
}
