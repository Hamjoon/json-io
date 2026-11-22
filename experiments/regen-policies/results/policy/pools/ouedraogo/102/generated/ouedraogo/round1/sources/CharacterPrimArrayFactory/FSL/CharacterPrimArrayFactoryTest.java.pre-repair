package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    private final CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

    /**
     * Helper to create a JsonObject with the given items array.
     * The JsonObject class in the library provides a no‑arg constructor and a
     * {@code setItems(Object[])} method.  The {@code line} and {@code col}
     * fields are set via reflection because they are not exposed through the public API.
     */
    private JsonObject makeJsonObject(Object[] items, int line, int col) throws Exception {
        JsonObject obj = new JsonObject();
        obj.setItems(items);

        // The library uses getLine() / getCol() inside the factory.  Those fields are
        // package‑private or private, so we set them reflectively.
        Field lineField = JsonObject.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(obj, line);

        Field colField = JsonObject.class.getDeclaredField("col");
        colField.setAccessible(true);
        colField.setInt(obj, col);

        return obj;
    }

    @Test
    public void testNullItemsReturnsNull() throws Exception {
        JsonObject json = makeJsonObject(null, 0, 0);
        // Resolver is not used by the factory, so passing null is safe.
        char[] result = factory.newInstance(char[].class, json, null);
        assertNull("When JsonObject.getItems() is null the factory must return null", result);
    }

    @Test
    public void testEmptyItemsReturnsEmptyArray() throws Exception {
        JsonObject json = makeJsonObject(new Object[0], 0, 0);
        char[] result = factory.newInstance(char[].class, json, null);
        assertNotNull("Result should never be null for an empty items array", result);
        assertEquals("Result length should be 0 for empty items", 0, result.length);
    }

    @Test
    public void testSingleStringReturnsCharArray() throws Exception {
        String source = "Hello, 世界";
        JsonObject json = makeJsonObject(new Object[]{source}, 0, 0);
        char[] result = factory.newInstance(char[].class, json, null);
        assertNotNull("Result must not be null for a single string item", result);
        assertArrayEquals("Char array must equal source string's characters",
                source.toCharArray(), result);
    }

    @Test
    public void testSingleEmptyStringReturnsEmptyCharArray() throws Exception {
        JsonObject json = makeJsonObject(new Object[]{""}, 0, 0);
        char[] result = factory.newInstance(char[].class, json, null);
        assertNotNull("Result must not be null for a single empty string", result);
        assertEquals("Result length must be 0 for an empty string", 0, result.length);
    }

    @Test
    public void testMultipleItemsThrowsJsonIoException() throws Exception {
        String s1 = "a";
        String s2 = "b";
        int line = 42;
        int col = 7;
        JsonObject json = makeJsonObject(new Object[]{s1, s2}, line, col);

        try {
            factory.newInstance(char[].class, json, null);
            fail("Expected JsonIoException because more than one item was supplied");
        } catch (JsonIoException ex) {
            String msg = ex.getMessage();
            assertTrue("Exception message should contain the length of the items array",
                    msg.contains("found 2"));
            assertTrue("Exception message should contain the line number",
                    msg.contains("line " + line));
            assertTrue("Exception message should contain the column number",
                    msg.contains("col " + col));
        }
    }

    @Test
    public void testFactoryImplementsClassFactoryInterface() {
        // Verify that the factory implements the JsonReader.ClassFactory interface
        // (the interface is a super‑type of ArrayFactory which the class extends)
        assertTrue("CharacterPrimArrayFactory must be an instance of JsonReader.ClassFactory",
                factory instanceof com.cedarsoftware.io.JsonReader.ClassFactory);
    }

    @Test
    public void testGetTypeMatchesCharArrayClass() {
        // The parent ArrayFactory stores the target type; we can verify it via reflection.
        try {
            java.lang.reflect.Field typeField = ArrayFactory.class.getDeclaredField("type");
            typeField.setAccessible(true);
            Class<?> storedType = (Class<?>) typeField.get(factory);
            assertEquals("Stored type must be char[].class", char[].class, storedType);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal implementation changes, the test fails appropriately.
            fail("Unable to access internal type field: " + e);
        }
    }
}
