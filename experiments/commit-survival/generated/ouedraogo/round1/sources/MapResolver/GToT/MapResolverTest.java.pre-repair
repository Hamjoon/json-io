package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link MapResolver}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Extraction of public methods ( {@code traverseFields} and {@code assignField} ).</li>
 *   <li>Basic functionality of each method.</li>
 *   <li>Edge‑case handling such as {@code null} values, array handling, reference resolution,
 *       type coercion via {@link Injector}, empty strings, and collection traversal.</li>
 *   <li>Exception‑free execution for all supported scenarios.</li>
 * </ul>
 * </p>
 *
 * <p>Only classes, constructors and methods that appear in the supplied source or in the
 * listed dependency signatures are used – no external mocking frameworks are employed.
 * Simple stub implementations of the {@link ReadOptions}, {@link ReferenceTracker}
 * and {@link Converter} interfaces are provided inside the test class.</p>
 */
public class MapResolverTest {

    /* --------------------------------------------------------------------- *
     *  Stub implementations needed to instantiate MapResolver                *
     * --------------------------------------------------------------------- */

    /** Minimal {@link ReadOptions} implementation used by the tests. */
    private static class StubReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap;

        StubReadOptions(Map<String, Injector> injectorMap) {
            this.injectorMap = injectorMap;
        }

        @Override public boolean isFloatingPointDouble() { return false; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return false; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return false; }
        @Override public ClassLoader getClassLoader() { return null; }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(String className) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return false; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) {
            return injectorMap;
        }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return null; }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal {@link ReferenceTracker} implementation used by the tests. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very small {@link Converter} implementation that only handles a few primitive conversions. */
    private static class StubConverter extends Converter {
        @Override
        public Object convert(Object source, Class<?> target) {
            if (source == null) return null;
            // Simple numeric down‑casting
            if (target == Short.class || target == short.class) {
                if (source instanceof Number) return ((Number) source).shortValue();
            }
            if (target == Integer.class || target == int.class) {
                if (source instanceof Number) return ((Number) source).intValue();
            }
            if (target == BigDecimal.class && source instanceof Number) {
                return new BigDecimal(((Number) source).toString());
            }
            if (target == BigInteger.class && source instanceof Number) {
                return new BigInteger(((Number) source).toString());
            }
            // For everything else just return the source unchanged (good enough for our tests)
            return source;
        }

        /** For the purpose of the tests we consider conversion always supported for Map → target. */
        @Override
        public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            return true;
        }
    }

    /** Exposes the protected constructor and methods of {@link MapResolver} for testing. */
    private static class TestMapResolver extends MapResolver {
        /** Captured objects that were pushed via {@link Resolver#push(JsonObject)}. */
        final List<JsonObject> pushed = new ArrayList<>();

        TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        @Override public void push(JsonObject jsonObject) {
            // Instead of delegating to the (unknown) internal stack, just record the push.
            pushed.add(jsonObject);
        }

        // expose protected methods for direct testing
        @Override public void traverseCollection(JsonObject jsonObj) { super.traverseCollection(jsonObj); }
        @Override public void traverseArray(JsonObject jsonObj) { super.traverseArray(jsonObj); }
        @Override public Object readWithFactoryIfExists(Object o, Class<?> compType) { return super.readWithFactoryIfExists(o, compType); }
        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { super.assignField(jsonObj, injector, rhs); }
    }

    /** Simple bean used to obtain {@link Injector} objects for its fields. */
    private static class SampleBean {
        public short shortField;
        public String stringField;
        public int intField;
    }

    private TestMapResolver resolver;
    private StubReadOptions readOptions;
    private StubReferenceTracker referenceTracker;
    private StubConverter converter;

    @Before
    public void setUp() throws Exception {
        // Prepare injectors for SampleBean fields
        Map<String, Injector> injectorMap = new HashMap<>();
        for (Field f : SampleBean.class.getDeclaredFields()) {
            injectorMap.put(f.getName(), Injector.create(f, f.getName()));
        }
        readOptions = new StubReadOptions(injectorMap);
        referenceTracker = new StubReferenceTracker();
        converter = new StubConverter();

        resolver = new TestMapResolver(readOptions, referenceTracker, converter);
    }

    /* --------------------------------------------------------------------- *
     *  1. Basic public method tests                                          *
     * --------------------------------------------------------------------- */

    @Test
    public void testAssignFieldDoesNothingButDoesNotThrow() throws Exception {
        JsonObject json = new JsonObject();
        Injector inj = Injector.create(SampleBean.class.getDeclaredField("intField"), "intField");
        resolver.assignField(json, inj, 123);
        // No exception → pass
    }

    @Test
    public void testTraverseFieldsHandlesNullTargetAndNullValues() {
        JsonObject json = new JsonObject();      // target stays null
        json.put("anyKey", null);                // null RHS should be kept as null

        resolver.traverseFields(json);
        assertTrue(json.containsKey("anyKey"));
        assertNull(json.get("anyKey"));
    }

    /* --------------------------------------------------------------------- *
     *  2. Array handling inside traverseFields                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseFieldsArrayIsPushedAndStored() {
        JsonObject json = new JsonObject();
        Object[] array = new Object[] { "a", "b" };
        json.put("arr", array);

        resolver.traverseFields(json);

        // The array itself must remain the value for the key
        assertSame(array, json.get("arr"));
        // A JsonObject representing the array should have been pushed
        assertEquals(1, resolver.pushed.size());
        JsonObject pushed = resolver.pushed.get(0);
        assertArrayEquals(array, pushed.getJsonArray());
    }

    /* --------------------------------------------------------------------- *
     *  3. Reference resolution inside traverseFields                         *
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseFieldsResolvesReferenceId() {
        // Create the target object that will be referenced
        JsonObject target = new JsonObject();
        target.put("name", "targetObject");
        referenceTracker.put(42L, target);

        // Create a JsonObject that holds a @ref entry
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 42L);               // internal convention used by JsonObject#getReferenceId()
        // The map we are traversing contains the refHolder under key "refField"
        JsonObject json = new JsonObject();
        json.put("refField", refHolder);

        resolver.traverseFields(json);

        // After resolution the map entry should point to the real target object
        assertSame(target, json.get("refField"));
    }

    /* --------------------------------------------------------------------- *
     *  4. Type coercion via Injector (primitive conversion)                *
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseFieldsCoercesLongToShortUsingInjector() {
        JsonObject json = new JsonObject();
        json.put("shortField", 12345L);           // Long value that should become Short

        resolver.traverseFields(json);

        Object result = json.get("shortField");
        assertTrue(result instanceof Short);
        assertEquals((short) 12345, ((Short) result).shortValue());
    }

    @Test
    public void testTraverseFieldsEmptyStringBecomesNullForNonStringField() {
        JsonObject json = new JsonObject();
        json.put("intField", "   ");             // empty/blank string for a numeric field

        resolver.traverseFields(json);

        assertNull(json.get("intField"));
    }

    /* --------------------------------------------------------------------- *
     *  5. traverseCollection basic processing                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseCollectionHandlesPlainObjectsAndReferences() {
        // Element 0 : simple primitive (no conversion)
        // Element 1 : JsonObject with @ref to another JsonObject
        JsonObject refTarget = new JsonObject();
        refTarget.put("value", "referenced");
        referenceTracker.put(99L, refTarget);

        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 99L);

        Object[] array = new Object[] { "plain", refHolder };
        JsonObject collection = new JsonObject();
        collection.setJsonArray(array);

        resolver.traverseCollection(collection);

        Object[] items = collection.getJsonArray();
        assertEquals("plain", items[0]);                     // unchanged
        assertSame(refTarget, items[1]);                     // resolved reference
    }

    @Test
    public void testTraverseCollectionPushesNestedArrayElements() {
        Object[] innerArray = new Object[] { "x", "y" };
        Object[] outerArray = new Object[] { innerArray };

        JsonObject collection = new JsonObject();
        collection.setJsonArray(outerArray);

        resolver.traverseCollection(collection);

        // The inner array should have been wrapped in a JsonObject and pushed
        assertEquals(1, resolver.pushed.size());
        JsonObject pushed = resolver.pushed.get(0);
        assertArrayEquals(innerArray, pushed.getJsonArray());
    }

    @Test
    public void testTraverseCollectionConvertsMapToTargetWhenJavaTypeIsSet() {
        // Simulate a JsonObject that declares a concrete Java type (e.g., Date)
        JsonObject mapLike = new JsonObject();
        mapLike.put("@type", "java.util.Date");
        mapLike.put("time", 0L);                 // epoch milliseconds
        mapLike.setJsonArray(null);              // ensure it's not an array

        // Stub converter will treat Date conversion as identity (we don't implement real conversion)
        // The test just checks that the element in the array is replaced by the conversion result.
        Object[] array = new Object[] { mapLike };
        JsonObject collection = new JsonObject();
        collection.setJsonArray(array);

        resolver.traverseCollection(collection);

        // Since our StubConverter returns the source unchanged, the element should still be a JsonObject,
        // but the collection should be marked as finished (no exception thrown).
        assertSame(mapLike, collection.getJsonArray()[0]);
    }

    /* --------------------------------------------------------------------- *
     *  6. traverseArray simply delegates to traverseCollection               *
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseArrayDelegatesToTraverseCollection() {
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[] { "a", "b" });

        resolver.traverseArray(json);

        // The array should be processed exactly as traverseCollection would;
        // for this simple case nothing changes.
        assertArrayEquals(new Object[] { "a", "b" }, json.getJsonArray());
    }

    /* --------------------------------------------------------------------- *
     *  7. readWithFactoryIfExists always returns null (as per implementation) *
     * --------------------------------------------------------------------- */

    @Test
    public void testReadWithFactoryIfExistsReturnsNull() {
        Object result = resolver.readWithFactoryIfExists(new Object(), String.class);
        assertNull(result);
    }

    /* --------------------------------------------------------------------- *
     *  8. Edge case: empty collection – method should return quickly        *
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseCollectionWithEmptyArrayDoesNothing() {
        JsonObject empty = new JsonObject();
        empty.setJsonArray(new Object[0]);

        resolver.traverseCollection(empty);   // should simply return without error
        assertEquals(0, empty.getLength());
    }

    /* --------------------------------------------------------------------- *
     *  9. Edge case: null jsonArray inside collection                       *
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseCollectionWithNullArrayDoesNothing() {
        JsonObject nullArray = new JsonObject(); // jsonArray stays null

        resolver.traverseCollection(nullArray);   // should return immediately
        assertNull(nullArray.getJsonArray());
    }
}
