package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link JsonObject#getJsonArray()}.
 */
public class JsonObject_getJsonArray_6_STest {

    @Test
    public void testGetJsonArray() {
        // Arrange – create a sample array and construct a JsonObject with it.
        Object[] expected = new Object[] { "alpha", 42, Boolean.FALSE };
        JsonObject jsonObject = new JsonObject(expected);   // JsonObject has a constructor that accepts an array

        // Act – retrieve the array via the public getter.
        Object[] actual = jsonObject.getJsonArray();

        // Assert – the returned array should be the same instance and contain the same elements.
        assertSame("The returned array should be the same instance that was set", expected, actual);
        assertArrayEquals("The returned array should contain the expected elements", expected, actual);
    }
}
