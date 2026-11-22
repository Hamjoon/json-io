package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class MapResolverTest {

    /* ----------------------------------------------------------------------
     * Simple stub implementations for the library interfaces that are required
     * for exercising MapResolver.  They implement only the methods that the
     * tests need.
     * ---------------------------------------------------------------------- */
    static class SimpleReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap;

        SimpleReadOptions(Map<String, Injector> injectorMap) {
            this.injectorMap = injectorMap;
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
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return false; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) {
            return injectorMap != null ? injectorMap : Collections.emptyMap();
        }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new IllegalArgumentException("Missing reference id: " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    static class SimpleConverter implements Converter {
        @Override public boolean isConversionSupportedFor(Class<?> src, Class<?> target) {
            // Support Long -> Integer and Long -> Long (trivial)
            if (src == Long.class && target == Integer.class) return true;
            if (src == Long.class && target == Long.class) return true;
            // Support Map -> any type (used in collection handling)
            if (Map.class.isAssignableFrom(src) && target != null) return true;
            return false;
        }

        @Override public Object convert(Object src, Class<?> target) {
            if (src instanceof Long && target == Integer.class) {
                return ((Long) src).intValue();
            }
            if (src instanceof Long && target == Long.class) {
                return src;
            }
            // Simple identity conversion for Map->type (used in collection tests)
            return src;
        }

        // The real Converter interface has many overloads – we only need the two used above.
    }

    /* ----------------------------------------------------------------------
     * A tiny concrete Injector implementation – we only need getType().
     * ---------------------------------------------------------------------- */
    static class SimpleInjector extends Injector {
        private final Class<?> type;

        SimpleInjector(Class<?> type) throws NoSuchFieldException, IllegalAccessException {
            super(null, MethodHandles.lookup().unreflectGetter(null), null, null);
            this.type = type;
        }

        @Override public Class<?> getType() { return type; }
    }

    /* ----------------------------------------------------------------------
     * Testable subclass that exposes the protected methods of MapResolver.
     * ---------------------------------------------------------------------- */
    static class TestMapResolver extends MapResolver {
        TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        void callTraverseFields(JsonObject obj) { traverseFields(obj); }
        void callTraverseArray(JsonObject obj) { traverseArray(obj); }
        Object callResolveArray(Type type, List<Object> list) { return resolveArray(type, list); }
        void callTraverseCollection(JsonObject obj) { traverseCollection(obj); }
    }

    /* ----------------------------------------------------------------------
     * 1. Test traverseFields – conversion via injector and empty‑string handling.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_ConversionAndEmptyString() throws Exception {
        // Prepare injector map: "intVal" -> Integer, "num" -> Integer
        Map<String, Injector> injMap = new HashMap<>();
        injMap.put("intVal", new SimpleInjector(Integer.class));
        injMap.put("num",    new SimpleInjector(Integer.class));

        ReadOptions ro = new SimpleReadOptions(injMap);
        ReferenceTracker rt = new SimpleReferenceTracker();
        Converter cv = new SimpleConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        JsonObject json = new JsonObject();
        json.put("intVal", Long.valueOf(42L));   // should be converted to Integer 42
        json.put("num",    "");                 // empty string for non‑String field -> null
        json.setTarget(new Object());            // dummy target to trigger injector lookup

        resolver.callTraverseFields(json);

        assertEquals(Integer.valueOf(42), json.get("intVal"));
        assertNull(json.get("num"));
    }

    /* ----------------------------------------------------------------------
     * 2. Test traverseArray – conversion of a nested element when a target array
     *    with a concrete component type is supplied.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseArray_Conversion() {
        ReadOptions ro = new SimpleReadOptions(null);
        ReferenceTracker rt = new SimpleReferenceTracker();
        Converter cv = new SimpleConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        // Target array of Integer – component type will be Integer.class
        Integer[] target = new Integer[1];
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{ Long.valueOf(7L) });
        json.setTarget(target);

        resolver.callTraverseArray(json);

        assertEquals(Integer.valueOf(7), target[0]);
    }

    /* ----------------------------------------------------------------------
     * 3. Test resolveArray – when a collection type is suggested the method must
     *    create a JsonObject whose target is a Collection instance.
     * ---------------------------------------------------------------------- */
    @Test
    public void testResolveArray_ReturnsCollection() {
        ReadOptions ro = new SimpleReadOptions(null);
        ReferenceTracker rt = new SimpleReferenceTracker();
        Converter cv = new SimpleConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        List<Object> list = Arrays.asList("a", "b", "c");
        Object result = resolver.callResolveArray(List.class, list);

        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        Object target = jo.getTarget();
        assertTrue(target instanceof List);
        assertEquals(3, ((List<?>) target).size());
        assertEquals("a", ((List<?>) target).get(0));
    }

    /* ----------------------------------------------------------------------
     * 4. Test traverseCollection – handling of a JsonObject element that is a
     *    reference (@ref) to another JsonObject stored in the ReferenceTracker.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseCollection_WithReference() {
        // Prepare a referenced JsonObject whose target is a simple String.
        JsonObject referenced = new JsonObject();
        referenced.setTarget("refTarget");
        referenced.put("@id", 1L); // usually the parser stores the id under "@id"

        SimpleReferenceTracker rt = new SimpleReferenceTracker();
        rt.put(1L, referenced);

        // Collection JsonObject: first element is a reference, second is a plain value.
        JsonObject collectionJson = new JsonObject();
        JsonObject refElement = new JsonObject();
        refElement.put("@ref", 1L);               // @ref points to id 1
        collectionJson.setItems(new Object[]{ refElement, "plain" });

        ReadOptions ro = new SimpleReadOptions(null);
        SimpleConverter cv = new SimpleConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);
        resolver.callTraverseCollection(collectionJson);

        // After traversal the target should be a Collection containing the resolved
        // reference value and the plain String.
        Object target = collectionJson.getTarget();
        assertTrue(target instanceof Collection);
        List<?> result = new ArrayList<>((Collection<?>) target);
        assertEquals(2, result.size());
        assertEquals("refTarget", result.get(0));
        assertEquals("plain", result.get(1));
    }
}
