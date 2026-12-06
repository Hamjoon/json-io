package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.Resolver.UnresolvedReference;
import com.cedarsoftware.io.Resolver.Missingfields;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResolverTest {

    /* ----------------------------------------------------------------------
     * Helper / stub implementations required to instantiate Resolver.
     * ---------------------------------------------------------------------- */

    /** Minimal ReadOptions implementation – returns safe defaults. */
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
        @Override public boolean isClassCoerced(String className) { return false; }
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
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return ResolverTestHelper.getAllDeclaredFields(c); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal ReferenceTracker – stores mapping from id to JsonObject. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal Converter – supports a handful of conversions used in tests. */
    private static class StubConverter implements Converter {
        @Override public boolean isConversionSupportedFor(Class<?> src, Class<?> target) {
            // Support Number->Number and String->Enum (via Enum.valueOf) and primitives.
            if (Number.class.isAssignableFrom(src) && Number.class.isAssignableFrom(target))
                return true;
            if (src == String.class && target.isEnum())
                return true;
            if (src == String.class && (target == Integer.class || target == int.class))
                return true;
            return false;
        }

        @Override public Object convert(Object src, Class<?> target) {
            if (src == null) return null;
            if (target.isInstance(src)) return src;
            if (src instanceof Number && Number.class.isAssignableFrom(target)) {
                Number n = (Number) src;
                if (target == Integer.class || target == int.class) return n.intValue();
                if (target == Long.class || target == long.class) return n.longValue();
                if (target == Double.class || target == double.class) return n.doubleValue();
                if (target == Float.class || target == float.class) return n.floatValue();
                if (target == Short.class || target == short.class) return n.shortValue();
                if (target == Byte.class || target == byte.class) return n.byteValue();
            }
            if (src instanceof String && target.isEnum()) {
                @SuppressWarnings("unchecked")
                Class<? extends Enum> e = (Class<? extends Enum>) target;
                return Enum.valueOf(e, (String) src);
            }
            throw new IllegalArgumentException("Unsupported conversion");
        }
    }

    /** Concrete Resolver used for testing – most abstract methods are no‑ops. */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override public void traverseFields(JsonObject jsonObj) {
            // No‑op for tests that do not need field traversal.
        }

        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null; // No factories used in these tests.
        }

        @Override protected void traverseCollection(JsonObject jsonObj) {
            // No‑op – collection handling is exercised via traverseSpecificType only.
        }

        @Override protected void traverseArray(JsonObject jsonObj) {
            // No‑op – array handling is exercised via traverseSpecificType only.
        }

        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // No‑op – not needed for current tests.
        }
    }

    /** Helper utilities used by the tests. */
    private static class ResolverTestHelper {
        /** Returns a map of field name → Field for the given class (including private fields). */
        static Map<String, Field> getAllDeclaredFields(Class<?> c) {
            Map<String, Field> map = new HashMap<>();
            for (Field f : c.getDeclaredFields()) {
                f.setAccessible(true);
                map.put(f.getName(), f);
            }
            return map;
        }
    }

    /** Sample bean used to verify field patching. */
    public static class SimpleBean {
        public String name;
    }

    /** Sample enum used for EnumSet tests. */
    public enum Color { RED, GREEN, BLUE }

    /* ----------------------------------------------------------------------
     * 1. Test createInstance – conversion path.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateInstance_usesConverterWhenSupported() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();
        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject jo = new JsonObject();
        jo.setValue(42);                     // raw JSON value (Integer)
        jo.setJavaType(Long.class);          // we want a Long instance

        Object result = resolver.createInstance(jo);
        assertThat(result, instanceOf(Long.class));
        assertEquals(Long.valueOf(42L), result);
        // The JsonObject should now be marked as finished.
        assertTrue(jo.isFinished);
    }

    /* ----------------------------------------------------------------------
     * 2. Test createInstance – array creation when @type not supplied.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateInstance_createsEmptyArrayWhenComponentTypeUnknown() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();
        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject jo = new JsonObject();
        jo.setJavaType(Object.class); // generic object, no @type
        jo.setJsonArray(new Object[0]); // empty JSON array

        Object result = resolver.createInstance(jo);
        assertTrue(result.getClass().isArray());
        assertEquals(0, Array.getLength(result));
    }

    /* ----------------------------------------------------------------------
     * 3. Test extractEnumSet – normal enum set with string items.
     * ---------------------------------------------------------------------- */
    @Test
    public void testExtractEnumSet_fromStringItems() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();
        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject jo = new JsonObject();
        jo.put("@enum", Color.class.getName()); // enum class name
        jo.setJsonArray(new Object[]{"RED", "BLUE"});

        // invoke the private method via reflection
        EnumSet<?> enumSet = (EnumSet<?>) invokePrivate(resolver, "extractEnumSet", jo);
        assertNotNull(enumSet);
        assertEquals(2, enumSet.size());
        assertTrue(enumSet.contains(Color.RED));
        assertTrue(enumSet.contains(Color.BLUE));
    }

    /* ----------------------------------------------------------------------
     * 4. Test traverseMap – unbalanced keys/items throws JsonIoException.
     * ---------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testTraverseMap_throwsWhenKeysAndItemsSizeDiffer() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();
        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject mapObj = new JsonObject();
        // simulate internal two‑array representation
        mapObj.put(JsonObject.KEYS, new Object[]{"a", "b"});
        mapObj.put(JsonObject.ITEMS, new Object[]{"value1"}); // mismatched length

        // directly call the protected method via reflection
        invokePrivate(resolver, "traverseMap", mapObj);
    }

    /* ----------------------------------------------------------------------
     * 5. Test patchUnresolvedReferences – field forward reference.
     * ---------------------------------------------------------------------- */
    @Test
    public void testPatchUnresolvedReferences_resolvesFieldReference() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();
        TestResolver resolver = new TestResolver(ro, rt, cv);

        // Object that will be referenced later (id = 2)
        JsonObject targetJson = new JsonObject();
        SimpleBean targetBean = new SimpleBean();
        targetBean.name = "resolved";
        targetJson.setTarget(targetBean);
        rt.put(2L, targetJson);

        // Object that contains the forward reference (id = 1)
        JsonObject referrerJson = new JsonObject();
        SimpleBean referrerBean = new SimpleBean(); // name initially null
        referrerJson.setTarget(referrerBean);
        // simulate a field named "name" that refers to @ref:2
        UnresolvedReference unresolved = new UnresolvedReference(referrerJson, "name", 2L);
        resolver.unresolvedRefs.add(unresolved);

        // invoke cleanup which internally calls patchUnresolvedReferences()
        resolver.cleanup();

        assertEquals("resolved", referrerBean.name);
    }

    /* ----------------------------------------------------------------------
     * 6. Test valueToTarget – array of primitives conversion.
     * ---------------------------------------------------------------------- */
    @Test
    public void testValueToTarget_convertsPrimitiveArray() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();
        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject jo = new JsonObject();
        jo.javaType = int[].class; // direct field access (package‑private)
        jo.setJsonArray(new Object[]{1, 2, 3});

        boolean converted = resolver.valueToTarget(jo);
        assertTrue(converted);
        assertTrue(jo.isFinished);
        assertTrue(jo.getTarget() instanceof int[]);
        int[] arr = (int[]) jo.getTarget();
        assertArrayEquals(new int[]{1, 2, 3}, arr);
    }

    /* ----------------------------------------------------------------------
     * 7. Test isConvertable – known and unknown types.
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsConvertable_recognizesSupportedTypes() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();
        TestResolver resolver = new TestResolver(ro, rt, cv);

        assertTrue(resolver.isConvertable(Integer.class));
        assertTrue(resolver.isConvertable(int.class));
        assertTrue(resolver.isConvertable(String.class));
        assertFalse(resolver.isConvertable(List.class));
    }

    /* ----------------------------------------------------------------------
     * 8. Test createJavaFromJson – handling of raw Object[].
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateJavaFromJson_wrapsObjectArray() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();
        TestResolver resolver = new TestResolver(ro, rt, cv);

        Object[] raw = new Object[]{"a", "b"};
        Object ret = resolver.createJavaFromJson(raw);
        assertSame(raw, ret);
        // The resolver's stack should now contain a JsonObject that wraps the array.
        JsonObject wrapped = resolver.stack.peek();
        assertNotNull(wrapped);
        assertArrayEquals(raw, (Object[]) wrapped.getJsonArray());
        assertSame(raw, wrapped.getTarget());
    }

    /* ----------------------------------------------------------------------
     * 9. Test getSealedSupplier – ensure supplier is present and becomes sealed after cleanup.
     * ---------------------------------------------------------------------- */
    @Test
    public void testSealedSupplier_becomesSealedAfterCleanup() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();
        TestResolver resolver = new TestResolver(ro, rt, cv);

        SealedSupplier supplierBefore = resolver.getSealedSupplier();
        assertNotNull(supplierBefore);
        assertFalse(supplierBefore.get()); // not sealed yet

        resolver.cleanup();

        // After cleanup the resolver's sealedSupplier field is null, but the instance we captured should be sealed.
        assertTrue(supplierBefore.get());
    }

    /* ----------------------------------------------------------------------
     * 10. Test push & traverseJsonObject – simple traversal of a plain JsonObject.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseJsonObject_processesSimpleObject() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();
        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject root = new JsonObject();
        root.setHintType(String.class);
        root.setValue("hello");

        // Since the value is a String (convertable), valueToTarget should succeed.
        // We invoke traverseJsonObject which will internally call traverseSpecificType -> readWithFactoryIfExists (null) -> traverseFields (no‑op)
        resolver.push(root);
        String result = resolver.traverseJsonObject(root);
        assertEquals("hello", result);
    }

    /* ----------------------------------------------------------------------
     * Utility – invoke private/protected method via reflection.
     * ---------------------------------------------------------------------- */
    private static Object invokePrivate(Object target, String methodName, Object... args) {
        try {
            Class<?>[] argTypes = Arrays.stream(args).map(Object::getClass).toArray(Class[]::new);
            java.lang.reflect.Method m = null;
            // try to find method with exact arg types or compatible ones
            for (java.lang.reflect.Method candidate : target.getClass().getDeclaredMethods()) {
                if (candidate.getName().equals(methodName) && candidate.getParameterCount() == args.length) {
                    boolean compatible = true;
                    Class<?>[] params = candidate.getParameterTypes();
                    for (int i = 0; i < params.length; i++) {
                        if (!params[i].isAssignableFrom(argTypes[i])) {
                            compatible = false;
                            break;
                        }
                    }
                    if (compatible) {
                        m = candidate;
                        break;
                    }
                }
            }
            if (m == null) {
                throw new IllegalArgumentException("Method not found: " + methodName);
            }
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
