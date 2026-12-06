package com.cedarsoftware.io;
import com.cedarsoftware.io.Resolver.Missingfields;
import com.cedarsoftware.io.Resolver.UnresolvedReference;


import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Resolver}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public methods (signature verification and basic behaviour)</li>
 *   <li>Edge‑case handling (null arguments, reference objects, finished objects)</li>
 *   <li>Exception scenarios for {@code setArrayElement}</li>
 *   <li>Correct interaction with the internal {@code SealedSupplier}</li>
 * </ul>
 *
 * <p>A lightweight concrete subclass {@code TestResolver} is provided inside the test
 * file to satisfy the abstract contract without pulling in the full library
 * implementation.  Minimal stub implementations of {@link ReadOptions},
 * {@link ReferenceTracker} and {@link Converter} are also supplied – they
 * implement only the members required by the code under test.
 *
 * <p>All objects are created using the public constructors that exist in the
 * supplied source code; no external mocking frameworks are used.
 */
public class ResolverTest {

    /** Simple stub for {@link ReadOptions}. All methods return benign defaults. */
    private static class StubReadOptions implements ReadOptions {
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

    /** Very small {@link ReferenceTracker} implementation based on a HashMap. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new JsonIoException("Reference " + id + " not found");
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal {@link Converter} that performs identity conversion and reports
     *  every type as “simple”. */
    private static class IdentityConverter extends Converter {
        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
            // Treat every conversion as simple for the purpose of the tests.
            return true;
        }

        @Override public Object convert(Object value, Class<?> target) {
            // Simple identity conversion – the value is returned unchanged.
            return value;
        }

        @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            return true;
        }
    }

    /** Concrete Resolver used only for testing – all abstract methods are no‑ops. */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override public void traverseFields(JsonObject jsonObj) {
            // No fields to traverse in the test implementation.
        }

        @Override protected Object readWithFactoryIfExists(Object o, Type compType) {
            return null; // No custom factories used in the tests.
        }

        @Override protected void traverseCollection(JsonObject jsonObj) {
            // No collection handling needed for the unit tests.
        }

        @Override protected void traverseArray(JsonObject jsonObj) {
            // No array handling needed for the unit tests.
        }

        @Override protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null; // Not exercised by the current test suite.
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

    @After
    public void tearDown() {
        // Ensure that cleanup does not throw – it also validates that internal
        // collections are cleared and the sealed supplier is set to a sealed state.
        resolver.cleanup();
        assertTrue("SealedSupplier must be sealed after cleanup", resolver.getSealedSupplier().get());
    }

    /* --------------------------------------------------------------------- */
    /*  1.  Public accessor methods                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetReadOptions() {
        assertSame("getReadOptions should return the instance supplied at construction",
                readOptions, resolver.getReadOptions());
    }

    @Test
    public void testGetReferences() {
        assertSame("getReferences should return the instance supplied at construction",
                referenceTracker, resolver.getReferences());
    }

    @Test
    public void testGetConverter() {
        assertSame("getConverter should return the instance supplied at construction",
                converter, resolver.getConverter());
    }

    @Test
    public void testGetSealedSupplierInitiallyUnsealed() {
        // The supplier starts unsealed (returns false) and becomes sealed after cleanup.
        assertFalse("Supplier must start unsealed", resolver.getSealedSupplier().get());
    }

    /* --------------------------------------------------------------------- */
    /*  2.  push() – simple stack manipulation                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPushAddsObjectToStack() {
        JsonObject obj = new JsonObject();
        resolver.push(obj);
        // The internal stack is a Deque; after a single push it must not be empty.
        assertFalse("Stack should contain the pushed object", resolver.stack.isEmpty());
        // The top of the stack must be the object we just pushed.
        assertSame("Top element of the stack must be the object we pushed", obj, resolver.stack.peek());
    }

    /* --------------------------------------------------------------------- */
    /*  3.  toJavaObjects – basic behaviours                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToJavaObjectsReturnsNullWhenRootIsNull() {
        assertNull("toJavaObjects(null, any) must return null", resolver.toJavaObjects(null, null));
    }

    @Test
    public void testToJavaObjectsResolvesReference() {
        // Build a JsonObject that acts as a reference.
        JsonObject target = new JsonObject();
        target.setTarget("resolved");
        target.setFinished(); // mark as finished so that it can be returned directly

        // Store it in the reference tracker under id 42.
        referenceTracker.put(42L, target);

        JsonObject ref = new JsonObject();
        // The JsonObject API used by Resolver has a method isReference()
        // and a field refId – we set them via reflection because they are
        // package‑private in the real library.
        try {
            Field isRefField = JsonObject.class.getDeclaredField("reference");
            isRefField.setAccessible(true);
            isRefField.setBoolean(ref, true);

            Field refIdField = JsonObject.class.getDeclaredField("refId");
            refIdField.setAccessible(true);
            refIdField.setLong(ref, 42L);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Object result = resolver.toJavaObjects(ref, String.class);
        assertEquals("The resolver must return the target stored in the reference map", "resolved", result);
    }

    @Test
    public void testToJavaObjectsReturnsFinishedTarget() {
        JsonObject finished = new JsonObject();
        finished.setTarget(123);
        finished.setFinished(); // marks isFinished = true

        Object result = resolver.toJavaObjects(finished, Integer.class);
        assertEquals("When JsonObject is already finished, its target must be returned", 123, result);
    }

    @Test
    public void testToJavaObjectsCreatesInstanceWhenNoTarget() {
        JsonObject root = new JsonObject();
        // No target, not finished, no type hint – we expect Resolver to create a plain HashMap.
        root.setType(Map.class);
        Object result = resolver.toJavaObjects(root, Map.class);
        assertTrue("Result should be a Map instance", result instanceof Map);
    }

    /* --------------------------------------------------------------------- */
    /*  4.  traverseJsonObject – basic stack processing                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTraverseJsonObjectProcessesStack() {
        JsonObject root = new JsonObject();
        root.setType(Map.class);
        // Push root onto the resolver’s stack manually.
        resolver.push(root);
        // The method should pop the object, mark it visited and then return its target (null at this point).
        Object result = resolver.traverseJsonObject(root);
        assertNull("Traverse returns the root's target (still null)", result);
        // After traversal the internal stack must be empty.
        assertTrue("Stack must be empty after traversal", resolver.stack.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  5.  valueToTarget – array conversion and simple conversion            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testValueToTargetConvertsPrimitiveArray() {
        JsonObject arrayObj = new JsonObject();
        arrayObj.setType(int[].class);
        arrayObj.setItems(new Object[]{1, 2, 3}); // values are boxed Integers

        boolean converted = resolver.valueToTarget(arrayObj);
        assertTrue("valueToTarget must succeed for primitive int[]", converted);
        Object target = arrayObj.getTarget();
        assertTrue("Target must be an int[]", target.getClass().isArray() && target.getClass().getComponentType() == int.class);
        int[] intArray = (int[]) target;
        assertArrayEquals(new int[]{1, 2, 3}, intArray);
    }

    @Test
    public void testValueToTargetSimpleObjectConversion() {
        JsonObject obj = new JsonObject();
        obj.setType(String.class);
        obj.setValue(123); // Integer value, converter will simply return the same object
        boolean converted = resolver.valueToTarget(obj);
        assertTrue("valueToTarget must succeed for simple object conversion", converted);
        assertEquals("Target must be the original value (identity converter)", 123, obj.getTarget());
    }

    @Test(expected = JsonIoException.class)
    public void testValueToTargetFailsWhenConversionThrows() {
        // Create a Converter that deliberately throws.
        Converter badConverter = new Converter() {
            @Override public boolean isSimpleTypeConversionSupported(Class<?> src, Class<?> tgt) { return true; }
            @Override public Object convert(Object value, Class<?> target) { throw new RuntimeException("boom"); }
            @Override public boolean isConversionSupportedFor(Class<?> src, Class<?> tgt) { return true; }
        };
        Resolver badResolver = new TestResolver(readOptions, referenceTracker, badConverter);

        JsonObject obj = new JsonObject();
        obj.setType(String.class);
        obj.setValue(123);
        // This call must propagate a JsonIoException.
        badResolver.valueToTarget(obj);
    }

    /* --------------------------------------------------------------------- */
    /*  6.  setArrayElement – correct handling of Object[] and primitives     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetArrayElementObjectArray() {
        String[] arr = new String[2];
        resolver.setArrayElement(arr, 0, "hello");
        resolver.setArrayElement(arr, 1, "world");
        assertArrayEquals(new String[]{"hello", "world"}, arr);
    }

    @Test
    public void testSetArrayElementPrimitiveIntArray() {
        int[] arr = new int[3];
        resolver.setArrayElement(arr, 0, 10);
        resolver.setArrayElement(arr, 1, null); // null should become 0
        resolver.setArrayElement(arr, 2, 30);
        assertArrayEquals(new int[]{10, 0, 30}, arr);
    }

    @Test
    public void testSetArrayElementPrimitiveCharArray() {
        char[] arr = new char[2];
        resolver.setArrayElement(arr, 0, 'A');
        resolver.setArrayElement(arr, 1, "Z"); // String of length 1
        assertArrayEquals(new char[]{'A', 'Z'}, arr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetArrayElementIncompatibleTypeThrows() {
        int[] arr = new int[1];
        // Trying to store a String into an int[] must raise IllegalArgumentException
        resolver.setArrayElement(arr, 0, "not-an-int");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetArrayElementIndexOutOfBoundsThrows() {
        String[] arr = new String[1];
        // Index 5 is out of bounds
        resolver.setArrayElement(arr, 5, "oops");
    }

    /* --------------------------------------------------------------------- */
    /*  7.  Cleanup – ensures internal structures are cleared                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCleanupClearsInternalCollections() {
        // Populate a few internal collections to verify that cleanup empties them.
        JsonObject mapObj = new JsonObject();
        mapObj.setType(Map.class);
        mapObj.setFinished(); // mark as finished to be added to mapsToRehash
        resolver.mapsToRehash.add(mapObj);
        resolver.unresolvedRefs.add(new UnresolvedReference(mapObj, "field", 1L));
        resolver.stack.push(mapObj);
        resolver.visited.put(mapObj, null);
        resolver.missingFields.add(new Missingfields(new Object(), "missing", 42));

        resolver.cleanup();

        assertTrue("mapsToRehash must be empty after cleanup", resolver.mapsToRehash.isEmpty());
        assertTrue("unresolvedRefs must be empty after cleanup", resolver.unresolvedRefs.isEmpty());
        assertTrue("stack must be empty after cleanup", resolver.stack.isEmpty());
        assertTrue("visited must be empty after cleanup", resolver.visited.isEmpty());
        assertTrue("missingFields must be empty after cleanup", resolver.missingFields.isEmpty());
        assertNull("references must be cleared", resolver.references);
        assertNull("readOptions must be cleared", resolver.readOptions);
    }
}
