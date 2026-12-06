package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    private final CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

    /**
     * Helper that creates a JsonObject with the supplied items array.
     */
    private JsonObject jsonObjectWithItems(Object[] items) {
        JsonObject obj = new JsonObject();
        // The JsonObject API provides setItems(Object[]) to store the raw JSON array content.
        obj.setItems(items);
        return obj;
    }

    @Test
    public void testNewInstance_WithNullItems_ReturnsNull() {
        JsonObject json = jsonObjectWithItems(null);
        // Resolver is not used by the implementation, so we can safely pass null.
        char[] result = factory.newInstance(char[].class, json, null);
        assertNull("Result should be null when JsonObject items are null", result);
    }

    @Test
    public void testNewInstance_WithEmptyArray_ReturnsEmptyCharArray() {
        JsonObject json = jsonObjectWithItems(new Object[0]);
        char[] result = factory.newInstance(char[].class, json, null);
        assertNotNull("Result should not be null for empty items array", result);
        assertEquals("Resulting char array should have length 0", 0, result.length);
    }

    @Test
    public void testNewInstance_WithSingleString_ReturnsCharArrayFromString() {
        String source = "Hello, world!";
        JsonObject json = jsonObjectWithItems(new Object[]{source});

        char[] result = factory.newInstance(char[].class, json, null);
        assertNotNull("Result should not be null for a single string item", result);
        assertArrayEquals("Char array should match the characters of the source string",
                source.toCharArray(), result);
    }

    @Test
    public void testNewInstance_WithMultipleItems_ThrowsJsonIoException() {
        JsonObject json = jsonObjectWithItems(new Object[]{"a", "b", "c"});

        try {
            factory.newInstance(char[].class, json, null);
            fail("Expected JsonIoException due to multiple items in the array");
        } catch (JsonIoException ex) {
            // Verify that the message contains the expected fragment.
            String expectedFragment = "char[] should only have one String in the [], found 3";
            assertTrue("Exception message should contain the expected fragment",
                    ex.getMessage().contains(expectedFragment));
        }
    }

    @Test
    public void testNewInstance_WithSingleNonStringItem_ThrowsClassCastException() {
        // The factory casts the first item to String without checking. Supplying a non‑String
        // should produce a ClassCastException wrapped in a JsonIoException (or directly).
        JsonObject json = jsonObjectWithItems(new Object[]{123});

        try {
            factory.newInstance(char[].class, json, null);
            fail("Expected ClassCastException when the single item is not a String");
        } catch (ClassCastException ex) {
            // Expected path – the cast (String) items[0] fails.
        }
    }
}
