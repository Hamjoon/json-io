package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonObject_getItems_5_SBTest {

    @Test
    public void testGetItems() throws Exception {
        // Arrange: create a JsonObject and set its internal items array via reflection
        JsonObject jsonObject = new JsonObject();
        Object[] expected = new Object[] {"alpha", 123, Boolean.TRUE, null};

        // The 'items' field in JsonObject is private, so we need reflection to set it.
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jsonObject, expected);

        // Act: retrieve the items via the public getter
        Object[] actual = jsonObject.getItems();

        // Assert: the returned array should be the same instance and contain the same elements
        assertSame("getItems should return the exact array instance stored in the object", expected, actual);
        assertArrayEquals("The contents of the returned array should match the expected values", expected, actual);
    }
}
