package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    /*** ----------------------------------------------------------------------
     *  Helper: a minimal concrete Resolver required for the tests.
     * ---------------------------------------------------------------------- ***/
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Type compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null;
        }
    }

    /*** ----------------------------------------------------------------------
     *  Public methods of CharacterPrimArrayFactory (extracted)
     *
     *  1. public CharacterPrimArrayFactory()
     *  2. public char[] newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
     * ---------------------------------------------------------------------- ***/

    private final CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
    private final Resolver resolver = new DummyResolver();

    /*** ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- ***/

    @Test
    public void testNewInstance_WithNullItems_ReturnsNull() {
        JsonObject jObj = new JsonObject();               // items are null by default
        char[] result = factory.newInstance(null, jObj, resolver);
        assertNull("Result should be null when JsonObject items are null", result);
    }

    @Test
    public void testNewInstance_WithEmptyItems_ReturnsEmptyCharArray() {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[0]);                     // empty array
        char[] result = factory.newInstance(null, jObj, resolver);
        assertNotNull("Result should not be null for empty items", result);
        assertEquals("Result length should be 0 for empty items", 0, result.length);
    }

    @Test
    public void testNewInstance_WithSingleString_ReturnsCharArray() {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{"Hello"});
        char[] result = factory.newInstance(null, jObj, resolver);
        assertArrayEquals("Char array should match the characters of the string",
                new char[]{'H', 'e', 'l', 'l', 'o'}, result);
    }

    /*** ----------------------------------------------------------------------
     *  Edge‑case and exception tests
     * ---------------------------------------------------------------------- ***/

    @Test
    public void testNewInstance_WithMultipleItems_ThrowsJsonIoException() {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{"first", "second"});
        try {
            factory.newInstance(null, jObj, resolver);
            fail("Expected JsonIoException because more than one item is present");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(),
                    org.hamcrest.Matchers.containsString("char[] should only have one String"));
        }
    }

    @Test
    public void testNewInstance_WithNonStringItem_ThrowsClassCastException() {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{123});   // Integer, not String
        try {
            factory.newInstance(null, jObj, resolver);
            fail("Expected ClassCastException when the single item is not a String");
        } catch (ClassCastException ex) {
            // expected
        }
    }

    @Test
    public void testNewInstance_WithNullStringItem_ThrowsNullPointerException() {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{null}); // null element
        try {
            factory.newInstance(null, jObj, resolver);
            fail("Expected NullPointerException when the single String item is null");
        } catch (NullPointerException ex) {
            // expected
        }
    }
}
