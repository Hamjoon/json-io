package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.Resolver.Missingfields;
import com.cedarsoftware.io.Resolver.UnresolvedReference;


import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Array;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ResolverTest {

    /** Simple stub implementation of {@link ReadOptions}. */
    private static class SimpleReadOptions implements ReadOptions {
        private MissingFieldHandler missingFieldHandler;

        void setMissingFieldHandler(MissingFieldHandler handler) {
            this.missingFieldHandler = handler;
        }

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
        @Override public MissingFieldHandler getMissingFieldHandler() { return missingFieldHandler; }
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

    /** Simple stub implementation of {@link ReferenceTracker}. */
    private static class SimpleReferenceTracker implements ReferenceTracker {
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

    /** Very small {@link Converter} implementation that only supports a handful of simple conversions. */
    private static class SimpleConverter extends Converter {
        @Override
        public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
            // Allow identity and String → Integer / int conversion
            if (source == target) return true;
            return source == String.class && (target == Integer.class || target == int.class);
        }

        @Override
        public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            return isSimpleTypeConversionSupported(source, target);
        }

        @Override
        public Object convert(Object source, Class<?> target) {
            if (source == null) return null;
            if (target == Integer.class || target == int.class) {
                return Integer.valueOf(source.toString());
            }
            // identity conversion for everything else
            return source;
        }
    }

    /** Concrete subclass of {@link Resolver} used for testing. */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public void traverseFields(final JsonObject jsonObj) {
            // No‑op for the tests – we only care about instance creation.
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final Type compType) {
            return null; // No factories in these tests.
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op – collection traversal is not exercised here.
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op – array traversal is not exercised here.
        }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null; // Not needed for the current test suite.
        }

        /** Expose the protected cleanup method for verification. */
        void invokeCleanup() {
            super.cleanup();
        }
    }

    private SimpleReadOptions readOptions;
    private SimpleReferenceTracker referenceTracker;
    private SimpleConverter converter;
    private TestResolver resolver;

    @Before
    public void setUp() {
        readOptions = new SimpleReadOptions();
        referenceTracker = new SimpleReferenceTracker();
        converter = new SimpleConverter();
        resolver = new TestResolver(readOptions, referenceTracker, converter);
    }

    @Test
    public void testGettersReturnInjectedDependencies() {
        assertSame(readOptions, resolver.getReadOptions());
        assertSame(referenceTracker, resolver.getReferences());
        assertSame(converter, resolver.getConverter());
    }

    @Test
    public void testPushAndTraverseJsonObjectCreatesArrayListInstance() {
        JsonObject root = new JsonObject();
        root.setType(ArrayList.class); // hint the type
        // No items, no fields – just an empty collection.
        resolver.push(root);
        resolver.traverseJsonObject(root);
        Object target = root.getTarget();
        assertTrue("Target should be an ArrayList", target instanceof ArrayList);
    }

    @Test
    public void testCreateInstanceUsesDefaultInstantiator() {
        JsonObject obj = new JsonObject();
        obj.setType(LinkedHashSet.class);
        Object instance = resolver.createInstance(obj);
        assertTrue("Instance should be a LinkedHashSet", instance instanceof LinkedHashSet);
        assertSame(obj.getTarget(), instance);
    }

    @Test
    public void testCreateInstanceFallsBackToSimpleConversion() {
        // Simple bean with a single String field
        class SimpleBean {
            public String value;
            public SimpleBean() {}
        }

        JsonObject json = new JsonObject();
        json.setType(SimpleBean.class);
        json.setValue("test-value");

        // Our SimpleConverter will treat the value as already of the target type,
        // so the conversion path will be taken.
        Object instance = resolver.createInstance(json);
        assertTrue(instance instanceof SimpleBean);
        // The bean is not populated by the resolver – that is handled by traverseFields,
        // which we have overridden as a no‑op.  The important part is that the instance
        // was created and set as the target.
        assertSame(json.getTarget(), instance);
    }

    @Test
    public void testValueToTargetSimpleConversion() {
        JsonObject json = new JsonObject();
        json.setType(Integer.class);
        json.setValue("42"); // String that can be converted to Integer

        boolean changed = resolver.valueToTarget(json);
        assertTrue("valueToTarget should have performed conversion", changed);
        assertEquals(42, json.getTarget());
        assertTrue(json.isFinished);
    }

    @Test
    public void testValueToTargetArrayConversion() {
        JsonObject json = new JsonObject();
        json.setType(int[].class);
        json.setItems(new Object[]{ "1", "2", "3" });

        boolean changed = resolver.valueToTarget(json);
        assertTrue(changed);
        assertTrue(json.isFinished);
        int[] result = (int[]) json.getTarget();
        assertArrayEquals(new int[]{1,2,3}, result);
    }

    @Test
    public void testSetArrayElementHandlesPrimitiveAndObjectArrays() {
        // Object[] case – happy path
        Object[] objArray = new Object[2];
        resolver.setArrayElement(objArray, 0, "foo");
        resolver.setArrayElement(objArray, 1, 123);
        assertEquals("foo", objArray[0]);
        assertEquals(123, objArray[1]);

        // int[] case – primitive handling
        int[] intArray = new int[2];
        resolver.setArrayElement(intArray, 0, 10);
        resolver.setArrayElement(intArray, 1, null); // null should become 0
        assertArrayEquals(new int[]{10,0}, intArray);

        // char[] case – various accepted forms
        char[] charArray = new char[3];
        resolver.setArrayElement(charArray, 0, 'x');
        resolver.setArrayElement(charArray, 1, "yz");
        resolver.setArrayElement(charArray, 2, null);
        assertArrayEquals(new char[]{'x','y','\0'}, charArray);

        // error case – incompatible type
        try {
            resolver.setArrayElement(intArray, 0, "not-an-int");
            fail("Expected IllegalArgumentException for incompatible element type");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }

    @Test
    public void testCleanupResetsInternalState() {
        // Populate a few collections so we can verify they are cleared.
        resolver.unresolvedRefs.add(new UnresolvedReference(new JsonObject(), "field", 1L));
        resolver.mapsToRehash.add(new JsonObject());
        resolver.missingFields.add(new Missingfields(new Object(), "name", "value"));
        resolver.stack.push(new JsonObject());
        resolver.visited.put(new JsonObject(), null);
        resolver.references.put(1L, new JsonObject());

        // Install a missing‑field handler that records calls.
        final AtomicReference<String> handlerCall = new AtomicReference<>();
        readOptions.setMissingFieldHandler((obj, name, val) -> handlerCall.set(name));

        resolver.invokeCleanup();

        // After cleanup the collections should be empty.
        assertTrue(resolver.unresolvedRefs.isEmpty());
        assertTrue(resolver.mapsToRehash.isEmpty());
        assertTrue(resolver.missingFields.isEmpty());
        assertTrue(resolver.stack.isEmpty());
        assertTrue(resolver.visited.isEmpty());
        assertEquals(0, resolver.references.size());

        // sealedSupplier should have been sealed and nulled.
        try {
            resolver.getSealedSupplier();
            fail("Expected NullPointerException because sealedSupplier was cleared");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Missing‑field handler should have been invoked (the cleanup calls handleMissingFields)
        assertEquals("name", handlerCall.get());
    }

    @Test
    public void testToJavaObjectsHandlesNullAndReference() {
        // Null root returns null
        assertNull(resolver.toJavaObjects(null, null));

        // Reference handling – put a JsonObject into the tracker and ask for it.
        JsonObject refObj = new JsonObject();
        refObj.setTarget("resolved");
        referenceTracker.put(100L, refObj);

        JsonObject rootRef = new JsonObject();
        rootRef.setReference(true);
        rootRef.refId = 100L; // simulate @ref

        Object result = resolver.toJavaObjects(rootRef, null);
        assertEquals("resolved", result);
    }

    @Test
    public void testTraverseSpecificTypeDispatchesCorrectly() {
        // Array case
        JsonObject arr = new JsonObject();
        arr.setArray(true);
        resolver.traverseSpecificType(arr);
        // No exception means the dispatch succeeded (traverseArray is a no‑op).

        // Collection case
        JsonObject col = new JsonObject();
        col.setCollection(true);
        resolver.traverseSpecificType(col);

        // Map case
        JsonObject map = new JsonObject();
        map.setMap(true);
        resolver.traverseSpecificType(map);

        // Object (default) case
        JsonObject obj = new JsonObject();
        resolver.traverseSpecificType(obj);
    }
}
