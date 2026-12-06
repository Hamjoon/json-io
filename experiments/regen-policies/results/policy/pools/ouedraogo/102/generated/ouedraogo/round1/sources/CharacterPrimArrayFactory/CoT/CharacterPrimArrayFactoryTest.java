package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    /**
     * Helper to create a fresh JsonObject for each test.
     */
    private JsonObject createJsonObject() {
        // JsonObject has a public no‑arg constructor (it implements Map and extends JsonValue)
        return new JsonObject();
    }

    /**
     * Public methods of {@link CharacterPrimArrayFactory}
     *
     * 1. {@code public CharacterPrimArrayFactory()}
     * 2. {@code public char[] newInstance(Class<?> c, JsonObject jObj, Resolver resolver)}
     */

    /**
     * Basic test for the no‑arg constructor – just ensures the object can be instantiated.
     */
    @Test
    public void testConstructorCreatesInstance() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        assertNotNull(factory);
    }

    /**
     * Test that when the JsonObject reports {@code null} items,
     * the factory returns {@code null}.
     */
    @Test
    public void testNewInstanceWithNullItemsReturnsNull() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject json = createJsonObject();
        json.setItems(null);               // simulate missing "[]"
        char[] result = factory.newInstance(null, json, null);
        assertNull("Result should be null when items are null", result);
    }

    /**
     * Test that an empty items array yields an empty char array.
     */
    @Test
    public void testNewInstanceWithEmptyItemsReturnsEmptyArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject json = createJsonObject();
        json.setItems(new Object[0]);      // empty JSON array
        char[] result = factory.newInstance(null, json, null);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    /**
     * Test normal behaviour: a single string inside the JSON array is converted
     * to a char[] containing the same characters.
     */
    @Test
    public void testNewInstanceWithSingleString() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject json = createJsonObject();
        json.setItems(new Object[]{ "HelloWorld" });
        char[] result = factory.newInstance(null, json, null);
        assertNotNull(result);
        assertArrayEquals("HelloWorld".toCharArray(), result);
    }

    /**
     * Edge case: more than one element in the JSON array should trigger a
     * JsonIoException according to the implementation.
     */
    @Test(expected = JsonIoException.class)
    public void testNewInstanceWithMultipleItemsThrowsException() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject json = createJsonObject();
        json.setItems(new Object[]{ "a", "b" });
        factory.newInstance(null, json, null);
    }

    /**
     * Edge case: the single element is not a String – a ClassCastException
     * is expected because the code casts the element to String without checking.
     */
    @Test(expected = ClassCastException.class)
    public void testNewInstanceWithNonStringSingleItemThrowsClassCastException() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject json = createJsonObject();
        json.setItems(new Object[]{ Integer.valueOf(123) });
        factory.newInstance(null, json, null);
    }

    /**
     * Verify that the returned array is a fresh instance (i.e., not the same
     * reference that might be stored inside JsonObject). The factory uses
     * {@code jObj.setTarget(value)} internally; we ensure the returned value
     * matches the expected content irrespective of internal state.
     */
    @Test
    public void testReturnedArrayIsCorrectAndIndependent() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject json = createJsonObject();
        json.setItems(new Object[]{ "abc" });
        char[] firstCall = factory.newInstance(null, json, null);
        char[] secondCall = factory.newInstance(null, json, null);
        assertArrayEquals(firstCall, secondCall);
        // mutate firstCall and ensure secondCall does not change (indicates independence)
        firstCall[0] = 'z';
        assertNotEquals(firstCall[0], secondCall[0]);
    }
}
