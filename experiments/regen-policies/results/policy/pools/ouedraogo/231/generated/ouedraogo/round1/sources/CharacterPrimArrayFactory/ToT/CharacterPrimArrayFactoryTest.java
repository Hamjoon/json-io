package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharacterPrimArrayFactoryTest {

    /**
     * Helper to create a factory instance.
     */
    private CharacterPrimArrayFactory createFactory() {
        return new CharacterPrimArrayFactory();
    }

    /**
     * The {@link ArrayFactory#getType()} method should report the primitive array class
     * that this factory creates (char[]).
     */
    @Test
    public void constructorShouldReportCorrectType() {
        CharacterPrimArrayFactory factory = createFactory();
        assertEquals("Factory must report char[].class as its type",
                char[].class, factory.getType());
    }

    /**
     * When the JsonObject contains a {@code null} items array the factory must return {@code null}.
     */
    @Test
    public void newInstance_WithNullItems_ReturnsNull() {
        JsonObject jObj = new JsonObject();
        jObj.setItems(null);                     // simulate missing "items" in the JSON
        CharacterPrimArrayFactory factory = createFactory();

        char[] result = factory.newInstance(char[].class, jObj, null);
        assertNull("Result should be null when JsonObject items are null", result);
    }

    /**
     * An empty items array should produce an empty {@code char[]} (length 0).
     */
    @Test
    public void newInstance_WithEmptyItems_ReturnsEmptyArray() {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[0]);            // [] in JSON
        CharacterPrimArrayFactory factory = createFactory();

        char[] result = factory.newInstance(char[].class, jObj, null);
        assertNotNull("Result must not be null for empty items", result);
        assertEquals("Resulting array length must be 0", 0, result.length);
    }

    /**
     * A single string item should be converted to the corresponding char array.
     */
    @Test
    public void newInstance_WithSingleString_ReturnsCharArray() {
        JsonObject jObj = new JsonObject();
        String source = "HelloWorld";
        jObj.setItems(new Object[]{source});     // ["HelloWorld"] in JSON
        CharacterPrimArrayFactory factory = createFactory();

        char[] result = factory.newInstance(char[].class, jObj, null);
        assertNotNull("Result must not be null for a single string", result);
        assertArrayEquals("Char array must match the source string".toCharArray(),
                source.toCharArray(),
                result);
    }

    /**
     * More than one item in the JSON array is illegal for a {@code char[]} and must raise
     * {@link JsonIoException} with a message that contains the offending length.
     */
    @Test
    public void newInstance_WithMultipleItems_ThrowsJsonIoException() {
        JsonObject jObj = new JsonObject();
        // Simulate ["a","b"] – two items are not allowed.
        jObj.setItems(new Object[]{"a", "b"});
        // Provide line/col values so the exception message can be verified.
        // The JsonObject API does not expose setters for line/col, but the
        // constructor of JsonObject (the real library) sets them to 0 by default.
        // Therefore we only assert that the message contains the length.
        CharacterPrimArrayFactory factory = createFactory();

        try {
            factory.newInstance(char[].class, jObj, null);
            fail("Expected JsonIoException due to multiple items");
        } catch (JsonIoException ex) {
            // Verify that the exception message mentions the length (2)
            assertThat(ex.getMessage(), containsString("found 2"));
        }
    }

    /**
     * A single item that is {@code null} leads to a {@link NullPointerException}
     * because the code casts the element to {@code String} and calls {@code toCharArray()}.
     * This test confirms the current behaviour (i.e., it is not silently swallowed).
     */
    @Test(expected = NullPointerException.class)
    public void newInstance_WithSingleNullItem_ThrowsNullPointerException() {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{null});       // ["null"] in JSON
        CharacterPrimArrayFactory factory = createFactory();

        factory.newInstance(char[].class, jObj, null);
    }
}
