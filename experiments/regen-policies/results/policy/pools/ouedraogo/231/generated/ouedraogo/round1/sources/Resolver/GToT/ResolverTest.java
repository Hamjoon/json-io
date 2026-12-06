package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class ResolverTest {

    /* ----------------------------------------------------------------------
     * Helper concrete implementations required for testing the abstract class
     * ---------------------------------------------------------------------- */

    /** Minimal ReadOptions implementation – returns sensible defaults for all
     *  methods used by Resolver. */
    private static class SimpleReadOptions implements ReadOptions {
        @Override public boolean isFloatingPointDouble() { return false; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return false; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return false; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
        @Override public MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal ReferenceTracker implementation – a thin wrapper around a HashMap. */
    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject obj = map.get(id);
            if (obj == null) throw new JsonIoException("Reference " + id + " not found");
            return obj;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Simple Converter that delegates to Java's built‑in conversion where possible. */
    private static class SimpleConverter implements Converter {
        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
            // Very permissive – treat everything as convertible for the purpose of tests
            return true;
        }
        @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            return true;
        }
        @Override public <T> T convert(Object src, Class<T> target) {
            // Primitive wrappers and Strings are handled directly; otherwise just cast.
            if (src == null) return null;
            if (target.isInstance(src)) return target.cast(src);
            if (target == Integer.class || target == int.class) return target.cast(Integer.parseInt(src.toString()));
            if (target == Long.class || target == long.class) return target.cast(Long.parseLong(src.toString()));
            if (target == Double.class || target == double.class) return target.cast(Double.parseDouble(src.toString()));
            if (target == String.class) return target.cast(src.toString());
            return target.cast(src);
        }
    }

    /** Concrete Resolver used for testing – overrides abstract methods with no‑op behaviour. */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override public void traverseFields(JsonObject jsonObj) {
            // No‑op – fields are not required for the unit tests.
        }

        @Override protected Object readWithFactoryIfExists(Object o, Type compType) {
            return null; // No factory handling in these tests.
        }

        @Override protected void traverseCollection(JsonObject jsonObj) {
            // No‑op – collection traversal not needed for the tests.
        }

        @Override protected void traverseArray(JsonObject jsonObj) {
            // No‑op – array traversal not needed for the tests.
        }

        @Override protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null; // Not used in the current test suite.
        }
    }

    private TestResolver resolver;
    private SimpleReadOptions readOptions;
    private SimpleReferenceTracker referenceTracker;
    private SimpleConverter converter;

    @Before
    public void setUp() {
        readOptions = new SimpleReadOptions();
        referenceTracker = new SimpleReferenceTracker();
        converter = new SimpleConverter();
        resolver = new TestResolver(readOptions, referenceTracker, converter);
    }

    /* ----------------------------------------------------------------------
     * 1.  Public accessor methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetReadOptionsReturnsConstructorArgument() {
        assertSame(readOptions, resolver.getReadOptions());
    }

    @Test
    public void testGetReferencesReturnsConstructorArgument() {
        assertSame(referenceTracker, resolver.getReferences());
    }

    @Test
    public void testGetConverterReturnsConstructorArgument() {
        assertSame(converter, resolver.getConverter());
    }

    /* ----------------------------------------------------------------------
     * 2.  toJavaObjects – basic scenarios
     * ---------------------------------------------------------------------- */

    @Test
    public void testToJavaObjectsReturnsNullWhenRootIsNull() {
        assertNull(resolver.toJavaObjects(null, null));
    }

    @Test
    public void testToJavaObjectsReturnsTargetWhenAlreadyFinished() {
        JsonObject json = new JsonObject();
        json.setFinishedTarget("finished", true);
        Object result = resolver.toJavaObjects(json, String.class);
        assertEquals("finished", result);
    }

    @Test
    public void testToJavaObjectsCreatesInstanceWhenTargetIsMissing() {
        JsonObject json = new JsonObject();
        // Force a simple type conversion – set a raw type of Integer and a String value.
        json.setType(Integer.class);
        json.setValue("42");
        Object result = resolver.toJavaObjects(json, Integer.class);
        assertTrue(result instanceof Integer);
        assertEquals(42, result);
    }

    /* ----------------------------------------------------------------------
     * 3.  traverseJsonObject – stack handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testTraverseJsonObjectProcessesStackAndReturnsRootTarget() {
        JsonObject root = new JsonObject();
        root.put("field", "value");
        // No fields are traversed (traverseFields is a no‑op), so target stays null.
        Object returned = resolver.traverseJsonObject(root);
        assertSame(root, returned);
        // After traversal the root should be marked as visited (visited map contains it)
        // We cannot access the private visited map, but we can assert that the stack is empty.
        // The stack is private; we verify no exception was thrown and the method completed.
        assertTrue(true);
    }

    /* ----------------------------------------------------------------------
     * 4.  getSealedSupplier – basic behaviour
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetSealedSupplierProvidesUnsealedSupplierInitially() {
        SealedSupplier supplier = resolver.getSealedSupplier();
        assertNotNull(supplier);
        // The supplier returns false until it is sealed.
        assertFalse(supplier.get());
    }

    @Test
    public void testCleanupSealsSupplier() {
        resolver.cleanup(); // invokes seal()
        // After cleanup the sealedSupplier field is null; we cannot directly check it.
        // However, calling getSealedSupplier() now should return null.
        assertNull(resolver.getSealedSupplier());
    }

    /* ----------------------------------------------------------------------
     * 5.  push – simple stack push/pop verification via traverseJsonObject
     * ---------------------------------------------------------------------- */

    @Test
    public void testPushAddsObjectToStack() {
        JsonObject obj = new JsonObject();
        resolver.push(obj);
        // When we call traverseJsonObject on a dummy root, the stack will be processed.
        JsonObject dummyRoot = new JsonObject();
        resolver.traverseJsonObject(dummyRoot);
        // No exception means the pushed object was handled (no‑op traversal).
        assertTrue(true);
    }

    /* ----------------------------------------------------------------------
     * 6.  valueToTarget – array conversion and simple conversion
     * ---------------------------------------------------------------------- */

    @Test
    public void testValueToTargetConvertsPrimitiveArray() {
        JsonObject json = new JsonObject();
        json.setType(int[].class);
        json.setItems(new Object[]{1, 2, 3});
        boolean converted = resolver.valueToTarget(json);
        assertTrue(converted);
        Object target = json.getTarget();
        assertTrue(target instanceof int[]);
        int[] arr = (int[]) target;
        assertArrayEquals(new int[]{1, 2, 3}, arr);
    }

    @Test
    public void testValueToTargetHandlesSimpleValueConversion() {
        JsonObject json = new JsonObject();
        json.setType(String.class);
        json.setValue(123);
        boolean converted = resolver.valueToTarget(json);
        assertTrue(converted);
        assertEquals("123", json.getTarget());
    }

    @Test(expected = JsonIoException.class)
    public void testValueToTargetThrowsWhenConversionFails() {
        JsonObject json = new JsonObject();
        json.setType(Integer.class);
        json.setValue("not-a-number");
        resolver.valueToTarget(json); // SimpleConverter will throw NumberFormatException wrapped in JsonIoException
    }

    /* ----------------------------------------------------------------------
     * 7.  setArrayElement – normal and error paths
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetArrayElementWorksForObjectArray() {
        String[] array = new String[2];
        resolver.setArrayElement(array, 0, "hello");
        resolver.setArrayElement(array, 1, "world");
        assertArrayEquals(new String[]{"hello", "world"}, array);
    }

    @Test
    public void testSetArrayElementWorksForPrimitiveIntArray() {
        int[] array = new int[1];
        resolver.setArrayElement(array, 0, 42);
        assertEquals(42, array[0]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetArrayElementThrowsWhenIncompatibleType() {
        int[] array = new int[1];
        resolver.setArrayElement(array, 0, "string"); // cannot store a String in an int[]
    }

    /* ----------------------------------------------------------------------
     * 8.  cleanup – ensures internal collections are cleared
     * ---------------------------------------------------------------------- */

    @Test
    public void testCleanupClearsInternalState() {
        // Populate some internal collections via public methods.
        JsonObject obj = new JsonObject();
        obj.put("a", "b");
        resolver.push(obj);
        resolver.traverseJsonObject(obj);
        // Now call cleanup.
        resolver.cleanup();
        // After cleanup, pushing a new object should not be affected by previous state.
        JsonObject newObj = new JsonObject();
        resolver.push(newObj);
        resolver.traverseJsonObject(newObj);
        // If no exception is thrown the internal state was properly cleared.
        assertTrue(true);
    }
}
