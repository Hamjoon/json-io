package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#getJsonArray()}.
 */
public class JsonObject_getJsonArray_6_STest {

    @Test
    public void testGetJsonArray() throws Exception {
        // Arrange – create a sample array and inject it into a JsonObject instance.
        Object[] expected = new Object[] { "alpha", 42, Boolean.FALSE };
        JsonObject jsonObject = new JsonObject();

        // JsonObject stores the array in a private field named "jsonArray".
        // Use reflection to set that field so we can exercise the getter.
        Field jsonArrayField = JsonObject.class.getDeclaredField("jsonArray");
        jsonArrayField.setAccessible(true);
        jsonArrayField.set(jsonObject, expected);

        // Act – retrieve the array via the public getter.
        Object[] actual = jsonObject.getJsonArray();

        // Assert – the returned array should be the same instance and contain the same elements.
        assertSame("The returned array should be the same instance that was set", expected, actual);
        assertArrayEquals("The returned array should contain the expected elements", expected, actual);
    }
}
