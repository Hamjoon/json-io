package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#setJsonArray(Object[])}.
 */
public class JsonObject_setJsonArray_7_SBTest {

    @Test
    public void testSetJsonArray() {
        // Arrange – create a JsonObject and two different arrays
        JsonObject jsonObject = new JsonObject();
        Object[] firstArray = new Object[] {"alpha", 42, true};
        Object[] secondArray = new Object[] {"beta", 99, false};

        // Act – set the first array
        jsonObject.setJsonArray(firstArray);

        // Assert – the internal map contains the array under the key defined by JsonObject.ITEMS
        String itemsKey = retrieveItemsKey();
        assertTrue("JsonObject should contain the items key after first setJsonArray", jsonObject.containsKey(itemsKey));
        assertArrayEquals("The stored array should be exactly the one supplied first", firstArray,
                (Object[]) jsonObject.get(itemsKey));

        // Act – set a second array, which should replace the previous value
        jsonObject.setJsonArray(secondArray);

        // Assert – the key is still present and now maps to the second array
        assertTrue("JsonObject should still contain the items key after second setJsonArray", jsonObject.containsKey(itemsKey));
        assertArrayEquals("The stored array should be replaced by the second array", secondArray,
                (Object[]) jsonObject.get(itemsKey));
    }

    /**
     * Retrieves the value of the private static field {@code ITEMS} from {@link JsonObject}.
     * The field holds the map key used by {@code setJsonArray}.
     *
     * @return the key string used for the JSON array items
     */
    private static String retrieveItemsKey() {
        try {
            Field itemsField = JsonObject.class.getDeclaredField("ITEMS");
            itemsField.setAccessible(true);
            return (String) itemsField.get(null);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access JsonObject.ITEMS field: " + e);
            return null; // unreachable
        }
    }
}
