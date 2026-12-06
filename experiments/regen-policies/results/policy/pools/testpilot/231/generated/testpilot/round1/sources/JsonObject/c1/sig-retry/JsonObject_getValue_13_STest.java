package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getValue_13_STest {

    @Test
    public void testGetValue() {
        // Arrange: create a JsonObject and set a known value
        String expected = "sample string value";
        JsonObject jsonObject = new JsonObject();
        jsonObject.setValue(expected);   // JsonObject has a no‑arg constructor; use setValue to store the value

        // Act: retrieve the value via getValue()
        Object actual = jsonObject.getValue();

        // Assert: the returned value should be the same instance and equal to the original
        assertSame(
                "getValue() should return the exact same instance that was supplied to setValue",
                expected,
                actual);
        assertEquals(
                "The value returned by getValue() should be equal to the original value",
                expected,
                actual);
    }
}
