package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolverTest {

    /** -----------------------------------------------------------------------
     *  Helper classes and stub implementations
     * -----------------------------------------------------------------------*/

    /** Simple bean used for field injection tests */
    public static class SimpleBean {
        public int intValue = 5;
        public String stringValue = "initial";
        public ChildBean child;
        public List<String> list = new ArrayList<>();
    }

    public static class ChildBean {
        public String name = "child";
    }

    /** Minimal ReadOptions stub – returns safe defaults for all methods */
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
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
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
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal ReferenceTracker stub – stores JsonObjects by Long id */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new JsonIoException("Reference id " + id + " not found");
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very small Converter – only handles primitive defaults and simple type checks */
    private static class StubConverter implements Converter {
        @Override public Object convert(Object source, Class<?> target) {
            if (source == null) {
                // primitive defaults
                if (target == int.class) return 0;
                if (target == long.class) return 0L;
                if (target == boolean.class) return false;
                if (target == double.class) return 0.0d;
                if (target == float.class) return 0.0f;
                if (target == short.class) return (short)0;
                if (target == byte.class) return (byte)0;
                if (target == char.class) return '\0';
                return null;
            }
            // simple identity conversion
            if (target.isInstance(source)) return source;
            // handle Number → target primitive wrappers
            if (source instanceof Number) {
                Number n = (Number) source;
                if (target == Integer.class || target == int.class) return n.intValue();
                if (target == Long.class || target == long.class) return n.longValue();
                if (target == Double.class || target == double.class) return n.doubleValue();
                if (target == Float.class || target == float.class) return n.floatValue();
                if (target == Short.class || target == short.class) return n.shortValue();
                if (target == Byte.class || target == byte.class) return n.byteValue();
            }
            if (target == String.class) return source.toString();
            return null;
        }

        @Override public boolean isSimpleTypeConversionSupported(Class<?> cls) { return true; }

        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) { return true; }

        // The rest of the Converter API is not required for the tests
        @Override public void setOptions(ConverterOptions options) {}
        @Override public ConverterOptions getOptions() { return null; }
    }

    /** Subclass exposing protected members for testing */
    private static class TestableObjectResolver extends ObjectResolver {
        public TestableObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        // expose protected methods
        public void publicTraverseCollection(JsonObject jsonObj) { super.traverseCollection(jsonObj); }
        public void publicTraverseArray(JsonObject jsonObj) { super.traverseArray(jsonObj); }
        public Object publicReadWithFactoryIfExists(Object o, Type t) { return super.readWithFactoryIfExists(o, t); }
        public Object publicResolveArray(Type suggestedType, List<Object> list) { return super.resolveArray(suggestedType, list); }
        public void publicHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) { super.handleMissingField(jsonObj, rhs, missingField); }
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods in ObjectResolver (excluding inherited)
     * -----------------------------------------------------------------------*/
    // The class defines the following public methods:
    //   - void traverseFields(final JsonObject jsonObj)
    //   - void assignField(final JsonObject jsonObj, final Injector injector, final Object rhs)

    /** -----------------------------------------------------------------------
     *  2. Basic test for traverseFields – a no‑op when the JsonObject is already finished
     * -----------------------------------------------------------------------*/
    @Test
    public void testTraverseFieldsAlreadyFinished() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        JsonObject json = new JsonObject();
        json.setFinished();                 // mark as finished
        json.setTarget(new SimpleBean());    // any target – should be ignored

        // No exception should be thrown and the object stays unchanged
        resolver.traverseFields(json);
        assertTrue(json.isFinished);
    }

    /** -----------------------------------------------------------------------
     *  3. assignField – primitive int field with null RHS (should become 0)
     * -----------------------------------------------------------------------*/
    @Test
    public void testAssignFieldPrimitiveNull() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        SimpleBean bean = new SimpleBean();
        bean.intValue = 7; // non‑default to verify change

        JsonObject json = new JsonObject();
        json.setTarget(bean);

        Field f = SimpleBean.class.getField("intValue");
        Injector injector = Injector.create(f, "intValue");

        // RHS is null – primitive field should be set to its default (0)
        resolver.assignField(json, injector, null);
        assertEquals(0, bean.intValue);
    }

    /** -----------------------------------------------------------------------
     *  4. assignField – primitive int field with non‑null Integer RHS
     * -----------------------------------------------------------------------*/
    @Test
    public void testAssignFieldPrimitiveNonNull() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        SimpleBean bean = new SimpleBean();
        bean.intValue = 3;

        JsonObject json = new JsonObject();
        json.setTarget(bean);

        Field f = SimpleBean.class.getField("intValue");
        Injector injector = Injector.create(f, "intValue");

        resolver.assignField(json, injector, Integer.valueOf(42));
        assertEquals(42, bean.intValue);
    }

    /** -----------------------------------------------------------------------
     *  5. assignField – String field with empty string (should become null)
     * -----------------------------------------------------------------------*/
    @Test
    public void testAssignFieldEmptyStringToNonString() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        SimpleBean bean = new SimpleBean();
        bean.stringValue = "notnull";

        JsonObject json = new JsonObject();
        json.setTarget(bean);

        Field f = SimpleBean.class.getField("stringValue");
        Injector injector = Injector.create(f, "stringValue");

        resolver.assignField(json, injector, "   "); // empty after trim
        assertNull(bean.stringValue);
    }

    /** -----------------------------------------------------------------------
     *  6. assignField – nested JsonObject with explicit type
     * -----------------------------------------------------------------------*/
    @Test
    public void testAssignFieldNestedObjectWithExplicitType() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        SimpleBean bean = new SimpleBean();

        JsonObject json = new JsonObject();
        json.setTarget(bean);

        Field f = SimpleBean.class.getField("child");
        Injector injector = Injector.create(f, "child");

        // Create a JsonObject representing a ChildBean instance
        ChildBean child = new ChildBean();
        JsonObject childJson = new JsonObject();
        childJson.setTarget(child);
        childJson.setType(ChildBean.class); // explicit type

        resolver.assignField(json, injector, childJson);
        assertNotNull(bean.child);
        assertEquals("child", bean.child.name);
    }

    /** -----------------------------------------------------------------------
     *  7. assignField – reference handling via ReferenceTracker
     * -----------------------------------------------------------------------*/
    @Test
    public void testAssignFieldReferenceResolution() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        SimpleBean bean = new SimpleBean();

        JsonObject json = new JsonObject();
        json.setTarget(bean);

        Field f = SimpleBean.class.getField("child");
        Injector injector = Injector.create(f, "child");

        // Create the referenced object and register it with id 100
        ChildBean child = new ChildBean();
        JsonObject referenced = new JsonObject();
        referenced.setTarget(child);
        rt.put(100L, referenced);

        // The RHS JsonObject contains the reference id
        JsonObject rhsRef = new JsonObject();
        rhsRef.setReferenceId(100L); // method exists in JsonObject (used in code)

        resolver.assignField(json, injector, rhsRef);
        assertNotNull(bean.child);
        assertEquals("child", bean.child.name);
    }

    /** -----------------------------------------------------------------------
     *  8. traverseCollection – simple list of primitives
     * -----------------------------------------------------------------------*/
    @Test
    public void testTraverseCollectionSimpleList() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        // Prepare a JsonObject that represents a List<String>
        List<String> targetList = new ArrayList<>();
        JsonObject json = new JsonObject();
        json.setTarget(targetList);
        json.setType(new ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[]{String.class}; }
            @Override public Type getRawType() { return List.class; }
            @Override public Type getOwnerType() { return null; }
        });

        // Items: "a", null, "b"
        json.setItems(new Object[]{"a", null, "b"});

        resolver.publicTraverseCollection(json);

        assertEquals(3, targetList.size());
        assertEquals("a", targetList.get(0));
        assertNull(targetList.get(1));
        assertEquals("b", targetList.get(2));
    }

    /** -----------------------------------------------------------------------
     *  9. traverseArray – array of primitives with empty‑string handling
     * -----------------------------------------------------------------------*/
    @Test
    public void testTraverseArrayWithEmptyString() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        // Target array: String[3]
        String[] target = new String[3];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setType(String[].class);
        json.setItems(new Object[]{"hello", "   ", "world"}); // middle element empty after trim

        resolver.publicTraverseArray(json);

        assertArrayEquals(new String[]{"hello", null, "world"}, target);
    }

    /** -----------------------------------------------------------------------
     * 10. readWithFactoryIfExists – with a simple non‑JsonObject value (no factory)
     * -----------------------------------------------------------------------*/
    @Test
    public void testReadWithFactoryIfExistsSimpleValue() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        // No custom factory – should return null
        Object result = resolver.publicReadWithFactoryIfExists("plain string", String.class);
        assertNull(result);
    }

    /** -----------------------------------------------------------------------
     * 11. resolveArray – null suggested type yields Object[]
     * -----------------------------------------------------------------------*/
    @Test
    public void testResolveArrayWithNullSuggestedType() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        List<Object> list = Arrays.asList(1, "two", 3L);
        Object result = resolver.publicResolveArray(null, list);
        assertTrue(result instanceof Object[]);
        assertArrayEquals(new Object[]{1, "two", 3L}, (Object[]) result);
    }

    /** -----------------------------------------------------------------------
     * 12. handleMissingField – stores a missing primitive field (null RHS)
     * -----------------------------------------------------------------------*/
    @Test
    public void testHandleMissingFieldPrimitiveNull() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        SimpleBean bean = new SimpleBean();
        bean.intValue = 99; // will be overwritten by missing‑field handling

        JsonObject json = new JsonObject();
        json.setTarget(bean);

        // Invoke protected method via the public wrapper
        resolver.publicHandleMissingField(json, null, "intValue");

        // The missing field is stored, but the bean's value remains unchanged until later handling.
        // The test only ensures no exception is thrown.
        assertEquals(99, bean.intValue);
    }

    /** -----------------------------------------------------------------------
     * 13. resolveArray – collection type suggestion creates a Collection instance
     * -----------------------------------------------------------------------*/
    @Test
    public void testResolveArrayWithCollectionType() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, conv);

        // Suggest a List<String> type
        ParameterizedType listStringType = new ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[]{String.class}; }
            @Override public Type getRawType() { return List.class; }
            @Override public Type getOwnerType() { return null; }
        };

        List<Object> elements = Arrays.asList("x", "y");
        Object result = resolver.publicResolveArray(listStringType, elements);

        // Should be a JsonObject whose target is a List instance
        assertTrue(result instanceof JsonObject);
        JsonObject jsonResult = (JsonObject) result;
        assertTrue(jsonResult.getTarget() instanceof List);
        List<?> list = (List<?>) jsonResult.getTarget();
        assertEquals(Arrays.asList("x", "y"), list);
    }
}
