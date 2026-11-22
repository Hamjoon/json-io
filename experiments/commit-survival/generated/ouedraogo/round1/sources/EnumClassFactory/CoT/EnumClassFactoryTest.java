package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;

public class EnumClassFactoryTest {

    /* ----------------------------------------------------------------------
     * Helper types and methods
     * ---------------------------------------------------------------------- */

    /** Simple enum used for the tests */
    private enum Color {
        RED, GREEN, BLUE
    }

    /** Minimal concrete Resolver – all abstract methods are no‑ops because the
     *  EnumClassFactory does not call them during the tests. */
    private static class TestResolver extends Resolver {
        public TestResolver() {
            super(null, null, null);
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

    private final EnumClassFactory factory = new EnumClassFactory();
    private final Resolver resolver = new TestResolver();

    /* ----------------------------------------------------------------------
     * Public method list (extracted from the source)
     * ----------------------------------------------------------------------
     *
     * 1. Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
     *
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewInstance_UsesEnumNameKey() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "RED");               // enum name supplied via "Enum.name"
        Object result = factory.newInstance(Color.class, json, resolver);
        assertEquals(Color.RED, result);
    }

    @Test
    public void testNewInstance_UsesNameKeyWhenEnumNameMissing() {
        JsonObject json = new JsonObject();
        json.put("name", "GREEN");                  // fallback key "name"
        Object result = factory.newInstance(Color.class, json, resolver);
        assertEquals(Color.GREEN, result);
    }

    @Test
    public void testNewInstance_UsesValueWhenNoNameFields() {
        JsonObject json = new JsonObject();
        json.setValue("BLUE");                     // value field (String) only
        Object result = factory.newInstance(Color.class, json, resolver);
        assertEquals(Color.BLUE, result);
    }

    /* ----------------------------------------------------------------------
     * Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testNewInstance_NonEnumClassThrows() {
        JsonObject json = new JsonObject();
        json.setValue("anything");
        // String.class is not an enum – MetaUtils.getClassIfEnum will return empty
        factory.newInstance(String.class, json, resolver);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_ValueNotStringThrows() {
        JsonObject json = new JsonObject();
        json.setValue(12345);                      // non‑String value
        factory.newInstance(Color.class, json, resolver);
    }

    @Test
    public void testGetEnumName_PrefersEnumNameOverName() throws Exception {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "RED");
        json.put("name", "GREEN");

        Method m = EnumClassFactory.class.getDeclaredMethod("getEnumName", JsonObject.class);
        m.setAccessible(true);
        String result = (String) m.invoke(factory, json);
        assertEquals("RED", result);               // "Enum.name" wins
    }

    @Test
    public void testGetEnumName_FallsBackToNameWhenEnumNameMissing() throws Exception {
        JsonObject json = new JsonObject();
        json.put("name", "BLUE");

        Method m = EnumClassFactory.class.getDeclaredMethod("getEnumName", JsonObject.class);
        m.setAccessible(true);
        String result = (String) m.invoke(factory, json);
        assertEquals("BLUE", result);
    }

    @Test
    public void testGetEnumName_ReturnsNullWhenNoKeys() throws Exception {
        JsonObject json = new JsonObject(); // empty object

        Method m = EnumClassFactory.class.getDeclaredMethod("getEnumName", JsonObject.class);
        m.setAccessible(true);
        String result = (String) m.invoke(factory, json);
        assertNull(result);
    }

    @Test
    public void testFromString_InvalidEnumConstantThrows() throws Exception {
        Method m = EnumClassFactory.class.getDeclaredMethod("fromString", Class.class, String.class);
        m.setAccessible(true);
        try {
            m.invoke(factory, Color.class, "PURPLE"); // not a valid constant
            fail("Expected IllegalArgumentException from Enum.valueOf");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }

    @Test
    public void testFromString_NullEnumNameThrowsNPE() throws Exception {
        Method m = EnumClassFactory.class.getDeclaredMethod("fromString", Class.class, String.class);
        m.setAccessible(true);
        try {
            m.invoke(factory, Color.class, null);
            fail("Expected NullPointerException from Enum.valueOf");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof NullPointerException);
        }
    }
}
