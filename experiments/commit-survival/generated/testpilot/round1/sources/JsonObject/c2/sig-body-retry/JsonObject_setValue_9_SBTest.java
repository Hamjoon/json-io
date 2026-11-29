package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setValue_9_SBTest {

    @Test
    public void testSetValue() {
        // Arrange: create a JsonObject
        JsonObject json = new JsonObject();

        // Act: set a first value
        String first = "firstValue";
        json.setValue(first);

        // Assert: the stored value matches the first value set
        assertEquals("The stored value should match the first value set", first, json.getValue());

        // Act: set a second value, overwriting the first
        Integer second = 42;
        json.setValue(second);

        // Assert: the stored value is now the second value
        assertEquals("The stored value should be overwritten by the second value", second, json.getValue());
    }
}
