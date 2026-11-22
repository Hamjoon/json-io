package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    /**
     * Minimal concrete Resolver implementation required to instantiate a Resolver.
     * All abstract methods are given no‑op implementations because the tests for
     * {@link CharacterPrimArrayFactory} never invoke them.
     */
    private static class TestResolver extends Resolver {
        public TestResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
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
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testNullItemsReturnsNull() throws Exception {
        JsonObject jObj = new JsonObject(); // default ctor assumed to exist
        // items are null by default; no need to set anything else
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        TestResolver resolver = new TestResolver();

        char[] result = factory.newInstance(char[].class, jObj, resolver);
        assertNull("When JsonObject items are null, factory should return null", result);
    }

    @Test
    public void testEmptyItemsReturnsEmptyArray() throws Exception {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[0]); // empty array

        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        TestResolver resolver = new TestResolver();

        char[] result = factory.newInstance(char[].class, jObj, resolver);
        assertNotNull("Result should not be null for empty items", result);
        assertEquals("Result array length should be 0", 0, result.length);
    }

    @Test
    public void testSingleStringItemConvertsToCharArray() throws Exception {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{"Hello, World!"});

        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        TestResolver resolver = new TestResolver();

        char[] result = factory.newInstance(char[].class, jObj, resolver);
        assertNotNull("Result should not be null for single string item", result);
        assertArrayEquals("Char array should match the characters of the string",
                "Hello, World!".toCharArray(), result);
    }

    @Test
    public void testMultipleItemsThrowsJsonIoException() throws Exception {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{"first", "second"});
        // set line/col so that the message contains them (the fields exist in the real class)
        setPrivateField(jObj, "line", 10);
        setPrivateField(jObj, "col", 20);

        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        TestResolver resolver = new TestResolver();

        try {
            factory.newInstance(char[].class, jObj, resolver);
            fail("Expected JsonIoException because more than one item was supplied");
        } catch (JsonIoException ex) {
            String msg = ex.getMessage();
            assertTrue("Exception message should mention char[] should only have one String",
                    msg.contains("char[] should only have one String"));
            assertTrue("Exception message should contain the line number", msg.contains("line 10"));
            assertTrue("Exception message should contain the column number", msg.contains("col 20"));
        }
    }
}
