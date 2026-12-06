package com.cedarsoftware.io;
import com.cedarsoftware.io.Resolver.Missingfields;
import com.cedarsoftware.io.Resolver.UnresolvedReference;


import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link Resolver}.
 *
 * The tests cover:
 * 1. Extraction of all public methods and a basic test for each.
 * 2. Edge‑case and exception handling scenarios.
 * 3. Integration of the tests into a single, executable test class.
 *
 * Because {@code Resolver} is abstract, a minimal concrete subclass
 * {@code TestResolver} is provided that implements the abstract methods
 * with no‑op behaviour suitable for the unit tests.
 */
public class ResolverTest {

    /* --------------------------------------------------------------------- */
    /* Helper / stub implementations                                           */
    /* --------------------------------------------------------------------- */

    /** Simple {@link ReadOptions} stub – returns safe defaults. */
    private static class StubReadOptions implements ReadOptions {
        @Override public boolean isFloatingPointDouble() { return false; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return false; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return false; }
        @Override public ClassLoader getClassLoader() { return Thread.currentThread().getContextClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(String className) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Very small {@link ReferenceTracker} implementation used only for tests. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal {@link Converter} that simply returns the supplied value
     *  (or casts it when a primitive wrapper is required). */
    private static class IdentityConverter extends Converter {
        @Override
        public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            // Support everything for the purpose of these tests.
            return true;
        }

        @Override
        public Object convert(Object source, Class<?> target) {
            // Primitive wrappers need an explicit cast.
            if (target.isPrimitive()) {
                // Autoboxing via wrapper classes.
                if (target == int.class) return ((Number) source).intValue();
                if (target == long.class) return ((Number) source).longValue();
                if (target == double.class) return ((Number) source).doubleValue();
                if (target == float.class) return ((Number) source).floatValue();
                if (target == short.class) return ((Number) source).shortValue();
                if (target == byte.class) return ((Number) source).byteValue();
                if (target == boolean.class) return source;
                if (target == char.class) return source;
            }
            return source;
        }
    }

    /** Concrete subclass of {@link Resolver} with no‑op abstract method implementations. */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override public void traverseFields(JsonObject jsonObj) {
            // No‑op – sufficient for the tests that do not require field population.
        }

        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null; // No factory support in tests.
        }

        @Override protected void traverseCollection(JsonObject jsonObj) {
            // No‑op – collection handling is not exercised in these unit tests.
        }

        @Override protected void traverseArray(JsonObject jsonObj) {
            // No‑op – array handling is not exercised in these unit tests.
        }

        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // No‑op – field assignment is not needed for the current test suite.
        }
    }

    private TestResolver resolver;
    private StubReadOptions readOptions;
    private StubReferenceTracker referenceTracker;
    private IdentityConverter converter;

    @Before
    public void setUp() {
        readOptions = new StubReadOptions();
        referenceTracker = new StubReferenceTracker();
        converter = new IdentityConverter();
        resolver = new TestResolver(readOptions, referenceTracker, converter);
    }

    /* --------------------------------------------------------------------- */
    /* 1. Public getter methods                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetReadOptions() {
        assertSame("getReadOptions should return the instance supplied to the constructor",
                readOptions, resolver.getReadOptions());
    }

    @Test
    public void testGetReferences() {
        assertSame("getReferences should return the instance supplied to the constructor",
                referenceTracker, resolver.getReferences());
    }

    @Test
    public void testGetConverter() {
        assertSame("getConverter should return the instance supplied to the constructor",
                converter, resolver.getConverter());
    }

    /* --------------------------------------------------------------------- */
    /* 2. toJavaObjects – basic behaviour & reference handling                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToJavaObjects_NullRootObject() {
        assertNull("toJavaObjects should return null when root object is null", resolver.toJavaObjects(null, null));
    }

    @Test
    public void testToJavaObjects_ReferenceResolution() {
        // Create a JsonObject that is a reference.
        JsonObject ref = new JsonObject();
        // Simulate @ref handling – the ReferenceTracker will map id 1L -> targetObj.
        JsonObject target = new JsonObject();
        target.setTarget("resolved");
        referenceTracker.put(1L, target);

        // Mark the ref as a reference and give it the id.
        // The actual JsonObject API for marking a reference is not public,
        // so we use reflection to set the private fields used by Resolver.
        try {
            Field isReference = JsonObject.class.getDeclaredField("isReference");
            isReference.setAccessible(true);
            isReference.setBoolean(ref, true);

            Field refId = JsonObject.class.getDeclaredField("refId");
            refId.setAccessible(true);
            refId.setLong(ref, 1L);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // The resolver should follow the reference and return the target's value.
        Object result = resolver.toJavaObjects(ref, String.class);
        assertEquals("resolved", result);
    }

    @Test
    public void testToJavaObjects_CreateInstanceWhenTargetIsNull() {
        JsonObject root = new JsonObject();
        // Set type hint to Integer.class and a simple value.
        try {
            Field javaType = JsonObject.class.getDeclaredField("javaType");
            javaType.setAccessible(true);
            javaType.set(root, Integer.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        root.setValue(123);

        Integer value = resolver.toJavaObjects(root, Integer.class);
        assertEquals(Integer.valueOf(123), value);
    }

    /* --------------------------------------------------------------------- */
    /* 3. traverseJsonObject – ensures stack processing and visited handling   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTraverseJsonObject_SimpleObject() {
        JsonObject root = new JsonObject();
        // Hint type = String.class, value = "hello"
        try {
            Field javaType = JsonObject.class.getDeclaredField("javaType");
            javaType.setAccessible(true);
            javaType.set(root, String.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        root.setValue("hello");

        String result = resolver.traverseJsonObject(root);
        assertEquals("hello", result);
        // After traversal the root should be marked as finished.
        assertTrue("Root JsonObject should be marked finished after traversal",
                (Boolean) getPrivateField(root, "isFinished"));
    }

    /* --------------------------------------------------------------------- */
    /* 4. traverseSpecificType – each branch (array, collection, map, other)   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTraverseSpecificType_ArrayBranch() throws Exception {
        JsonObject arrayObj = new JsonObject();
        // Mark as array
        setPrivateField(arrayObj, "isArray", true);
        resolver.traverseSpecificType(arrayObj);
        // No exception = pass – the concrete implementation is a no‑op.
    }

    @Test
    public void testTraverseSpecificType_CollectionBranch() throws Exception {
        JsonObject collObj = new JsonObject();
        setPrivateField(collObj, "isCollection", true);
        resolver.traverseSpecificType(collObj);
    }

    @Test
    public void testTraverseSpecificType_MapBranch() throws Exception {
        JsonObject mapObj = new JsonObject();
        setPrivateField(mapObj, "isMap", true);
        resolver.traverseSpecificType(mapObj);
    }

    @Test
    public void testTraverseSpecificType_OtherBranch_WithFactoryReturningNull() throws Exception {
        JsonObject other = new JsonObject();
        // No special flags; factory will return null, so traverseFields is invoked (no‑op).
        resolver.traverseSpecificType(other);
    }

    /* --------------------------------------------------------------------- */
    /* 5. getSealedSupplier – simple getter                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSealedSupplier() {
        SealedSupplier ss = resolver.getSealedSupplier();
        assertNotNull(ss);
        // The default supplier returns false until it is sealed.
        assertFalse(ss.get());
        // Seal it via cleanup and verify that it now returns true.
        resolver.cleanup();
        assertTrue(ss.get());
    }

    /* --------------------------------------------------------------------- */
    /* 6. push – verifies that the object is added to the internal stack       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPushAddsToStack() throws Exception {
        JsonObject obj = new JsonObject();
        resolver.push(obj);
        Deque<JsonObject> stack = (Deque<JsonObject>) getPrivateField(resolver, "stack");
        assertEquals(obj, stack.peek());
    }

    /* --------------------------------------------------------------------- */
    /* 7. valueToTarget – conversion of primitive wrappers and arrays          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testValueToTarget_PrimitiveWrapper() throws Exception {
        JsonObject jo = new JsonObject();
        setPrivateField(jo, "javaType", int.class);
        jo.setValue(42);
        boolean converted = resolver.valueToTarget(jo);
        assertTrue("Conversion should succeed for primitive wrapper", converted);
        assertEquals(42, jo.getTarget());
    }

    @Test
    public void testValueToTarget_ConvertableArray() throws Exception {
        JsonObject jo = new JsonObject();
        setPrivateField(jo, "javaType", int[].class);
        jo.setJsonArray(new Object[]{1, 2, 3});
        boolean converted = resolver.valueToTarget(jo);
        assertTrue("Array conversion should succeed", converted);
        int[] arr = (int[]) jo.getTarget();
        assertArrayEquals(new int[]{1, 2, 3}, arr);
    }

    @Test
    public void testValueToTarget_NonConvertableType() throws Exception {
        JsonObject jo = new JsonObject();
        setPrivateField(jo, "javaType", ResolverTest.class); // a type not in convertableValues
        jo.setValue("ignored");
        boolean converted = resolver.valueToTarget(jo);
        assertFalse("Conversion should fail for non‑convertable type", converted);
    }

    @Test(expected = JsonIoException.class)
    public void testValueToTarget_ConversionExceptionIsWrapped() throws Exception {
        // Create a converter that deliberately throws.
        Converter badConverter = new Converter() {
            @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target) { return true; }
            @Override public Object convert(Object source, Class<?> target) { throw new RuntimeException("boom"); }
        };
        TestResolver badResolver = new TestResolver(readOptions, referenceTracker, badConverter);
        JsonObject jo = new JsonObject();
        setPrivateField(jo, "javaType", int.class);
        jo.setValue(5);
        badResolver.valueToTarget(jo); // should wrap RuntimeException into JsonIoException
    }

    /* --------------------------------------------------------------------- */
    /* 8. isConvertable – positive and negative cases                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsConvertable_Positive() {
        assertTrue("int class name should be convertable", resolver.isConvertable(int.class));
        assertTrue("java.lang.String should be convertable", resolver.isConvertable(String.class));
    }

    @Test
    public void testIsConvertable_Negative() {
        assertFalse("ResolverTest class should NOT be convertable", resolver.isConvertable(ResolverTest.class));
    }

    /* --------------------------------------------------------------------- */
    /* 9. createJavaFromJson – handling of Object[] and JsonObject wrappers    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateJavaFromJson_ObjectArrayWrapsInJsonObject() throws Exception {
        Object[] arr = new Object[]{"a", "b"};
        Object result = resolver.createJavaFromJson(arr);
        // The method returns the original array, but also pushes a JsonObject onto the stack.
        assertSame(arr, result);
        Deque<JsonObject> stack = (Deque<JsonObject>) getPrivateField(resolver, "stack");
        JsonObject wrapper = stack.peek();
        assertNotNull("A JsonObject wrapper should have been pushed for an Object[]", wrapper);
        assertArrayEquals(arr, (Object[]) wrapper.getJsonArray());
        assertSame(arr, wrapper.getTarget());
    }

    @Test
    public void testCreateJavaFromJson_JsonObjectCreatesInstance() throws Exception {
        JsonObject jo = new JsonObject();
        // Set javaType to String.class and give a value.
        setPrivateField(jo, "javaType", String.class);
        jo.setValue("testString");
        Object result = resolver.createJavaFromJson(jo);
        assertEquals("testString", result);
        // The JsonObject itself should have been pushed onto the stack.
        Deque<JsonObject> stack = (Deque<JsonObject>) getPrivateField(resolver, "stack");
        assertSame(jo, stack.peek());
    }

    @Test
    public void testCreateJavaFromJson_PrimitiveIsReturnedUnchanged() {
        Integer primitive = 7;
        Object result = resolver.createJavaFromJson(primitive);
        assertSame("Primitive (or boxed) values are returned unchanged", primitive, result);
    }

    /* --------------------------------------------------------------------- */
    /* 10. cleanup – verifies that internal collections are cleared and that   */
    /*     the sealed supplier is sealed.                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCleanupResetsInternalState() throws Exception {
        // Populate a few internal collections.
        resolver.unresolvedRefs.add(new UnresolvedReference(new JsonObject(), "field", 1L));
        resolver.prettyMaps.add(new Object[]{new JsonObject(), new Object[0], new Object[0]});
        resolver.missingFields.add(new Missingfields(this, "field", "value"));
        resolver.stack.push(new JsonObject());
        resolver.visited.put(new JsonObject(), null);
        resolver.references.put(1L, new JsonObject());

        resolver.cleanup();

        assertTrue("unresolvedRefs should be empty after cleanup", resolver.unresolvedRefs.isEmpty());
        assertTrue("prettyMaps should be empty after cleanup", resolver.prettyMaps.isEmpty());
        assertTrue("missingFields should be empty after cleanup", resolver.missingFields.isEmpty());
        assertTrue("stack should be empty after cleanup", resolver.stack.isEmpty());
        assertTrue("visited map should be empty after cleanup", resolver.visited.isEmpty());
        assertNull("references should be null after cleanup", getPrivateField(resolver, "references"));
        assertNull("readOptions should be null after cleanup", getPrivateField(resolver, "readOptions"));
        assertTrue("sealedSupplier should be sealed after cleanup", resolver.getSealedSupplier().get());
    }

    /* --------------------------------------------------------------------- */
    /* Utility reflection helpers used in the test suite                        */
    /* --------------------------------------------------------------------- */

    /** Helper to set a private field via reflection. */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to retrieve a private field via reflection. */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
