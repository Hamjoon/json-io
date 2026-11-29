package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_getItems_5_SBTest {

    @Test
    public void testGetItems() throws Exception {
        // Arrange: create a JsonObject and inject a known items array via reflection
        JsonObject jsonObject = new JsonObject();

        Object[] expectedItems = new Object[] { "alpha", 42, null, new int[] {1, 2, 3} };

        // The field name in JsonObject that stores the items is "items"
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jsonObject, expectedItems);

        // Act: retrieve the items using the public getter
        Object[] actualItems = jsonObject.getItems();

        // Assert: the returned array should be the same instance and contain the same elements
        assertSame("getItems should return the exact array stored internally", expectedItems, actualItems);
        assertArrayEquals("Array contents should match the injected values", expectedItems, actualItems);
    }
}
