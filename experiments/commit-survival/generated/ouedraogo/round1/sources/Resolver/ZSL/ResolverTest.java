package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ResolverTest {

    /* -----------------------------------------------------------------------
     * Helper classes – minimal concrete implementations for the library
     * ----------------------------------------------------------------------- */

    /** Simple bean used in several tests. */
    public static class SimpleBean {
        public String name;
    }

    /** Dummy enum for EnumSet tests. */
    public enum TestEnum { A, B, C }

    /** Minimal ReadOptions implementation – returns sensible defaults. */
    private static class StubReadOptions implements ReadOptions {
        private final Map<Class<?>, ClassFactory> factories = new HashMap<>();
        private MissingFieldHandler missingFieldHandler;
        private boolean returningJsonObjects = false;
        private Class<?> coercedClass = null;
        private Class<?> unknownTypeClass = null;

        void setClassFactory(Class<?> type, ClassFactory factory) {
            factories.put(type, factory);
        }

        void setMissingFieldHandler(MissingFieldHandler handler) {
            this.missingFieldHandler = handler;
        }

        void setReturningJsonObjects(boolean flag) {
            this.returningJsonObjects = flag;
        }

        void setCoercedClass(Class<?> clazz) {
            this.coercedClass = clazz;
        }

        void setUnknownTypeClass(Class<?> clazz) {
            this.unknownTypeClass = clazz;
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
        @Override public Class<?> getUnknownTypeClass() { return unknownTypeClass; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(String className) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return coercedClass; }
        @Override public MissingFieldHandler getMissingFieldHandler() { return missingFieldHandler; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public ClassFactory getClassFactory(Class<?> c) { return factories.get(c); }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return returningJsonObjects; }
        @Override public boolean isReturningJavaObjects() { return !returningJsonObjects; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) {
            Map<String, Field> map = new HashMap<>();
            for (Field f : c.getDeclaredFields()) {
                map.put(f.getName(), f);
            }
            return map;
        }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Simple ReferenceTracker backed by a HashMap. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(JsonObject jObj) { return null; } // not used in tests
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very small Converter – only supports primitive wrappers and String. */
    private static class StubConverter extends Converter {
        @Override
        public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            // support Number -> primitive wrapper, String -> any, JsonObject -> any (handled elsewhere)
            if (Number.class.isAssignableFrom(source) && (target.isPrimitive() || isWrapper(target))) {
                return true;
            }
            if (source == String.class) {
                return true;
            }
            if (source == JsonObject.class) {
                return true;
            }
            return false;
        }

        private boolean isWrapper(Class<?> c) {
            return c == Byte.class || c == Short.class || c == Integer.class ||
                    c == Long.class || c == Float.class || c == Double.class ||
                    c == Boolean.class || c == Character.class;
        }

        @Override
        public Object convert(Object source, Class<?> target) {
            if (source == null) return null;
            if (source instanceof Number) {
                Number n = (Number) source;
                if (target == byte.class || target == Byte.class) return n.byteValue();
                if (target == short.class || target == Short.class) return n.shortValue();
                if (target == int.class || target == Integer.class) return n.intValue();
                if (target == long.class || target == Long.class) return n.longValue();
                if (target == float.class || target == Float.class) return n.floatValue();
                if (target == double.class || target == Double.class) return n.doubleValue();
                if (target == boolean.class || target == Boolean.class) return n.intValue() != 0;
                if (target == char.class || target == Character.class) return (char) n.intValue();
            }
            if (source instanceof String) {
                String s = (String) source;
                if (target == String.class) return s;
                // simple numeric parsing for test convenience
                if (target == int.class || target == Integer.class) return Integer.parseInt(s);
                if (target == long.class || target == Long.class) return Long.parseLong(s);
                if (target == double.class || target == Double.class) return Double.parseDouble(s);
                if (target == boolean.class || target == Boolean.class) return Boolean.parseBoolean(s);
            }
            // fallback – just return the source (used for EnumSet etc.)
            return source;
        }
    }

    /** Simple ClassFactory that creates DummyClass instances. */
    private static class DummyFactory implements ClassFactory {
        private final boolean objectFinal;
        private final Object instance;

        DummyFactory(boolean objectFinal, Object instance) {
            this.objectFinal = objectFinal;
            this.instance = instance;
        }

        @Override
        public Object newInstance(Class<?> c, JsonObject jsonObject, Resolver resolver) {
            return instance;
        }

        @Override
        public boolean isObjectFinal() {
            return objectFinal;
        }
    }

    /** Minimal concrete Resolver for testing – most abstract methods are no‑ops. */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op – tests that need field traversal can set the target directly.
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null; // Not used in the tests that exercise other logic.
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // Simple implementation: create an ArrayList and push each element.
            Object[] items = jsonObj.getJsonArray();
            List<Object> list = new ArrayList<>();
            jsonObj.setTarget(list);
            if (items != null) {
                for (Object item : items) {
                    list.add(item);
                }
            }
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // Simple implementation for array handling – just create an Object[].
            Object[] items = jsonObj.getJsonArray();
            Class<?> component = jsonObj.getJavaType().getComponentType();
            Object array = Array.newInstance(component, items == null ? 0 : items.length);
            if (items != null) {
                for (int i = 0; i < items.length; i++) {
                    Array.set(array, i, items[i]);
                }
            }
            jsonObj.setTarget(array);
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            try {
                Field f = jsonObj.getTarget().getClass().getDeclaredField(injector.getName());
                f.setAccessible(true);
                f.set(jsonObj.getTarget(), rhs);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /* -----------------------------------------------------------------------
     * Utility helpers to manipulate JsonObject private state via reflection.
     * ----------------------------------------------------------------------- */

    private static void setJavaType(JsonObject jo, Class<?> clazz) {
        try {
            Field f = JsonObject.class.getDeclaredField("javaType");
            f.setAccessible(true);
            f.set(jo, clazz);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void setHintType(JsonObject jo, Class<?> clazz) {
        try {
            Field f = JsonObject.class.getDeclaredField("hintType");
            f.setAccessible(true);
            f.set(jo, clazz);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void setTarget(JsonObject jo, Object target) {
        try {
            Field f = JsonObject.class.getDeclaredField("target");
            f.setAccessible(true);
            f.set(jo, target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Object getTarget(JsonObject jo) {
        try {
            Field f = JsonObject.class.getDeclaredField("target");
            f.setAccessible(true);
            return f.get(jo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* -----------------------------------------------------------------------
     * Test cases
     * ----------------------------------------------------------------------- */

    @Test
    public void testGettersReturnSuppliedDependencies() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        assertSame(ro, resolver.getReadOptions());
        assertSame(rt, resolver.getReferences());
        assertSame(cv, resolver.getConverter());
    }

    @Test
    public void testIsConvertableRecognisesKnownTypes() {
        TestResolver resolver = new TestResolver(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());

        assertTrue(resolver.isConvertable(Integer.class));
        assertTrue(resolver.isConvertable(int.class));
        assertTrue(resolver.isConvertable(String.class));
        assertFalse(resolver.isConvertable(SimpleBean.class));
    }

    @Test
    public void testValueToTargetArrayConversion() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject json = new JsonObject();
        setJavaType(json, int[].class);
        json.setJsonArray(new Object[]{1, 2, 3}); // numbers are automatically boxed as Integer

        boolean converted = resolver.valueToTarget(json);
        assertTrue(converted);

        Object result = json.getTarget();
        assertTrue(result instanceof int[]);
        int[] arr = (int[]) result;
        assertArrayEquals(new int[]{1, 2, 3}, arr);
    }

    @Test
    public void testCreateInstanceCreatesArrayWhenTypeIsObjectArray() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();
        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject json = new JsonObject();
        setJavaType(json, Object[].class);
        json.setJsonArray(new Object[]{ "a", "b" });

        Object instance = resolver.createInstance(json);
        assertTrue(instance.getClass().isArray());
        assertEquals(2, Array.getLength(instance));
    }

    @Test
    public void testCreateInstanceUsingClassFactoryNonFinal() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        // Dummy class to be created by the factory
        class Dummy { }
        Dummy dummyInstance = new Dummy();

        ro.setClassFactory(Dummy.class, new DummyFactory(false, dummyInstance));

        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject json = new JsonObject();
        setJavaType(json, Dummy.class);

        Object result = resolver.createInstanceUsingClassFactory(Dummy.class, json);
        assertSame(dummyInstance, result);
        // Since factory is not final, jsonObj should have target set but not finished
        assertSame(dummyInstance, json.getTarget());
        assertFalse(json.isFinished);
    }

    @Test
    public void testCreateInstanceUsingClassFactoryFinal() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        class Dummy { }
        Dummy dummyInstance = new Dummy();

        ro.setClassFactory(Dummy.class, new DummyFactory(true, dummyInstance));

        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject json = new JsonObject();
        setJavaType(json, Dummy.class);

        Object result = resolver.createInstanceUsingClassFactory(Dummy.class, json);
        assertSame(dummyInstance, result);
        // Factory is final – jsonObj should be marked finished
        assertTrue(json.isFinished);
        assertSame(dummyInstance, json.getTarget());
    }

    @Test
    public void testExtractEnumSetFromNames() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject json = new JsonObject();
        json.put("@enum", TestEnum.class.getName());
        json.setJsonArray(new Object[]{ "A", "C" });
        // Force the internal type to Object (default) – the factory logic will treat it as EnumSet
        setJavaType(json, Object.class);

        // Directly invoke the private method via reflection
        try {
            java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("extractEnumSet", JsonObject.class);
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            EnumSet<TestEnum> result = (EnumSet<TestEnum>) m.invoke(resolver, json);
            assertEquals(EnumSet.of(TestEnum.A, TestEnum.C), result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testPatchUnresolvedReferencesUpdatesField() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        // Object that will be referenced
        JsonObject refObj = new JsonObject();
        SimpleBean refBean = new SimpleBean();
        refBean.name = "resolved";
        setTarget(refObj, refBean);
        rt.put(1L, refObj); // id 1

        // Object that contains the forward reference (field 'name')
        JsonObject referencing = new JsonObject();
        SimpleBean targetBean = new SimpleBean(); // initially null field
        setTarget(referencing, targetBean);

        // Simulate an unresolved reference entry
        Resolver.UnresolvedReference unresolved = new Resolver.UnresolvedReference(referencing, "name", 1L);
        resolver.unresolvedRefs.add(unresolved);

        // Invoke cleanup which triggers patchUnresolvedReferences
        resolver.cleanup();

        assertEquals("resolved", targetBean.name);
        // After cleanup, unresolved list should be cleared
        assertTrue(resolver.unresolvedRefs.isEmpty());
    }

    @Test
    public void testCreateJavaFromJsonArrayPushesWrapper() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        Object[] array = new Object[] { "x", "y" };
        Object result = resolver.createJavaFromJson(array);
        // The method should return the original array
        assertSame(array, result);
        // The internal stack should now contain a JsonObject wrapping the array
        assertFalse(resolver.stack.isEmpty());
        JsonObject wrapper = resolver.stack.peek();
        assertSame(array, wrapper.getTarget());
        assertArrayEquals(array, wrapper.getJsonArray());
    }

    @Test
    public void testHandleMissingFieldsInvokesHandler() {
        // Prepare a handler that records invocation
        final List<String> called = new ArrayList<>();
        MissingFieldHandler handler = (obj, fieldName, value) -> {
            called.add(fieldName + "=" + value);
        };

        StubReadOptions ro = new StubReadOptions();
        ro.setMissingFieldHandler(handler);
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        // Insert a missing field record
        resolver.missingFields.add(new Resolver.Missingfields(new SimpleBean(), "missingField", 123));

        // cleanup triggers handleMissingFields
        resolver.cleanup();

        assertEquals(1, called.size());
        assertEquals("missingField=123", called.get(0));
        // missingFields collection cleared after cleanup
        assertTrue(resolver.missingFields.isEmpty());
    }

    @Test
    public void testToJavaObjectsResolvesReferenceAndFinishes() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        // Create a root JsonObject that is a reference to another object (id 42)
        JsonObject rootRef = new JsonObject();
        rootRef.put("@ref", 42L);
        rootRef.put("@type", "java.lang.String");
        rootRef.put("@id", 42L);

        // The referenced object
        JsonObject referenced = new JsonObject();
        referenced.put("@type", "java.lang.String");
        referenced.put("@value", "hello");
        referenced.setTarget("hello");
        referenced.isFinished = true;
        rt.put(42L, referenced);

        // Invoke toJavaObjects – it should resolve the reference and return the string
        String result = resolver.toJavaObjects(rootRef, String.class);
        assertEquals("hello", result);
    }

    @Test
    public void testTraverseJsonObjectStopsOnFinishedObjects() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        // Build a simple JsonObject graph: root -> child (finished)
        JsonObject child = new JsonObject();
        child.setTarget("child");
        child.isFinished = true; // simulate already processed

        JsonObject root = new JsonObject();
        root.put("child", child);
        root.setTarget(new HashMap<String, Object>());
        // root is not finished yet

        // Run traversal – should process root but skip child because it's finished
        resolver.traverseJsonObject(root);

        // Verify that root's target map now contains the child target value
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) root.getTarget();
        assertEquals("child", map.get("child"));
    }

    @Test
    public void testGetSealedSupplierIsSealedAfterCleanup() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);
        SealedSupplier supplier = resolver.getSealedSupplier();
        assertNotNull(supplier);
        // Before cleanup, supplier should not be sealed (returns null)
        assertNull(supplier.get());

        resolver.cleanup();

        // After cleanup, supplier should be sealed – get() returns Boolean.TRUE
        assertTrue(supplier.get());
    }
}
