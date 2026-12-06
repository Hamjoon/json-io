package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    /*** Helper classes ***/

    /**
     * Minimal concrete JsonObject that allows us to set the items array,
     * and provides deterministic line/column values for error‑message testing.
     * We also override {@code setTarget} so that it simply stores the supplied
     * value and returns it – this mirrors the behaviour expected by the
     * {@code CharacterPrimArrayFactory}.
     */
    private static class TestJsonObject extends JsonObject {
        private int line = 10;
        private int col = 20;
        private Object target;

        @Override
        public int getLine() {
            return line;
        }

        @Override
        public int getCol() {
            return col;
        }

        @Override
        public Object setTarget(Object value) {
            this.target = value;
            return value;
        }

        public Object getTarget() {
            return target;
        }
    }

    /**
     * Minimal concrete Resolver – all abstract methods are given no‑op
     * implementations because the factory under test never invokes them.
     */
    private static class TestResolver extends Resolver {
        public TestResolver() {
            super(null, null, null); // all arguments may be null for the purpose of the test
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
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }
    }

    /*** Public method list ***/
    // 1. public CharacterPrimArrayFactory()
    // 2. public char[] newInstance(Class<?> c, JsonObject jObj, Resolver resolver)

    /*** Basic functionality tests ***/

    @Test
    public void testConstructorCreatesFactory() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        assertNotNull("Factory instance should not be null", factory);
        assertEquals("Factory should report the correct type", char[].class, factory.getType());
    }

    @Test
    public void testNewInstanceWithNullItemsReturnsNull() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        TestJsonObject jObj = new TestJsonObject(); // items default to null
        TestResolver resolver = new TestResolver();

        char[] result = factory.newInstance(null, jObj, resolver);
        assertNull("Result should be null when JsonObject items are null", result);
        assertNull("JsonObject target should be set to null", jObj.getTarget());
    }

    @Test
    public void testNewInstanceWithEmptyArrayReturnsEmptyCharArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        TestJsonObject jObj = new TestJsonObject();
        jObj.setItems(new Object[0]); // empty items array
        TestResolver resolver = new TestResolver();

        char[] result = factory.newInstance(null, jObj, resolver);
        assertNotNull("Result should not be null for empty items", result);
        assertEquals("Resulting array length should be 0", 0, result.length);
        assertSame("JsonObject target should be the same array instance", result, jObj.getTarget());
    }

    @Test
    public void testNewInstanceWithSingleStringConvertsToCharArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        TestJsonObject jObj = new TestJsonObject();
        jObj.setItems(new Object[] { "Hello" });
        TestResolver resolver = new TestResolver();

        char[] result = factory.newInstance(null, jObj, resolver);
        assertArrayEquals("Char array should match characters of the string",
                new char[] { 'H', 'e', 'l', 'l', 'o' }, result);
        assertSame("JsonObject target should be the same array instance", result, jObj.getTarget());
    }

    @Test
    public void testNewInstanceWithSingleEmptyStringReturnsEmptyCharArray() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        TestJsonObject jObj = new TestJsonObject();
        jObj.setItems(new Object[] { "" });
        TestResolver resolver = new TestResolver();

        char[] result = factory.newInstance(null, jObj, resolver);
        assertNotNull("Result should not be null for empty string", result);
        assertEquals("Resulting array length should be 0 for empty string", 0, result.length);
        assertSame("JsonObject target should be the same array instance", result, jObj.getTarget());
    }

    /*** Edge case & exception tests ***/

    @Test(expected = JsonIoException.class)
    public void testNewInstanceWithMultipleItemsThrowsException() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        TestJsonObject jObj = new TestJsonObject();
        // Provide two strings – this should trigger the exception path
        jObj.setItems(new Object[] { "a", "b" });
        TestResolver resolver = new TestResolver();

        try {
            factory.newInstance(null, jObj, resolver);
        } catch (JsonIoException ex) {
            // Verify that the message contains line/col information supplied by TestJsonObject
            assertTrue("Exception message should contain line number", ex.getMessage().contains("line 10"));
            assertTrue("Exception message should contain column number", ex.getMessage().contains("col 20"));
            throw ex; // re‑throw to satisfy the @Test expected attribute
        }
    }

    @Test
    public void testNewInstanceWithNonStringSingleItemCausesClassCastException() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        TestJsonObject jObj = new TestJsonObject();
        jObj.setItems(new Object[] { 12345 }); // not a String
        TestResolver resolver = new TestResolver();

        try {
            factory.newInstance(null, jObj, resolver);
            fail("Expected ClassCastException when the single item is not a String");
        } catch (ClassCastException ex) {
            // Expected path – nothing else to assert
        }
    }
}
