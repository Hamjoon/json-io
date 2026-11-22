package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    /**
     * Helper to create a JsonObject with a given JSON‑array payload.
     * The {@code JsonObject} class in the library provides a default constructor
     * and a {@code setJsonArray(Object[])} method that stores the raw JSON array.
     */
    private JsonObject jsonObjectWithArray(Object[] array) {
        JsonObject jo = new JsonObject();
        jo.setJsonArray(array);
        return jo;
    }

    /* ----------------------------------------------------------------------
     *  Basic functionality tests for the public constructor
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesFactoryForCharArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        // The superclass ArrayFactory stores the type it was constructed for;
        // we can verify that the type reported by getType() matches char[].class.
        assertEquals(char[].class, factory.getType());
    }

    /* ----------------------------------------------------------------------
     *  newInstance – normal / happy‑path scenarios
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewInstanceWithNullJsonArrayReturnsNull() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jo = jsonObjectWithArray(null);           // items == null
        char[] result = factory.newInstance(null, jo, null);
        assertNull("When JsonObject contains a null array the factory should return null", result);
    }

    @Test
    public void testNewInstanceWithEmptyJsonArrayReturnsEmptyCharArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jo = jsonObjectWithArray(new Object[0]); // items.length == 0
        char[] result = factory.newInstance(null, jo, null);
        assertNotNull("Result must not be null for empty JSON array", result);
        assertEquals("Resulting char array should be of length 0", 0, result.length);
    }

    @Test
    public void testNewInstanceWithSingleStringConvertsToCharArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        String source = "HelloWorld";
        JsonObject jo = jsonObjectWithArray(new Object[]{source}); // items.length == 1
        char[] result = factory.newInstance(null, jo, null);
        assertNotNull("Result must not be null for a single‑string JSON array", result);
        assertArrayEquals("Char array should match the characters of the source string",
                source.toCharArray(), result);
    }

    /* ----------------------------------------------------------------------
     *  newInstance – edge cases and error handling
     * ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testNewInstanceWithMultipleElementsThrowsException() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jo = jsonObjectWithArray(new Object[]{"one", "two"});
        // The factory is expected to throw JsonIoException because more than one
        // element is present in the JSON array.
        factory.newInstance(null, jo, null);
    }

    @Test(expected = ClassCastException.class)
    public void testNewInstanceSingleElementNotStringThrowsClassCastException() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jo = jsonObjectWithArray(new Object[]{123}); // Integer instead of String
        // The cast to (String) will fail and raise ClassCastException.
        factory.newInstance(null, jo, null);
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceSingleElementStringIsNullThrowsNPE() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jo = jsonObjectWithArray(new Object[]{null}); // null element
        // toCharArray() on a null reference causes NullPointerException.
        factory.newInstance(null, jo, null);
    }

    /* ----------------------------------------------------------------------
     *  Verification that the JsonObject target is correctly set
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewInstanceSetsTargetOnJsonObject() throws Exception {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        String source = "abc";
        JsonObject jo = jsonObjectWithArray(new Object[]{source});

        // Invoke the factory method
        char[] result = factory.newInstance(null, jo, null);

        // Use reflection to call the (likely) protected getTarget method on JsonObject.
        // The exact method name is not part of the public API listed, but the
        // implementation uses setTarget / getTarget, so we verify the internal state.
        java.lang.reflect.Method getTarget = JsonObject.class.getDeclaredMethod("getTarget");
        getTarget.setAccessible(true);
        Object target = getTarget.invoke(jo);

        assertSame("The target stored inside JsonObject must be the same array returned",
                result, target);
    }
}
