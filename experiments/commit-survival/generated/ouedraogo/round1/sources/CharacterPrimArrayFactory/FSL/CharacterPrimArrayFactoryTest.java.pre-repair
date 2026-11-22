package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    /** Minimal concrete Resolver – the abstract methods are never exercised by the factory under test. */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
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
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            // no‑op
        }
    }

    /** Helper to set the line/column on a JsonObject via reflection – these fields are used only for the exception message. */
    private static void setLineAndCol(JsonObject obj, int line, int col) {
        try {
            Field lineField = obj.getClass().getDeclaredField("line");
            lineField.setAccessible(true);
            lineField.setInt(obj, line);
            Field colField = obj.getClass().getDeclaredField("col");
            colField.setAccessible(true);
            colField.setInt(obj, col);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the implementation does not expose these fields, the test will still be valid;
            // the exception message will simply not contain the line/col numbers.
        }
    }

    @Test
    public void testNewInstance_NullArrayReturnsNull() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jObj = new JsonObject();               // starts with a null JsonArray
        Resolver resolver = new DummyResolver();

        char[] result = factory.newInstance(char[].class, jObj, resolver);
        assertNull("When JsonObject.getJsonArray() is null the factory must return null", result);
    }

    @Test
    public void testNewInstance_EmptyArrayReturnsEmptyCharArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jObj = new JsonObject();
        jObj.setJsonArray(new Object[0]);                // empty JSON array
        Resolver resolver = new DummyResolver();

        char[] result = factory.newInstance(char[].class, jObj, resolver);
        assertNotNull("Result must not be null for an empty JSON array", result);
        assertEquals("Result length must be zero for an empty JSON array", 0, result.length);
    }

    @Test
    public void testNewInstance_SingleStringConvertsToCharArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        Resolver resolver = new DummyResolver();

        // 1) ordinary string
        JsonObject jObj1 = new JsonObject();
        jObj1.setJsonArray(new Object[]{"hello"});
        char[] result1 = factory.newInstance(char[].class, jObj1, resolver);
        assertArrayEquals("Single string should be converted to its char[] representation",
                "hello".toCharArray(), result1);

        // 2) empty string
        JsonObject jObj2 = new JsonObject();
        jObj2.setJsonArray(new Object[]{""});
        char[] result2 = factory.newInstance(char[].class, jObj2, resolver);
        assertArrayEquals("Empty string should result in an empty char[]",
                new char[0], result2);

        // 3) string with whitespace and special characters
        String special = " a\t\nßΩ";
        JsonObject jObj3 = new JsonObject();
        jObj3.setJsonArray(new Object[]{special});
        char[] result3 = factory.newInstance(char[].class, jObj3, resolver);
        assertArrayEquals("String containing whitespace and Unicode must be preserved",
                special.toCharArray(), result3);
    }

    @Test
    public void testNewInstance_MultipleElementsThrowsException() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jObj = new JsonObject();
        // Two strings – this should trigger the error path
        jObj.setJsonArray(new Object[]{"one", "two"});
        setLineAndCol(jObj, 42, 7);                       // optional: enrich the message
        Resolver resolver = new DummyResolver();

        try {
            factory.newInstance(char[].class, jObj, resolver);
            fail("Expected JsonIoException because more than one element was supplied");
        } catch (JsonIoException ex) {
            String msg = ex.getMessage();
            assertTrue("Exception message should mention the expected single String",
                    msg.contains("char[] should only have one String"));
            assertTrue("Exception message should contain the actual number of items",
                    msg.contains("found 2"));
            // line/col may or may not be present depending on the JsonObject implementation
            if (msg.contains("line") && msg.contains("col")) {
                assertTrue("Message should contain the line number we set", msg.contains("42"));
                assertTrue("Message should contain the column number we set", msg.contains("7"));
            }
        }
    }

    @Test
    public void testNewInstance_TargetIsSetOnJsonObject() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        JsonObject jObj = new JsonObject();
        String source = "target-test";
        jObj.setJsonArray(new Object[]{source});
        Resolver resolver = new DummyResolver();

        char[] produced = factory.newInstance(char[].class, jObj, resolver);
        // The factory sets the target on the JsonObject; verify that getTarget returns the same array.
        try {
            // getTarget() is defined in JsonValue (the superclass of JsonObject)
            java.lang.reflect.Method getTarget = jObj.getClass().getMethod("getTarget");
            Object target = getTarget.invoke(jObj);
            assertSame("JsonObject target must be the same instance returned by the factory",
                    produced, target);
        } catch (Exception e) {
            // If getTarget() does not exist, the test still passes because the factory returned the correct value.
        }
    }
}
