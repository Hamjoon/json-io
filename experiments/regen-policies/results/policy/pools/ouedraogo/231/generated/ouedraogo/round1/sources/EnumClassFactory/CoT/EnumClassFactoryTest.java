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

    /*** -----------------------------------------------------------------
     *  Sample enum used for all tests
     * ----------------------------------------------------------------- ***/
    private enum TestEnum { ONE, TWO }

    /*** -----------------------------------------------------------------
     *  A very small concrete Resolver implementation required to call
     *  EnumClassFactory.newInstance(...). All abstract methods are given
     *  no‑op implementations because the tests never rely on their behaviour.
     * ----------------------------------------------------------------- ***/
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(null, null, null);
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return null; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) { return null; }
    }

    /*** -----------------------------------------------------------------
     *  A thin subclass exposing the protected methods of EnumClassFactory so
     *  that they can be unit‑tested directly.
     * ----------------------------------------------------------------- ***/
    private static class TestableEnumClassFactory extends EnumClassFactory {
        @Override public Enum fromString(Class<?> c, String s) {
            return super.fromString(c, s);
        }

        @Override public String getEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    /*** -----------------------------------------------------------------
     *  1. Public method signatures extracted from EnumClassFactory
     *
     *  public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
     *
     *  (protected) Enum fromString(Class<?> c, String s)
     *  (protected) String getEnumName(JsonObject jObj)
     * ----------------------------------------------------------------- ***/

    /*** -----------------------------------------------------------------
     *  Basic functionality tests for newInstance(...)
     * ----------------------------------------------------------------- ***/

    @Test
    public void testNewInstance_WithEnumNameKey() {
        JsonObject jObj = new JsonObject();
        jObj.put("Enum.name", "ONE");               // the expected enum constant name
        Resolver resolver = new DummyResolver();

        EnumClassFactory factory = new EnumClassFactory();
        Object result = factory.newInstance(TestEnum.class, jObj, resolver);

        assertTrue(result instanceof TestEnum);
        assertEquals(TestEnum.ONE, result);
    }

    @Test
    public void testNewInstance_WithNameKey() {
        JsonObject jObj = new JsonObject();
        jObj.put("name", "TWO");                     // fallback key
        Resolver resolver = new DummyResolver();

        EnumClassFactory factory = new EnumClassFactory();
        Object result = factory.newInstance(TestEnum.class, jObj, resolver);

        assertTrue(result instanceof TestEnum);
        assertEquals(TestEnum.TWO, result);
    }

    @Test
    public void testNewInstance_WithValueString() {
        JsonObject jObj = new JsonObject();
        // No "Enum.name" or "name" entries – we rely on the JsonObject's value.
        jObj.setValue("ONE");
        Resolver resolver = new DummyResolver();

        EnumClassFactory factory = new EnumClassFactory();
        Object result = factory.newInstance(TestEnum.class, jObj, resolver);

        assertTrue(result instanceof TestEnum);
        assertEquals(TestEnum.ONE, result);
    }

    /*** -----------------------------------------------------------------
     *  Edge‑case / exception tests for newInstance(...)
     * ----------------------------------------------------------------- ***/

    @Test(expected = JsonIoException.class)
    public void testNewInstance_NonEnumClassThrows() {
        JsonObject jObj = new JsonObject();
        jObj.put("Enum.name", "ONE");
        Resolver resolver = new DummyResolver();

        EnumClassFactory factory = new EnumClassFactory();
        // String.class is *not* an enum – the factory must reject it.
        factory.newInstance(String.class, jObj, resolver);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_NullNameAndNonStringValueThrows() {
        JsonObject jObj = new JsonObject();
        // No name keys; set a non‑String value.
        jObj.setValue(123);
        Resolver resolver = new DummyResolver();

        EnumClassFactory factory = new EnumClassFactory();
        factory.newInstance(TestEnum.class, jObj, resolver);
    }

    /*** -----------------------------------------------------------------
     *  Tests for the protected helper method fromString(...)
     * ----------------------------------------------------------------- ***/

    @Test
    public void testFromString_ValidEnumConstant() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        Enum result = factory.fromString(TestEnum.class, "TWO");
        assertEquals(TestEnum.TWO, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromString_InvalidEnumConstantThrows() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        // Enum.valueOf throws IllegalArgumentException for unknown constants.
        factory.fromString(TestEnum.class, "THREE");
    }

    /*** -----------------------------------------------------------------
     *  Tests for the protected helper method getEnumName(...)
     * ----------------------------------------------------------------- ***/

    @Test
    public void testGetEnumName_PrefersEnumNameOverName() {
        JsonObject jObj = new JsonObject();
        jObj.put("Enum.name", "ONE");
        jObj.put("name", "TWO"); // should be ignored because Enum.name is present

        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        String name = factory.getEnumName(jObj);
        assertEquals("ONE", name);
    }

    @Test
    public void testGetEnumName_FallsBackToNameWhenEnumNameMissing() {
        JsonObject jObj = new JsonObject();
        jObj.put("name", "TWO");

        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        String name = factory.getEnumName(jObj);
        assertEquals("TWO", name);
    }

    @Test
    public void testGetEnumName_ReturnsNullWhenBothMissing() {
        JsonObject jObj = new JsonObject(); // empty map

        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        String name = factory.getEnumName(jObj);
        assertNull(name);
    }

    /*** -----------------------------------------------------------------
     *  Additional sanity test: when both Enum.name and a value are present,
     *  the Enum.name takes precedence (the factory does not look at the
     *  value field in that case).
     * ----------------------------------------------------------------- ***/

    @Test
    public void testNewInstance_EnumNameTakesPrecedenceOverValue() {
        JsonObject jObj = new JsonObject();
        jObj.put("Enum.name", "TWO");
        jObj.setValue("ONE"); // value would map to ONE, but should be ignored
        Resolver resolver = new DummyResolver();

        EnumClassFactory factory = new EnumClassFactory();
        Object result = factory.newInstance(TestEnum.class, jObj, resolver);

        assertEquals(TestEnum.TWO, result);
    }
}
