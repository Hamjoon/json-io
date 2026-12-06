package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class EnumClassFactoryTest {

    /* --------------------------------------------------------------------- */
    /* Helper types */
    /* --------------------------------------------------------------------- */

    /** Simple enum used for the tests. */
    private enum Color {
        RED, GREEN, BLUE
    }

    /** Minimal concrete Resolver implementation – all abstract methods are no‑ops. */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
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
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // no‑op
        }
    }

    /** Exposes the protected members of EnumClassFactory for testing. */
    private static class TestableEnumClassFactory extends EnumClassFactory {
        String exposedGetEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }

        Enum<?> exposedFromString(Class<?> c, String s) {
            return super.fromString(c, s);
        }
    }

    private final TestableEnumClassFactory factory = new TestableEnumClassFactory();
    private final DummyResolver resolver = new DummyResolver();

    /* --------------------------------------------------------------------- */
    /* Tests for protected getEnumName(...) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetEnumNamePrefersEnumNameKey() {
        JsonObject jObj = new JsonObject();
        jObj.put("Enum.name", "RED");
        jObj.put("name", "GREEN"); // should be ignored because Enum.name is present

        String result = factory.exposedGetEnumName(jObj);
        assertEquals("RED", result);
    }

    @Test
    public void testGetEnumNameUsesNameWhenEnumNameMissing() {
        JsonObject jObj = new JsonObject();
        jObj.put("name", "BLUE");

        String result = factory.exposedGetEnumName(jObj);
        assertEquals("BLUE", result);
    }

    @Test
    public void testGetEnumNameReturnsNullWhenNoKeys() {
        JsonObject jObj = new JsonObject(); // empty map

        String result = factory.exposedGetEnumName(jObj);
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for protected fromString(...) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFromStringReturnsCorrectEnum() {
        Enum<?> e = factory.exposedFromString(Color.class, "GREEN");
        assertTrue(e instanceof Color);
        assertEquals(Color.GREEN, e);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromStringInvalidConstantThrows() {
        // Enum.valueOf throws IllegalArgumentException for unknown constant
        factory.exposedFromString(Color.class, "PURPLE");
    }

    /* --------------------------------------------------------------------- */
    /* Tests for newInstance(...) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNewInstanceUsesEnumNameKey() {
        JsonObject jObj = new JsonObject();
        jObj.put("Enum.name", "RED"); // the enum name to resolve
        // No explicit value is set; getValue() will be null

        Object result = factory.newInstance(Color.class, jObj, resolver);
        assertTrue(result instanceof Color);
        assertEquals(Color.RED, result);
    }

    @Test
    public void testNewInstanceUsesValueWhenNoEnumName() {
        JsonObject jObj = new JsonObject();
        // No Enum.name / name entry
        jObj.setValue("BLUE"); // set the underlying value that newInstance will read

        Object result = factory.newInstance(Color.class, jObj, resolver);
        assertTrue(result instanceof Color);
        assertEquals(Color.BLUE, result);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstanceWithNonStringValueThrows() {
        JsonObject jObj = new JsonObject();
        jObj.setValue(12345); // non‑String value

        factory.newInstance(Color.class, jObj, resolver);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstanceWithNonEnumClassThrows() {
        JsonObject jObj = new JsonObject();
        jObj.put("Enum.name", "ANY"); // name present but class is not an enum

        factory.newInstance(String.class, jObj, resolver);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstanceWhenEnumNameMissingAndValueMissingThrows() {
        JsonObject jObj = new JsonObject(); // empty, no name, no value

        factory.newInstance(Color.class, jObj, resolver);
    }
}
