package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EnumClassFactory}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal creation of enum instances when the enum name is supplied via the
 *       {@code "Enum.name"} or {@code "name"} property.</li>
 *   <li>Normal creation when the enum value is supplied as the JsonObject’s
 *       {@code value} (i.e. {@code setValue(..)}).</li>
 *   <li>Edge‑cases and error handling:
 *       <ul>
 *         <li>Class supplied is not an enum.</li>
 *         <li>Neither a name nor a string value is present.</li>
 *         <li>Provided name/value does not correspond to any enum constant.</li>
 *       </ul>
 *   </li>
 *   <li>Direct testing of the protected helper methods via a concrete subclass.</li>
 * </ul>
 *
 * <p>All objects are created using only the public constructors and methods that
 * appear in the supplied source code or the listed dependency APIs – no mocking
 * frameworks are used.</p>
 */
public class EnumClassFactoryTest {

    /* --------------------------------------------------------------------- *
     *  Helper types used throughout the test suite
     * --------------------------------------------------------------------- */

    /** Simple enum used for all positive test cases. */
    private enum Color {
        RED, GREEN, BLUE
    }

    /**
     * Minimal concrete implementation of {@link Resolver}.  All abstract
     * methods are no‑ops because the {@link EnumClassFactory} does not call any
     * of them during the tests.
     */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(null, null, null); // all constructor args may be null for our purposes
        }

        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }
    }

    /** Subclass exposing the protected helpers for direct testing. */
    private static class TestableEnumClassFactory extends EnumClassFactory {
        @Override
        public Enum fromString(Class<?> c, String s) {
            return super.fromString(c, s);
        }

        @Override
        public String getEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    private final EnumClassFactory factory = new EnumClassFactory();
    private final DummyResolver resolver = new DummyResolver();

    /* --------------------------------------------------------------------- *
     *  1.  Positive tests – enum name supplied via "Enum.name"
     * --------------------------------------------------------------------- */

    @Test
    public void newInstance_namePropertyEnumName_returnsEnumConstant() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "GREEN");          // the key the factory looks for first
        Object result = factory.newInstance(Color.class, json, resolver);
        assertTrue(result instanceof Color);
        assertEquals(Color.GREEN, result);
    }

    @Test
    public void newInstance_namePropertyLegacyName_returnsEnumConstant() {
        JsonObject json = new JsonObject();
        json.put("name", "BLUE");                // fallback key
        Object result = factory.newInstance(Color.class, json, resolver);
        assertTrue(result instanceof Color);
        assertEquals(Color.BLUE, result);
    }

    /* --------------------------------------------------------------------- *
     *  2.  Positive tests – enum value supplied via JsonObject value
     * --------------------------------------------------------------------- */

    @Test
    public void newInstance_valueIsString_returnsEnumConstant() {
        JsonObject json = new JsonObject();
        json.setValue("RED");                    // no "Enum.name" key, but a string value
        Object result = factory.newInstance(Color.class, json, resolver);
        assertTrue(result instanceof Color);
        assertEquals(Color.RED, result);
    }

    /* --------------------------------------------------------------------- *
     *  3.  Edge case – supplied class is not an enum
     * --------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void newInstance_nonEnumClass_throwsJsonIoException() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "ANY");
        // String.class is not an enum; ClassUtilities.getClassIfEnum should return null
        factory.newInstance(String.class, json, resolver);
    }

    /* --------------------------------------------------------------------- *
     *  4.  Edge case – no name and value not a String
     * --------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void newInstance_noNameAndNonStringValue_throwsJsonIoException() {
        JsonObject json = new JsonObject();
        json.setValue(123);                      // Integer, not a String
        factory.newInstance(Color.class, json, resolver);
    }

    /* --------------------------------------------------------------------- *
     *  5.  Edge case – enum name does not exist
     * --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void newInstance_invalidEnumName_throwsIllegalArgumentException() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "PURPLE");         // not a constant of Color
        factory.newInstance(Color.class, json, resolver);
    }

    @Test(expected = IllegalArgumentException.class)
    public void newInstance_invalidStringValue_throwsIllegalArgumentException() {
        JsonObject json = new JsonObject();
        json.setValue("YELLOW");                 // not a constant of Color
        factory.newInstance(Color.class, json, resolver);
    }

    /* --------------------------------------------------------------------- *
     *  6.  Direct tests of the protected helper methods
     * --------------------------------------------------------------------- */

    @Test
    public void getEnumName_prefersEnumNameKey() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "GREEN");
        json.put("name", "RED");                 // both present – Enum.name should win
        TestableEnumClassFactory testable = new TestableEnumClassFactory();
        String name = testable.getEnumName(json);
        assertEquals("GREEN", name);
    }

    @Test
    public void getEnumName_fallbackToLegacyName() {
        JsonObject json = new JsonObject();
        json.put("name", "BLUE");
        TestableEnumClassFactory testable = new TestableEnumClassFactory();
        String name = testable.getEnumName(json);
        assertEquals("BLUE", name);
    }

    @Test
    public void getEnumName_returnsNullWhenNoKey() {
        JsonObject json = new JsonObject();      // empty object
        TestableEnumClassFactory testable = new TestableEnumClassFactory();
        assertNull(testable.getEnumName(json));
    }

    @Test
    public void fromString_validEnum_returnsConstant() {
        TestableEnumClassFactory testable = new TestableEnumClassFactory();
        Enum result = testable.fromString(Color.class, "RED");
        assertEquals(Color.RED, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void fromString_invalidEnum_throwsIllegalArgumentException() {
        TestableEnumClassFactory testable = new TestableEnumClassFactory();
        testable.fromString(Color.class, "MAGENTA"); // not a valid constant
    }
}
