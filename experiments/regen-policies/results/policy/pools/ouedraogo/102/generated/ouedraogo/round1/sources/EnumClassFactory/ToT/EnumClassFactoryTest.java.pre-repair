package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.List;
import java.util.Set;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class EnumClassFactoryTest {

    /** Simple enum used for all test scenarios. */
    private enum TestEnum {
        ONE,
        TWO,
        THREE
    }

    /**
     * Minimal concrete Resolver implementation – the factory never touches any
     * Resolver behaviour, so all abstract methods can be no‑ops.  The protected
     * constructor of {@link Resolver} accepts null arguments, which is sufficient
     * for our purposes.
     */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(null, null, null);
        }

        @Override public void traverseFields(JsonObject jsonObj) { }
        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) { }
        @Override protected void traverseArray(JsonObject jsonObj) { }
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) { return null; }
    }

    /**
     * Helper subclass that makes the protected methods of {@link EnumClassFactory}
     * visible for direct testing.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {
        @Override public Enum fromString(Class<?> c, String s) {
            return super.fromString(c, s);
        }

        @Override public String getEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    private final DummyResolver resolver = new DummyResolver();
    private final TestableEnumClassFactory factory = new TestableEnumClassFactory();

    /** --------------------------------------------------------------------- *
     *  newInstance() – happy path: the JsonObject contains the legacy key
     *  "Enum.name". The factory must return the matching enum constant.
     *  --------------------------------------------------------------------- */
    @Test
    public void testNewInstance_WithEnumNameField() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "ONE");               // legacy field
        Object result = factory.newInstance(TestEnum.class, json, resolver);
        assertTrue(result instanceof TestEnum);
        assertEquals(TestEnum.ONE, result);
    }

    /** --------------------------------------------------------------------- *
     *  newInstance() – happy path: the JsonObject contains the newer key
     *  "name". The factory must return the matching enum constant.
     *  --------------------------------------------------------------------- */
    @Test
    public void testNewInstance_WithNameField() {
        JsonObject json = new JsonObject();
        json.put("name", "TWO");
        Object result = factory.newInstance(TestEnum.class, json, resolver);
        assertEquals(TestEnum.TWO, result);
    }

    /** --------------------------------------------------------------------- *
     *  newInstance() – happy path: no explicit name fields, but the JsonObject
     *  holds a plain String value (via setValue).  The factory should resolve
     *  the enum from that value.
     *  --------------------------------------------------------------------- */
    @Test
    public void testNewInstance_WithValueString() {
        JsonObject json = new JsonObject();
        json.setValue("THREE");                     // raw value, not a map entry
        Object result = factory.newInstance(TestEnum.class, json, resolver);
        assertEquals(TestEnum.THREE, result);
    }

    /** --------------------------------------------------------------------- *
     *  newInstance() – error path: the supplied class is not an enum.  The
     *  factory must throw {@link JsonIoException}.
     *  --------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testNewInstance_WithNonEnumClass() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "ONE");
        factory.newInstance(String.class, json, resolver); // String is not an enum
    }

    /** --------------------------------------------------------------------- *
     *  newInstance() – error path: map contains no recognizable name field and
     *  the raw value is not a String (e.g., an Integer).  Expect an exception.
     *  --------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testNewInstance_WithInvalidValueType() {
        JsonObject json = new JsonObject();
        json.setValue(100);                         // not a String
        factory.newInstance(TestEnum.class, json, resolver);
    }

    /** --------------------------------------------------------------------- *
     *  fromString() – direct invocation on a valid enum class.  The method is
     *  protected; the Testable subclass makes it public for the test.
     *  --------------------------------------------------------------------- */
    @Test
    public void testFromString_Valid() {
        Enum<?> e = factory.fromString(TestEnum.class, "TWO");
        assertEquals(TestEnum.TWO, e);
    }

    /** --------------------------------------------------------------------- *
     *  fromString() – invalid enum constant name should cause the standard
     *  IllegalArgumentException from {@link Enum#valueOf}.
     *  --------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testFromString_InvalidConstant() {
        factory.fromString(TestEnum.class, "NON_EXISTENT");
    }

    /** --------------------------------------------------------------------- *
     *  getEnumName() – prefers the legacy key "Enum.name" over "name" when both
     *  are present.
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetEnumName_PrefersEnumNameOverName() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "ONE");
        json.put("name", "TWO");
        String name = factory.getEnumName(json);
        assertEquals("ONE", name);
    }

    /** --------------------------------------------------------------------- *
     *  getEnumName() – falls back to "name" when "Enum.name" is absent.
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetEnumName_FallbackToName() {
        JsonObject json = new JsonObject();
        json.put("name", "THREE");
        String name = factory.getEnumName(json);
        assertEquals("THREE", name);
    }

    /** --------------------------------------------------------------------- *
     *  getEnumName() – returns null when neither key is present.
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetEnumName_NoKeyReturnsNull() {
        JsonObject json = new JsonObject(); // empty map
        assertNull(factory.getEnumName(json));
    }
}
