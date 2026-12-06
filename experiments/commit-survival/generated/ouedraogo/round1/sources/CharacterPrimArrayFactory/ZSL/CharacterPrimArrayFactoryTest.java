package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    /**
     * Minimal concrete Resolver implementation required for the factory call.
     * The Resolver methods are not used by {@code CharacterPrimArrayFactory#newInstance},
     * so we can provide empty bodies.
     */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return o;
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
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            // no‑op
        }
    }

    private final CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
    private final Resolver dummyResolver = new DummyResolver();

    @Test
    public void testNewInstance_WithNullJsonArray_ReturnsNull() {
        JsonObject jObj = new JsonObject(); // jsonArray defaults to null
        char[] result = factory.newInstance(char[].class, jObj, dummyResolver);
        assertNull("Result should be null when JsonObject contains no array", result);
    }

    @Test
    public void testNewInstance_WithEmptyJsonArray_ReturnsEmptyCharArray() {
        JsonObject jObj = new JsonObject();
        jObj.setJsonArray(new Object[0]); // empty array
        char[] result = factory.newInstance(char[].class, jObj, dummyResolver);
        assertNotNull("Result should not be null for empty array", result);
        assertEquals("Result length should be zero for empty array", 0, result.length);
    }

    @Test
    public void testNewInstance_WithSingleString_ReturnsCharArrayFromString() {
        JsonObject jObj = new JsonObject();
        jObj.setJsonArray(new Object[]{"Hello"});
        char[] result = factory.newInstance(char[].class, jObj, dummyResolver);
        assertNotNull("Result should not be null for single string input", result);
        assertArrayEquals("Char array should match characters of the input string",
                new char[]{'H', 'e', 'l', 'l', 'o'}, result);
    }

    @Test
    public void testNewInstance_WithSingleEmptyString_ReturnsEmptyCharArray() {
        JsonObject jObj = new JsonObject();
        jObj.setJsonArray(new Object[]{""});
        char[] result = factory.newInstance(char[].class, jObj, dummyResolver);
        assertNotNull("Result should not be null for empty string input", result);
        assertEquals("Result length should be zero for empty string", 0, result.length);
    }

    @Test
    public void testNewInstance_WithMultipleElements_ThrowsJsonIoException() {
        JsonObject jObj = new JsonObject();
        jObj.setJsonArray(new Object[]{"a", "b"});
        try {
            factory.newInstance(char[].class, jObj, dummyResolver);
            fail("Expected JsonIoException because more than one element was supplied");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should mention char[] should only have one String",
                    ex.getMessage().contains("char[] should only have one String"));
        }
    }

    @Test
    public void testNewInstance_WithNonStringElement_ThrowsClassCastException() {
        JsonObject jObj = new JsonObject();
        jObj.setJsonArray(new Object[]{123}); // Integer, not a String
        try {
            factory.newInstance(char[].class, jObj, dummyResolver);
            fail("Expected ClassCastException when the sole element is not a String");
        } catch (ClassCastException ex) {
            // Expected path – the factory blindly casts to String.
        }
    }
}
