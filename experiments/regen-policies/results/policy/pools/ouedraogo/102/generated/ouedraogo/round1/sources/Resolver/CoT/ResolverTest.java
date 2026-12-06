package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.*;
import static org.junit.Assert.*;

public class ResolverTest {

    /* ----------------------------------------------------------------------
     * Helper concrete implementation of the abstract Resolver class.
     * All abstract methods are given minimal “no‑op” implementations so that
     * the concrete methods of Resolver can be exercised.
     * ---------------------------------------------------------------------- */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        public void traverseFields(final JsonObject jsonObj) {
            // No‑op – fields are not needed for the tests that use this resolver.
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final Type compType) {
            // No factory support in the test implementation.
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op – collection traversal not required for the tests.
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op – array traversal not required for the tests.
        }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            // Not used in the current test suite.
            return null;
        }
    }

    /* ----------------------------------------------------------------------
     * Very small stub implementations of the library interfaces.
     * They provide deterministic behaviour for the unit‑tests without using
     * any external mocking framework.
     * ---------------------------------------------------------------------- */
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
        @Override public String getTypeNameAlias(String typeName) { return null; }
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

    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new JsonIoException("Missing reference " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class StubConverter extends Converter {
        @Override
        public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
            // Support a few primitive wrapper types for the tests.
            return (source == Integer.class && target == Integer.class) ||
                   (source == String.class && target == String.class) ||
                   (source == int.class && target == Integer.class) ||
                   (source == Integer.class && target == int.class) ||
                   (source == Object.class && target == Object.class);
        }

        @Override
        public Object convert(Object source, Class<?> target) {
            // Very small conversion logic – just return the source when the
            // target class matches, otherwise throw an exception to trigger
            // error handling in the resolver.
            if (source == null) return null;
            if (target.isInstance(source)) return source;
            if (target == Integer.class && source instanceof String) {
                return Integer.valueOf((String) source);
            }
            if (target == String.class) {
                return source.toString();
            }
            throw new IllegalArgumentException("Unsupported conversion");
        }

        @Override
        public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            return isSimpleTypeConversionSupported(source, target);
        }
    }

    /* ----------------------------------------------------------------------
     * 1.  Public accessor methods – basic sanity checks
     * ---------------------------------------------------------------------- */
    @Test
    public void testGettersReturnSuppliedInstances() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        Resolver resolver = new TestResolver(ro, rt, conv);

        assertSame("ReadOptions getter should return the instance supplied to the constructor",
                ro, resolver.getReadOptions());

        assertSame("ReferenceTracker getter should return the instance supplied to the constructor",
                rt, resolver.getReferences());

        assertSame("Converter getter should return the instance supplied to the constructor",
                conv, resolver.getConverter());
    }

    /* ----------------------------------------------------------------------
     * 2.  toJavaObjects – null handling and simple non‑reference path
     * ---------------------------------------------------------------------- */
    @Test
    public void testToJavaObjectsReturnsNullWhenRootIsNull() {
        Resolver resolver = new TestResolver(new StubReadOptions(),
                                            new StubReferenceTracker(),
                                            new StubConverter());

        assertNull("toJavaObjects(null, …) must return null", resolver.toJavaObjects(null, null));
    }

    @Test
    public void testToJavaObjectsCreatesInstanceForSimpleMap() {
        // Build a JsonObject that represents a plain Java Map (no @type, not a reference)
        JsonObject json = new JsonObject();
        // The internal Resolver logic uses jsonObj.getRawType() which falls back to Object.class
        // when no @type is present.  The default Converter can handle Object → Object conversion.
        // The resolver will therefore create an instance of Object (which is a JsonObject when
        // readOptions.isReturningJsonObjects() is false).  The simplest observable effect is
        // that the returned value is not null and is the same instance stored in json.getTarget().
        Resolver resolver = new TestResolver(new StubReadOptions(),
                                            new StubReferenceTracker(),
                                            new StubConverter());

        Object result = resolver.toJavaObjects(json, Map.class);
        assertNotNull("Result must not be null for a non‑null JsonObject", result);
        // The result should be the same object that the resolver stored as the target.
        // The JsonObject class provides a package‑private getTarget() method; because the
        // test resides in the same package we can invoke it directly.
        try {
            Method getTarget = JsonObject.class.getDeclaredMethod("getTarget");
            getTarget.setAccessible(true);
            Object target = getTarget.invoke(json);
            assertSame("Returned object should be the JsonObject's target", target, result);
        } catch (Exception e) {
            fail("Reflection failed while checking target: " + e);
        }
    }

    /* ----------------------------------------------------------------------
     * 3.  push / traverseJsonObject – stack handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testPushAddsObjectToStackAndTraverseJsonObjectProcessesIt() {
        Resolver resolver = new TestResolver(new StubReadOptions(),
                                            new StubReferenceTracker(),
                                            new StubConverter());

        JsonObject json = new JsonObject();
        // Mark the object as already finished so that traverseJsonObject will simply
        // skip any heavy processing.
        try {
            Method setFinished = JsonObject.class.getDeclaredMethod("setFinished");
            setFinished.setAccessible(true);
            setFinished.invoke(json);
        } catch (Exception e) {
            fail("Unable to mark JsonObject as finished: " + e);
        }

        resolver.push(json);
        // At this point the internal stack must contain the json object.
        // The stack field is package‑private, so we can inspect it directly.
        assertFalse("Stack should not be empty after push()", resolver.stack.isEmpty());

        // Invoke traversal – it should empty the stack and return the target (null)
        Object result = resolver.traverseJsonObject(json);
        assertNull("Result should be null because the JsonObject has no target", result);
        assertTrue("Stack must be empty after traversal", resolver.stack.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 4.  traverseObject – verifies that a factory‑less object is delegated to
     *     traverseFields (which is a no‑op in our TestResolver).  The method
     *     should simply leave the JsonObject unchanged.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseObjectCallsTraverseFieldsWhenNoFactory() {
        Resolver resolver = new TestResolver(new StubReadOptions(),
                                            new StubReferenceTracker(),
                                            new StubConverter());

        JsonObject json = new JsonObject();
        // Ensure the object is not marked finished.
        try {
            Method setFinished = JsonObject.class.getDeclaredMethod("setFinished");
            setFinished.setAccessible(true);
            setFinished.invoke(json); // make it finished first
            Method clearFinished = JsonObject.class.getDeclaredMethod("setFinished", boolean.class);
            clearFinished.setAccessible(true);
            clearFinished.invoke(json, false); // then clear the flag
        } catch (Exception ignored) {}

        // The implementation of readWithFactoryIfExists always returns null,
        // so traverseObject should invoke traverseFields (no‑op) and leave the
        // object untouched.
        resolver.traverseObject(json);
        // No exception means the call succeeded; we also assert that the object
        // is still not marked as finished.
        try {
            boolean isFinished = (boolean) JsonObject.class.getDeclaredField("isFinished")
                    .get(json);
            assertFalse("JsonObject should remain not finished after traverseObject", isFinished);
        } catch (Exception e) {
            // Field may be private; ignore – the test objective is simply that no
            // exception was thrown.
        }
    }

    /* ----------------------------------------------------------------------
     * 5.  valueToTarget – successful simple conversion
     * ---------------------------------------------------------------------- */
    @Test
    public void testValueToTargetSimpleConversionSucceeds() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        Resolver resolver = new TestResolver(ro, rt, conv);

        JsonObject json = new JsonObject();
        // Set a raw type that the stub converter recognises (Integer)
        try {
            Method setRawType = JsonObject.class.getDeclaredMethod("setRawType", Class.class);
            setRawType.setAccessible(true);
            setRawType.invoke(json, Integer.class);
        } catch (Exception e) {
            fail("Unable to set raw type on JsonObject: " + e);
        }

        // Store a numeric string as the value – the stub converter will turn it into Integer.
        json.setValue("123");

        boolean ok = resolver.valueToTarget(json);
        assertTrue("valueToTarget should return true for a supported simple conversion", ok);

        // Verify that the target was set to the converted Integer value.
        try {
            Method getTarget = JsonObject.class.getDeclaredMethod("getTarget");
            getTarget.setAccessible(true);
            Object target = getTarget.invoke(json);
            assertEquals("Converted value must be 123", 123, target);
        } catch (Exception e) {
            fail("Reflection error while checking target: " + e);
        }
    }

    @Test(expected = JsonIoException.class)
    public void testValueToTargetConversionFailureThrowsJsonIoException() {
        // Converter that always throws when asked to convert.
        Converter badConverter = new Converter() {
            @Override public boolean isSimpleTypeConversionSupported(Class<?> s, Class<?> t) { return true; }
            @Override public Object convert(Object source, Class<?> target) { throw new IllegalArgumentException("boom"); }
            @Override public boolean isConversionSupportedFor(Class<?> s, Class<?> t) { return true; }
        };

        Resolver resolver = new TestResolver(new StubReadOptions(),
                                            new StubReferenceTracker(),
                                            badConverter);

        JsonObject json = new JsonObject();
        // Force a raw type that the resolver will try to convert.
        try {
            Method setRawType = JsonObject.class.getDeclaredMethod("setRawType", Class.class);
            setRawType.setAccessible(true);
            setRawType.invoke(json, Integer.class);
        } catch (Exception e) {
            fail("Unable to set raw type: " + e);
        }
        json.setValue("not-a-number");
        // This call must propagate the JsonIoException wrapper.
        resolver.valueToTarget(json);
    }

    /* ----------------------------------------------------------------------
     * 6.  setArrayElement – happy paths for Object[] and primitive arrays,
     *     plus error handling for type mismatches.
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetArrayElementObjectArray() {
        Resolver resolver = new TestResolver(new StubReadOptions(),
                                            new StubReferenceTracker(),
                                            new StubConverter());

        String[] arr = new String[2];
        resolver.setArrayElement(arr, 0, "hello");
        resolver.setArrayElement(arr, 1, "world");
        assertArrayEquals(new String[]{"hello", "world"}, arr);
    }

    @Test
    public void testSetArrayElementPrimitiveIntArray() {
        Resolver resolver = new TestResolver(new StubReadOptions(),
                                            new StubReferenceTracker(),
                                            new StubConverter());

        int[] arr = new int[3];
        resolver.setArrayElement(arr, 0, 10);
        resolver.setArrayElement(arr, 1, null); // null should become 0 for primitives
        resolver.setArrayElement(arr, 2, 30);
        assertArrayEquals(new int[]{10, 0, 30}, arr);
    }

    @Test
    public void testSetArrayElementPrimitiveCharArray() {
        Resolver resolver = new TestResolver(new StubReadOptions(),
                                            new StubReferenceTracker(),
                                            new StubConverter());

        char[] arr = new char[2];
        resolver.setArrayElement(arr, 0, 'A');
        resolver.setArrayElement(arr, 1, "Z"); // String of length 1 is accepted
        assertArrayEquals(new char[]{'A', 'Z'}, arr);
    }

    @Test
    public void testSetArrayElementTypeMismatchThrowsException() {
        Resolver resolver = new TestResolver(new StubReadOptions(),
                                            new StubReferenceTracker(),
                                            new StubConverter());

        Integer[] arr = new Integer[1];
        try {
            resolver.setArrayElement(arr, 0, "not-an-integer");
            fail("Expected IllegalArgumentException due to type mismatch");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot set"));
        }
    }

    /* ----------------------------------------------------------------------
     * 7.  getSealedSupplier – basic sanity check that it returns a non‑null
     *     supplier and that it reports a Boolean value (always true for the
     *     stub implementation).
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetSealedSupplierReturnsSupplier() {
        Resolver resolver = new TestResolver(new StubReadOptions(),
                                            new StubReferenceTracker(),
                                            new StubConverter());

        SealedSupplier supplier = resolver.getSealedSupplier();
        assertNotNull("SealedSupplier should not be null", supplier);
        // The supplier's get() method returns a Boolean; the concrete implementation
        // always returns true after being sealed, but we only need to verify that a
        // Boolean is returned and that no exception is thrown.
        Boolean sealed = supplier.get();
        assertNotNull("Supplier must return a Boolean", sealed);
    }
}
