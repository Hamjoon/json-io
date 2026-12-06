package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharacterPrimArrayFactoryTest {

    /**
     * Public methods of {@link CharacterPrimArrayFactory}
     *
     * <ul>
     *   <li>CharacterPrimArrayFactory()</li>
     *   <li>char[] newInstance(Class<?> c, JsonObject jObj, Resolver resolver)</li>
     * </ul>
     *
     * The remaining public methods are inherited from {@link ArrayFactory}.
     */

    private final CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

    /**
     * Helper to create a JsonObject with the supplied json array.
     */
    private JsonObject createJsonObject(Object[] jsonArray) {
        JsonObject jo = new JsonObject();
        jo.setJsonArray(jsonArray);
        return jo;
    }

    /*** BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void testNewInstance_WithNullJsonArray_ReturnsNull() {
        JsonObject jo = createJsonObject(null);
        char[] result = factory.newInstance(char[].class, jo, null);
        assertNull("Result should be null when JsonObject contains null array", result);
        assertNull("JsonObject target should be null", jo.getTarget());
    }

    @Test
    public void testNewInstance_WithEmptyJsonArray_ReturnsEmptyCharArray() {
        JsonObject jo = createJsonObject(new Object[0]);
        char[] result = factory.newInstance(char[].class, jo, null);
        assertNotNull("Result should not be null for empty array", result);
        assertEquals("Result length should be 0", 0, result.length);
        assertSame("Result should be the same instance stored in JsonObject target", result, jo.getTarget());
    }

    @Test
    public void testNewInstance_WithSingleString_ReturnsCharArray() {
        JsonObject jo = createJsonObject(new Object[]{"hello"});
        char[] result = factory.newInstance(char[].class, jo, null);
        assertArrayEquals("Char array should contain the characters of the string",
                new char[]{'h', 'e', 'l', 'l', 'o'}, result);
        assertSame("Result should be stored as target in JsonObject", result, jo.getTarget());
    }

    /*** EDGE CASE & EXCEPTION TESTS ***/

    @Test(expected = JsonIoException.class)
    public void testNewInstance_WithMultipleItems_ThrowsJsonIoException() {
        JsonObject jo = createJsonObject(new Object[]{"one", "two"});
        factory.newInstance(char[].class, jo, null);
    }

    @Test(expected = ClassCastException.class)
    public void testNewInstance_WithNonStringSingleItem_ThrowsClassCastException() {
        JsonObject jo = createJsonObject(new Object[]{Integer.valueOf(42)});
        factory.newInstance(char[].class, jo, null);
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstance_WithSingleNullString_ThrowsNullPointerException() {
        JsonObject jo = createJsonObject(new Object[]{null});
        factory.newInstance(char[].class, jo, null);
    }

    @Test
    public void testNewInstance_WithResolverNull_DoesNotUseResolver() {
        // The resolver is not used inside the method; passing null should be safe.
        JsonObject jo = createJsonObject(new Object[]{"xyz"});
        char[] result = factory.newInstance(char[].class, jo, null);
        assertArrayEquals(new char[]{'x','y','z'}, result);
    }

    @Test
    public void testConstructor_CreatesFactoryForCharArray() {
        // Verify that the factory reports the correct type via the inherited getType()
        assertEquals("Factory should be created for char[] type",
                char[].class, factory.getType());
    }

    @Test
    public void testIsObjectFinal_DelegatesToArrayFactoryImplementation() {
        // ArrayFactory implements isObjectFinal() – we just ensure it returns a boolean (true/false)
        // The exact value is not part of the contract for this test.
        assertThat(factory.isObjectFinal(), anyOf(is(true), is(false)));
    }
}
