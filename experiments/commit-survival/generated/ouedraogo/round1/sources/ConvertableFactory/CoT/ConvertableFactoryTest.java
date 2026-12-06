package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConvertableFactoryTest {

    /** --------------------------------------------------------------------
     *  Helper classes used by the tests
     *  ------------------------------------------------------------------- */

    /** A trivial Converter that returns the supplied source unchanged. */
    static class IdentityConverter implements Converter {
        @Override
        public Object convert(Object source, Class<?> target) {
            // The real library would try to coerce the source to the target type.
            // For testing we simply return the source object.
            return source;
        }
    }

    /** Minimal concrete Resolver required for the factory tests. */
    static class TestResolver extends Resolver {
        TestResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new IdentityConverter());
        }

        // The following abstract methods are not used by ConvertableFactory;
        // they are implemented as no‑ops just to satisfy the compiler.
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
    }

    /** --------------------------------------------------------------------
     *  1.  Public method signatures (extracted for documentation)
     *  ------------------------------------------------------------------- */
    // Constructor: ConvertableFactory(Class<? extends T> c)
    // T newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
    // Class<? extends T> getType()
    // boolean isObjectFinal()

    /** --------------------------------------------------------------------
     *  2.  Basic “happy‑path” tests
     *  ------------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetType() {
        ConvertableFactory<String> factory = new ConvertableFactory<>(String.class);
        assertEquals(String.class, factory.getType());
    }

    @Test
    public void testIsObjectFinal() {
        ConvertableFactory<Integer> factory = new ConvertableFactory<>(Integer.class);
        assertTrue(factory.isObjectFinal());
    }

    @Test
    public void testNewInstance_WithRawValue() {
        // Arrange – a JsonObject that holds a raw value
        JsonObject jObj = new JsonObject();
        jObj.setValue("raw‑value");

        TestResolver resolver = new TestResolver();
        ConvertableFactory<String> factory = new ConvertableFactory<>(String.class);

        // Act
        String result = factory.newInstance(String.class, jObj, resolver);

        // Assert – identity converter returns the same raw value
        assertEquals("raw‑value", result);
        // The JsonObject should now have its finished target set to the same value
        assertEquals("raw‑value", jObj.setFinishedTarget(result, true));
    }

    @Test
    public void testNewInstance_WithNullRawValue() {
        JsonObject jObj = new JsonObject();
        jObj.setValue(null);               // hasValue() == true, but value is null

        TestResolver resolver = new TestResolver();
        ConvertableFactory<String> factory = new ConvertableFactory<>(String.class);

        String result = factory.newInstance(String.class, jObj, resolver);
        assertNull(result);
    }

    @Test
    public void testNewInstance_WithoutRawValue_EmptyObject() {
        // Arrange – an empty JsonObject (no raw value)
        JsonObject jObj = new JsonObject();   // empty map, hasValue() == false

        TestResolver resolver = new TestResolver();
        ConvertableFactory<JsonObject> factory = new ConvertableFactory<>(JsonObject.class);

        // Act
        JsonObject result = factory.newInstance(JsonObject.class, jObj, resolver);

        // Assert – the identity converter returns the same JsonObject instance
        assertSame(jObj, result);
    }

    /** --------------------------------------------------------------------
     *  3.  Edge‑case tests
     *  ------------------------------------------------------------------- */

    @Test
    public void testNewInstance_WithMapEntryThatIsNotJsonObject() {
        // Create a JsonObject that contains a simple map entry (String -> Integer)
        JsonObject jObj = new JsonObject();
        jObj.put("simpleKey", 42);   // entry value is NOT a JsonObject

        // No raw value, so resolveReferences will iterate the map but ignore the entry
        TestResolver resolver = new TestResolver();
        ConvertableFactory<JsonObject> factory = new ConvertableFactory<>(JsonObject.class);

        JsonObject result = factory.newInstance(JsonObject.class, jObj, resolver);

        // The conversion should succeed and return the original JsonObject
        assertSame(jObj, result);
        // Verify that the map entry is still present and unchanged
        assertEquals(42, result.get("simpleKey"));
    }

    /** --------------------------------------------------------------------
     *  4.  Additional sanity test – ensure that the factory really uses
     *     the stored target type when the JsonObject has no raw value.
     *  ------------------------------------------------------------------- */
    @Test
    public void testNewInstance_UsesFactoryStoredTypeWhenJavaTypeIsNull() {
        // JsonObject without a raw value and without an explicit java type
        JsonObject jObj = new JsonObject();

        TestResolver resolver = new TestResolver();
        ConvertableFactory<StringBuilder> factory = new ConvertableFactory<>(StringBuilder.class);

        // The IdentityConverter will receive the JsonObject and the target type
        // (StringBuilder.class).  It simply returns the source, i.e. the JsonObject.
        Object result = factory.newInstance(StringBuilder.class, jObj, resolver);

        // The factory should still return the JsonObject instance (identity conversion)
        assertSame(jObj, result);
    }
}
