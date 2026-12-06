package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.*;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ConvertableFactory}.
 *
 * <p>This test class exercises the public behaviour of {@code ConvertableFactory}
 * without using any external mocking frameworks.  All collaborators
 * ( {@link Resolver}, {@link Converter}, {@link ReadOptions},
 * {@link ReferenceTracker} ) are provided as lightweight concrete test
 * implementations that mimic the minimal contract required by the factory.</p>
 *
 * <p>The tests cover:</p>
 * <ul>
 *   <li>Creating an instance when the {@link JsonObject} contains a direct value
 *       ( {@code jObj.hasValue()} is {@code true} ).</li>
 *   <li>Creating an instance when the {@link JsonObject} does not contain a value,
 *       ensuring that the factory falls back to {@code getType()} and that the
 *       supplied {@link Converter} is invoked correctly.</li>
 *   <li>Verification that {@link ConvertableFactory#resolveReferences(Resolver, JsonObject)}
 *       correctly replaces reference placeholders with the actual objects from the
 *       {@link ReferenceTracker}.</li>
 *   <li>Simple sanity checks for {@code getType()} and {@code isObjectFinal()}.</li>
 * </ul>
 */
public class ConvertableFactoryTest {

    /* ----------------------------------------------------------------------
     *  Minimal test doubles for the library infrastructure
     * ---------------------------------------------------------------------- */

    /** Minimal {@link ReadOptions} – no configuration needed for the tests. */
    private static class TestReadOptions extends ReadOptions {
        public TestReadOptions() { super(); }
    }

    /** Minimal {@link ReferenceTracker}.  It stores a map of reference objects. */
    private static class TestReferenceTracker extends ReferenceTracker {
        private final Map<JsonObject, Object> map = new IdentityHashMap<>();

        public TestReferenceTracker() { super(); }

        @Override
        public Object get(JsonObject ref) {
            return map.get(ref);
        }

        @Override
        public void put(JsonObject ref, Object target) {
            map.put(ref, target);
        }

        @Override
        public boolean contains(JsonObject ref) {
            return map.containsKey(ref);
        }
    }

    /** Simple {@link Converter} implementation that records the arguments it receives. */
    private static class TestConverter implements Converter {
        private final List<Object[]> invocations = new ArrayList<>();

        @Override
        public Object convert(Object source, Class<?> target) {
            invocations.add(new Object[]{source, target});
            // Very simple conversion rules for the purpose of the tests
            if (source instanceof String && target == Integer.class) {
                return Integer.valueOf((String) source);
            }
            if (source instanceof JsonObject && target == Integer.class) {
                // Simulate conversion of a JsonObject to an Integer – just return a constant
                return 999;
            }
            // Default: return the source unchanged
            return source;
        }

        public List<Object[]> getInvocations() {
            return invocations;
        }
    }

    /** Concrete {@link Resolver} used only for the unit‑tests. */
    private static class TestResolver extends Resolver {
        public TestResolver(ReadOptions readOptions,
                            ReferenceTracker references,
                            Converter converter) {
            super(readOptions, references, converter);
        }

        /* ------------------------------------------------------------------
         *  The abstract methods of Resolver are not exercised by the
         *  ConvertableFactory tests, therefore they can be implemented as
         *  no‑ops or simple stubs.
         * ------------------------------------------------------------------ */
        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }

        @Override
        protected void traverseMap(JsonObject jsonObj) { /* no‑op */ }
    }

    /* ----------------------------------------------------------------------
     *  Helper methods to build JsonObject test fixtures
     * ---------------------------------------------------------------------- */

    /** Creates a {@link JsonObject} that holds a raw value (no map entries). */
    private JsonObject jsonObjectWithValue(Object value) {
        JsonObject jo = new JsonObject();
        jo.setValue(value);
        return jo;
    }

    /** Creates a {@link JsonObject} that behaves like a reference holder.
     *
     *  <p>The library marks a {@code JsonObject} as a reference via an internal
     *  flag accessed through {@code isReference()}.  Because that method is
     *  not part of the public API we simulate the behaviour by subclassing
     *  {@code JsonObject} and overriding {@code isReference()} to return
     *  {@code true}.</p>
     */
    private static class ReferenceJsonObject extends JsonObject {
        @Override
        public boolean isReference() {
            return true;
        }
    }

    /** Creates a normal map‑style {@link JsonObject} (no value, but entries). */
    private JsonObject jsonObjectWithEntries(Object... keyValues) {
        JsonObject jo = new JsonObject();
        for (int i = 0; i < keyValues.length; i += 2) {
            jo.put(keyValues[i], keyValues[i + 1]);
        }
        return jo;
    }

    /* ----------------------------------------------------------------------
     *  Actual test cases
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewInstance_WithDirectValue_ConvertsAndReturnsResult() {
        // Arrange
        JsonObject jObj = jsonObjectWithValue("42");                 // hasValue() == true
        TestConverter converter = new TestConverter();
        TestResolver resolver = new TestResolver(new TestReadOptions(),
                                                  new TestReferenceTracker(),
                                                  converter);
        ConvertableFactory<Integer> factory = new ConvertableFactory<>(Integer.class);

        // Act
        Integer result = factory.newInstance(Object.class, jObj, resolver);

        // Assert
        assertEquals(Integer.valueOf(42), result);
        // Verify that the converter was invoked exactly once with the raw value and target type
        List<Object[]> inv = converter.getInvocations();
        assertEquals(1, inv.size());
        assertEquals("42", inv.get(0)[0]);
        assertEquals(Integer.class, inv.get(0)[1]);
    }

    @Test
    public void testNewInstance_WithoutValue_UsesFactoryConversion() {
        // Arrange
        JsonObject jObj = jsonObjectWithEntries("a", "alpha", "b", "beta"); // hasValue() == false
        TestConverter converter = new TestConverter();
        TestResolver resolver = new TestResolver(new TestReadOptions(),
                                                  new TestReferenceTracker(),
                                                  converter);
        ConvertableFactory<Integer> factory = new ConvertableFactory<>(Integer.class);

        // Act
        Integer result = factory.newInstance(Object.class, jObj, resolver);

        // Assert
        // Our TestConverter returns the constant 999 for a JsonObject → Integer conversion
        assertEquals(Integer.valueOf(999), result);
        // The converter should have been called once with the whole JsonObject and the target type
        List<Object[]> inv = converter.getInvocations();
        assertEquals(1, inv.size());
        assertSame(jObj, inv.get(0)[0]);
        assertEquals(Integer.class, inv.get(0)[1]);
    }

    @Test
    public void testResolveReferences_ReplacesReferenceEntries() {
        // Arrange
        // Child object that will act as a reference placeholder
        ReferenceJsonObject refPlaceholder = new ReferenceJsonObject();
        // The real object that the reference should resolve to
        JsonObject actualTarget = jsonObjectWithValue("resolved");

        // Populate the reference tracker so that the resolver can find the real object
        TestReferenceTracker tracker = new TestReferenceTracker();
        tracker.put(refPlaceholder, actualTarget);

        // Build a parent JsonObject that contains the reference placeholder as a value
        JsonObject parent = jsonObjectWithEntries("child", refPlaceholder, "other", "value");

        TestConverter converter = new TestConverter(); // not used in this test
        TestResolver resolver = new TestResolver(new TestReadOptions(),
                                                  tracker,
                                                  converter);
        ConvertableFactory<String> factory = new ConvertableFactory<>(String.class);

        // Act
        // Directly invoke the private resolveReferences method via reflection
        try {
            java.lang.reflect.Method m = ConvertableFactory.class
                    .getDeclaredMethod("resolveReferences", Resolver.class, JsonObject.class);
            m.setAccessible(true);
            m.invoke(factory, resolver, parent);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // Assert
        // After resolution, the entry under key "child" must be the actualTarget object
        assertSame(actualTarget, parent.get("child"));
        // Non‑reference entries must stay untouched
        assertEquals("value", parent.get("other"));
    }

    @Test
    public void testGetType_ReturnsConstructorSuppliedClass() {
        ConvertableFactory<List> factory = new ConvertableFactory<>(ArrayList.class);
        assertEquals(ArrayList.class, factory.getType());
    }

    @Test
    public void testIsObjectFinal_AlwaysTrue() {
        ConvertableFactory<Object> factory = new ConvertableFactory<>(Object.class);
        assertTrue(factory.isObjectFinal());
    }
}
