package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    private final CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

    /**
     * Helper to create a JsonObject with the given items array.
     */
    private JsonObject jsonObjectWithItems(Object[] items) {
        JsonObject obj = new JsonObject();
        // The JsonObject API provides a setter for the items array.
        obj.setItems(items);
        return obj;
    }

    /**
     * When the JsonObject has a null items array, the factory should return null.
     */
    @Test
    public void testNewInstance_NullItems_ReturnsNull() {
        JsonObject obj = jsonObjectWithItems(null);
        char[] result = factory.newInstance(char[].class, obj, null);
        assertNull("Result should be null when JsonObject items are null", result);
    }

    /**
     * When the JsonObject items array is empty, the factory should return an empty char array.
     */
    @Test
    public void testNewInstance_EmptyItems_ReturnsEmptyArray() {
        JsonObject obj = jsonObjectWithItems(new Object[0]);
        char[] result = factory.newInstance(char[].class, obj, null);
        assertNotNull("Result should not be null for empty items", result);
        assertEquals("Result array length should be 0", 0, result.length);
    }

    /**
     * When the JsonObject contains a single String, the factory should convert it to a char[].
     */
    @Test
    public void testNewInstance_SingleString_ReturnsCharArray() {
        String source = "OpenAI";
        JsonObject obj = jsonObjectWithItems(new Object[]{source});
        char[] result = factory.newInstance(char[].class, obj, null);
        assertNotNull("Result should not be null for a single string", result);
        assertArrayEquals("Char array should match the characters of the source string",
                source.toCharArray(), result);
    }

    /**
     * When the JsonObject contains more than one element, the factory must throw JsonIoException.
     */
    @Test
    public void testNewInstance_MultipleItems_ThrowsException() {
        JsonObject obj = jsonObjectWithItems(new Object[]{"first", "second"});
        try {
            factory.newInstance(char[].class, obj, null);
            fail("Expected JsonIoException to be thrown for multiple items");
        } catch (JsonIoException ex) {
            // Verify that the message mentions the incorrect number of items (2)
            assertTrue("Exception message should contain the length of the items array",
                    ex.getMessage().contains("found 2"));
        }
    }

    /**
     * Verify that the factory reports the correct target type via the inherited getType() method.
     */
    @Test
    public void testGetType_ReturnsCharArrayClass() {
        assertEquals("Factory type should be char[].class",
                char[].class, factory.getType());
    }

    /**
     * Verify that the factory declares the produced objects as final (as per ArrayFactory implementation).
     */
    @Test
    public void testIsObjectFinal_ReturnsTrue() {
        assertTrue("ArrayFactory should report objects as final", factory.isObjectFinal());
    }
}
