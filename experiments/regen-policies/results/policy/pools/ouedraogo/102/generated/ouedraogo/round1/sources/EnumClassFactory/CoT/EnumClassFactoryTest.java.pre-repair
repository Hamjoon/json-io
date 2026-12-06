package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class EnumClassFactoryTest {

    /** Simple enum used for the tests */
    private enum SampleEnum {
        ONE,
        TWO,
        THREE
    }

    /** Minimal concrete Resolver required to invoke EnumClassFactory */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op for tests
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op for tests
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op for tests
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }
    }

    private final EnumClassFactory factory = new EnumClassFactory();
    private final Resolver resolver = new DummyResolver();

    /**
     * Helper to create a JsonObject that contains the enum name under the key
     * "Enum.name". The value is stored as a normal map entry.
     */
    private JsonObject jsonWithEnumName(String enumName) {
        JsonObject jo = new JsonObject();
        jo.put("Enum.name", enumName);
        return jo;
    }

    /**
     * Helper to create a JsonObject that contains no explicit name but has its
     * internal value set to a String (simulating the JSON primitive case).
     */
    private JsonObject jsonWithValue(String value) {
        JsonObject jo = new JsonObject();
        jo.setValue(value);
        return jo;
    }

    @Test
    public void testNewInstance_usesEnumNameField() {
        JsonObject jo = jsonWithEnumName("TWO");
        Object result = factory.newInstance(SampleEnum.class, jo, resolver);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.TWO, result);
        // The JsonObject should now hold the finished target (checked via getValue)
        assertEquals(SampleEnum.TWO, jo.getValue());
    }

    @Test
    public void testNewInstance_usesValueWhenNameMissing() {
        JsonObject jo = jsonWithValue("THREE");
        Object result = factory.newInstance(SampleEnum.class, jo, resolver);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.THREE, result);
        // The JsonObject should now hold the finished target
        assertEquals(SampleEnum.THREE, jo.getValue());
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_nonEnumClassThrowsException() {
        JsonObject jo = jsonWithEnumName("ANY");
        // Passing a non‑enum class (String) must raise JsonIoException
        factory.newInstance(String.class, jo, resolver);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_missingNameAndValueThrowsException() {
        JsonObject jo = new JsonObject(); // empty, no name, no value
        factory.newInstance(SampleEnum.class, jo, resolver);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromString_invalidEnumConstantThrowsIllegalArgumentException() {
        // Directly invoke the protected fromString via reflection to test the edge case
        try {
            java.lang.reflect.Method m = EnumClassFactory.class.getDeclaredMethod("fromString", Class.class, String.class);
            m.setAccessible(true);
            m.invoke(factory, SampleEnum.class, "NON_EXISTENT");
        } catch (java.lang.reflect.InvocationTargetException e) {
            // unwrap the cause – Enum.valueOf throws IllegalArgumentException
            throw (IllegalArgumentException) e.getCause();
        } catch (Exception e) {
            // Any other reflection problem should fail the test
            fail("Unexpected reflection exception: " + e);
        }
    }

    @Test
    public void testGetEnumName_prefersEnumNameField() throws Exception {
        JsonObject jo = new JsonObject();
        jo.put("Enum.name", "ONE");
        jo.put("name", "TWO"); // should be ignored because Enum.name is present
        java.lang.reflect.Method m = EnumClassFactory.class.getDeclaredMethod("getEnumName", JsonObject.class);
        m.setAccessible(true);
        String name = (String) m.invoke(factory, jo);
        assertEquals("ONE", name);
    }

    @Test
    public void testGetEnumName_fallbackToNameField() throws Exception {
        JsonObject jo = new JsonObject();
        jo.put("name", "THREE");
        java.lang.reflect.Method m = EnumClassFactory.class.getDeclaredMethod("getEnumName", JsonObject.class);
        m.setAccessible(true);
        String name = (String) m.invoke(factory, jo);
        assertEquals("THREE", name);
    }

    @Test
    public void testGetEnumName_returnsNullWhenNoFields() throws Exception {
        JsonObject jo = new JsonObject();
        java.lang.reflect.Method m = EnumClassFactory.class.getDeclaredMethod("getEnumName", JsonObject.class);
        m.setAccessible(true);
        String name = (String) m.invoke(factory, jo);
        assertNull(name);
    }
}
