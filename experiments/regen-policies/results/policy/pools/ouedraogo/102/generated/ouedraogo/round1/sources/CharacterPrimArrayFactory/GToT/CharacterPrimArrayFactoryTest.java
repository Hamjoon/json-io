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

    /** Simple concrete Resolver for testing – all abstract methods are no‑ops. */
    private static class TestResolver extends Resolver {
        public TestResolver() {
            super(null, null, null); // pass nulls – the implementation does not use them in our tests
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object resolveArray(Type suggestedType, List<Object> list) { return null; }
    }

    /** Helper to create a JsonObject with the desired items array. */
    private JsonObject createJsonObject(Object[] items) {
        JsonObject jo = new JsonObject();
        jo.setItems(items);
        return jo;
    }

    /** 1. Constructor – simply verifies that an instance can be created. */
    @Test
    public void testConstructorCreatesFactory() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        assertNotNull(factory);
    }

    /** 2. getType() inherited from ArrayFactory – should return char[].class. */
    @Test
    public void testGetTypeReturnsCharArrayClass() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        assertEquals(char[].class, factory.getType());
    }

    /** 3. newInstance with null items – should return null. */
    @Test
    public void testNewInstance_NullItems_ReturnsNull() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jo = createJsonObject(null);
        Resolver resolver = new TestResolver();

        char[] result = factory.newInstance(char[].class, jo, resolver);
        assertNull("Result should be null when JsonObject items are null", result);
    }

    /** 4. newInstance with empty items – should return an empty char array. */
    @Test
    public void testNewInstance_EmptyItems_ReturnsEmptyArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jo = createJsonObject(new Object[0]);
        Resolver resolver = new TestResolver();

        char[] result = factory.newInstance(char[].class, jo, resolver);
        assertNotNull(result);
        assertEquals("Array length should be 0 for empty items", 0, result.length);
    }

    /** 5. newInstance with a single non‑empty String – should return its char[] representation. */
    @Test
    public void testNewInstance_SingleString_ReturnsCharArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        String source = "Hello, World!";
        JsonObject jo = createJsonObject(new Object[]{source});
        Resolver resolver = new TestResolver();

        char[] result = factory.newInstance(char[].class, jo, resolver);
        assertArrayEquals("Char array should match the source string".toCharArray(), result);
    }

    /** 6. newInstance with a single empty String – should return an empty char array. */
    @Test
    public void testNewInstance_SingleEmptyString_ReturnsEmptyArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        String source = "";
        JsonObject jo = createJsonObject(new Object[]{source});
        Resolver resolver = new TestResolver();

        char[] result = factory.newInstance(char[].class, jo, resolver);
        assertNotNull(result);
        assertEquals("Empty string should produce a zero‑length char array", 0, result.length);
    }

    /** 7. newInstance with multiple items – should throw JsonIoException. */
    @Test
    public void testNewInstance_MultipleItems_ThrowsException() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jo = createJsonObject(new Object[]{"one", "two"});
        Resolver resolver = new TestResolver();

        try {
            factory.newInstance(char[].class, jo, resolver);
            fail("Expected JsonIoException because more than one item was supplied");
        } catch (JsonIoException ex) {
            // Verify that the exception message mentions the unexpected length (2)
            assertTrue("Exception message should contain the length 2", ex.getMessage().contains("2"));
        }
    }

    /** 8. newInstance with a single null element – should propagate a NullPointerException. */
    @Test
    public void testNewInstance_SingleNullElement_ThrowsNPE() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jo = createJsonObject(new Object[]{null});
        Resolver resolver = new TestResolver();

        try {
            factory.newInstance(char[].class, jo, resolver);
            fail("Expected NullPointerException when the sole array element is null");
        } catch (NullPointerException ex) {
            // Expected – the cast (String) null leads to NPE when invoking toCharArray()
        }
    }
}
