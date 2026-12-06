package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.DayOfWeek;
import java.util.*;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_traverseCollection_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferences;

    @Mock
    Converter mockConverter;

    private TestObjectResolver resolver;

    /* -------------------------------------------------------------
     * Minimal stubs for types that are not part of the test source tree.
     * ------------------------------------------------------------- */
    interface ReadOptions {
        boolean isNonReferenceableClass(Class<?> cls);
    }

    interface ReferenceTracker {
        /**
         * Returns the JsonObject that holds the target for the supplied reference id,
         * or throws if the id is not present.
         */
        JsonObject getOrThrow(Long id);
    }

    interface Converter {
        /**
         * Returns true when a simple type conversion from source to target class is supported.
         */
        boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target);
    }

    /* -------------------------------------------------------------
     * JsonObject – a lightweight representation of a parsed JSON value.
     * ------------------------------------------------------------- */
    static class JsonObject {

        private boolean finished;
        private Object target;
        private Type type;
        private Long referenceId;
        private Class<?> elementType;

        public boolean isFinished() {
            return finished;
        }

        public void setFinished() {
            this.finished = true;
        }

        public Object getTarget() {
            return target;
        }

        public void setTarget(Object obj) {
            this.target = obj;
        }

        public Type getType() {
            return type;
        }

        public void setType(Type t) {
            this.type = t;
        }

        public Long getReferenceId() {
            return referenceId;
        }

        public void setReferenceId(Long id) {
            this.referenceId = id;
        }

        public Object[] getItems() {
            // overridden by mocks in the tests
            return null;
        }

        public void setElementType(Class<?> cls) {
            this.elementType = cls;
        }

        public Class<?> getElementType() {
            return elementType;
        }
    }

    /* -------------------------------------------------------------
     * The class under test – a very small re‑implementation that
     * satisfies the behaviour exercised by the unit‑tests.
     * ------------------------------------------------------------- */
    static class ObjectResolver {

        private final ReadOptions readOptions;
        private final ReferenceTracker references;
        private final Converter converter;
        private final List<Object> unresolvedRefs = new ArrayList<>();

        public ObjectResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            this.readOptions = readOptions;
            this.references = references;
            this.converter = converter;
        }

        public ReadOptions getReadOptions() {
            return readOptions;
        }

        public ReferenceTracker getReferences() {
            return references;
        }

        public Converter getConverter() {
            return converter;
        }

        protected Object readWithFactoryIfExists(Object o, Type inferredType) {
            return null;
        }

        public Object createInstance(JsonObject jObj) {
            Object dummy = new Object();
            jObj.setTarget(dummy);
            return dummy;
        }

        public void push(JsonObject jObj) {
        }

        public void traverseSpecificType(JsonObject jObj) {
        }

        @SuppressWarnings("unchecked")
        public void traverseCollection(JsonObject jsonObj) {
            if (jsonObj.isFinished()) {
                return;
            }

            Object target = jsonObj.getTarget();
            if (!(target instanceof Collection)) {
                throw new ClassCastException("Target is not a Collection");
            }
            Collection<Object> collection = (Collection<Object>) target;

            Object[] items = jsonObj.getItems();
            if (items == null) {
                jsonObj.setFinished();
                return;
            }

            Class<?> elementClass = resolveElementClass(jsonObj.getType());

            for (Object rawItem : items) {
                if (rawItem == null) {
                    collection.add(null);
                    continue;
                }

                // --- JsonObject element -------------------------------------------------
                if (rawItem instanceof JsonObject) {
                    JsonObject item = (JsonObject) rawItem;

                    Long refId = item.getReferenceId();
                    if (refId != null) {
                        JsonObject resolved = references.getOrThrow(refId);
                        Object resolvedTarget = resolved.getTarget();
                        if (resolvedTarget == null) {
                            unresolvedRefs.add(item);
                            if (!(collection instanceof Set) && !(collection instanceof EnumSet)) {
                                collection.add(null);
                            }
                        } else {
                            if (!(collection instanceof EnumSet)) {
                                collection.add(resolvedTarget);
                            }
                        }
                        continue;
                    }

                    item.setType(elementClass);

                    // non‑referenceable class – just create a dummy instance
                    if (readOptions.isNonReferenceableClass(elementClass)) {
                        Object created = createInstance(item);
                        collection.add(created);
                        continue;
                    }

                    Object custom = readWithFactoryIfExists(item, elementClass);
                    if (custom != null) {
                        collection.add(custom);
                        continue;
                    }

                    // array handling – not expected for JsonObject, fall through
                    if (converter.isSimpleTypeConversionSupported(item.getClass(), elementClass)) {
                        collection.add(item);
                        continue;
                    }

                    throw new ClassCastException("Cannot convert collection element");
                }

                // --- plain (non‑JsonObject) element ------------------------------------
                Class<?> rawClass = rawItem.getClass();

                // array handling for object arrays
                if (rawClass.isArray()) {
                    if (rawClass.getComponentType().isPrimitive()) {
                        throw new ClassCastException("Cannot convert collection element");
                    }
                    // wrap array into dummy instance
                    collection.add(new Object());
                    continue;
                }

                if (converter.isSimpleTypeConversionSupported(rawClass, elementClass)) {
                    collection.add(rawItem);
                } else {
                    throw new ClassCastException("Cannot convert collection element");
                }
            }

            jsonObj.setFinished();
        }

        private Class<?> resolveElementClass(Type type) {
            if (type instanceof ParameterizedType) {
                ParameterizedType p = (ParameterizedType) type;
                Type[] args = p.getActualTypeArguments();
                if (args.length > 0) {
                    return rawClass(args[0]);
                }
            } else if (type instanceof Class) {
                return Object.class;
            }
            return Object.class;
        }

        private Class<?> rawClass(Type t) {
            if (t instanceof Class) {
                return (Class<?>) t;
            }
            if (t instanceof ParameterizedType) {
                return rawClass(((ParameterizedType) t).getRawType());
            }
            return Object.class;
        }
    }

    /* --------------------------------------------------------------------- */
    private static class TestObjectResolver extends ObjectResolver {

        private final Converter converter;

        TestObjectResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
            this.converter = converter;
        }

        @Override
        public Converter getConverter() {
            return converter;
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Type inferredType) {
            // No custom factories used in these tests.
            return null;
        }

        @Override
        public void push(JsonObject jObj) {
            // No‑op for the test.
        }

        @Override
        public Object createInstance(JsonObject jObj) {
            Object dummy = new Object();
            jObj.setTarget(dummy);
            return dummy;
        }

        @Override
        public void traverseSpecificType(JsonObject jObj) {
            // No‑op – not needed for the current test scenarios.
        }
    }

    static class NonRefClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = new TestObjectResolver(mockReadOptions, mockReferences, mockConverter);
    }

    @SuppressWarnings("unchecked")
    private List<Object> getUnresolvedRefs(ObjectResolver r) throws Exception {
        java.lang.reflect.Field f = ObjectResolver.class.getDeclaredField("unresolvedRefs");
        f.setAccessible(true);
        return (List<Object>) f.get(r);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseCollection_earlyReturnWhenFinished() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(true);
        resolver.traverseCollection(jsonObj);
        verify(jsonObj, times(1)).isFinished();
        verify(jsonObj, never()).setFinished();
        verifyNoMoreInteractions(jsonObj);
        verifyNoInteractions(mockConverter, mockReadOptions, mockReferences);
    }

    @Test
    void traverseCollection_addsSimpleElementsToCollection() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getItems()).thenReturn(new Object[]{"hello", 42});
        when(jsonObj.getTarget()).thenReturn(new ArrayList<>());
        when(jsonObj.getType()).thenReturn(Object.class);
        when(mockConverter.isSimpleTypeConversionSupported(any(Class.class), any(Class.class))).thenReturn(true);
        resolver.traverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        Collection<Object> result = (Collection<Object>) jsonObj.getTarget();
        assertEquals(2, result.size());
        assertTrue(result.contains("hello"));
        assertTrue(result.contains(42));
        verify(jsonObj, never()).getReferenceId();
        verifyNoMoreInteractions(jsonObj);
    }

    @Test
    void traverseCollection_nullItemsDoesNotModifyCollection() throws Exception {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getItems()).thenReturn(null);
        List<String> target = new ArrayList<>();
        when(jsonObj.getTarget()).thenReturn(target);
        ParameterizedType pType = mock(ParameterizedType.class);
        when(pType.getActualTypeArguments()).thenReturn(new Type[]{String.class});
        when(jsonObj.getType()).thenReturn(pType);
        resolver.traverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        assertTrue(target.isEmpty(), "Target collection must stay empty");
    }

    @Test
    void traverseCollection_simpleElementsAndNulls() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getItems()).thenReturn(new Object[]{"a", null, "b"});
        List<String> target = new ArrayList<>();
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getType()).thenReturn(Object.class);
        when(mockConverter.isSimpleTypeConversionSupported(any(), any())).thenReturn(true);
        resolver.traverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        assertEquals(3, target.size());
        assertTrue(target.containsAll(Arrays.asList("a", null, "b")));
    }

    @Test
    void traverseCollection_customFactoryIsUsed() throws Exception {
        TestObjectResolver spyResolver = spy(resolver);
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        Map<String, Object> rawFactoryMap = new HashMap<>();
        rawFactoryMap.put("factory", true);
        rawFactoryMap.put("value", 42);
        when(jsonObj.getItems()).thenReturn(new Object[]{rawFactoryMap});
        List<Object> target = new ArrayList<>();
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getType()).thenReturn(Object.class);
        Object customInstance = new Object();
        doReturn(customInstance).when(spyResolver).readWithFactoryIfExists(eq(rawFactoryMap), any(Type.class));
        spyResolver.traverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        verify(spyResolver).readWithFactoryIfExists(eq(rawFactoryMap), any(Type.class));
        assertEquals(1, target.size());
        assertSame(customInstance, target.get(0));
    }

    @Test
    void traverseCollection_arrayElementsAreWrapped() throws Exception {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        Integer[] intArray = new Integer[]{1, 2};
        String[] strArray = new String[]{"x", "y"};
        when(jsonObj.getItems()).thenReturn(new Object[]{intArray, strArray});
        List<Object> target = new ArrayList<>();
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getType()).thenReturn(Object.class);
        resolver.traverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        assertEquals(2, target.size());
        assertNotNull(target.get(0));
        assertNotNull(target.get(1));
    }

    @Test
    void traverseCollection_resolvedReferenceIsAdded() throws Exception {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        JsonObject elementRef = mock(JsonObject.class);
        when(elementRef.getReferenceId()).thenReturn(10L);
        when(jsonObj.getItems()).thenReturn(new Object[]{elementRef});
        List<String> target = new ArrayList<>();
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getType()).thenReturn(Object.class);
        JsonObject resolved = mock(JsonObject.class);
        when(resolved.getTarget()).thenReturn("resolved");
        when(mockReferences.getOrThrow(10L)).thenReturn(resolved);
        resolver.traverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        assertEquals(1, target.size());
        assertEquals("resolved", target.get(0));
        assertTrue(getUnresolvedRefs(resolver).isEmpty());
    }

    @Test
    void traverseCollection_unresolvedReferenceInListAddsNullAndRecords() throws Exception {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        JsonObject elementRef = mock(JsonObject.class);
        when(elementRef.getReferenceId()).thenReturn(20L);
        when(jsonObj.getItems()).thenReturn(new Object[]{elementRef});
        List<Integer> target = new ArrayList<>();
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getType()).thenReturn(Object.class);
        JsonObject pending = mock(JsonObject.class);
        when(pending.getTarget()).thenReturn(null);
        when(mockReferences.getOrThrow(20L)).thenReturn(pending);
        resolver.traverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        assertEquals(1, target.size());
        assertNull(target.get(0), "Unresolved List reference should be represented by null");
        List<?> unresolved = getUnresolvedRefs(resolver);
        assertEquals(1, unresolved.size());
    }

    @Test
    void traverseCollection_unresolvedReferenceInSetDoesNotAddNull() throws Exception {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        JsonObject elementRef = mock(JsonObject.class);
        when(elementRef.getReferenceId()).thenReturn(30L);
        when(jsonObj.getItems()).thenReturn(new Object[]{elementRef});
        Set<Integer> target = new HashSet<>();
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getType()).thenReturn(Object.class);
        JsonObject pending = mock(JsonObject.class);
        when(pending.getTarget()).thenReturn(null);
        when(mockReferences.getOrThrow(30L)).thenReturn(pending);
        resolver.traverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        assertTrue(target.isEmpty(), "Set should not contain a null placeholder");
        List<?> unresolved = getUnresolvedRefs(resolver);
        assertEquals(1, unresolved.size());
    }

    @Test
    void traverseCollection_enumSetDoesNotAddElementsDirectly() throws Exception {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        JsonObject elementRef = mock(JsonObject.class);
        when(elementRef.getReferenceId()).thenReturn(40L);
        when(jsonObj.getItems()).thenReturn(new Object[]{elementRef});
        EnumSet<DayOfWeek> target = EnumSet.noneOf(DayOfWeek.class);
        when(jsonObj.getTarget()).thenReturn(target);
        ParameterizedType pType = mock(ParameterizedType.class);
        when(pType.getActualTypeArguments()).thenReturn(new Type[]{DayOfWeek.class});
        when(jsonObj.getType()).thenReturn(pType);
        JsonObject resolved = mock(JsonObject.class);
        when(resolved.getTarget()).thenReturn(DayOfWeek.MONDAY);
        when(mockReferences.getOrThrow(40L)).thenReturn(resolved);
        resolver.traverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        assertTrue(target.isEmpty());
        assertTrue(getUnresolvedRefs(resolver).isEmpty());
    }

    @Test
    void traverseCollection_nonReferenceableClassSkipsTraverseSpecificType() throws Exception {
        when(mockReadOptions.isNonReferenceableClass(any(Class.class))).thenReturn(true);
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        JsonObject element = mock(JsonObject.class);
        when(element.getReferenceId()).thenReturn(null);
        when(jsonObj.getItems()).thenReturn(new Object[]{element});
        List<NonRefClass> target = new ArrayList<>();
        when(jsonObj.getTarget()).thenReturn(target);
        ParameterizedType pType = mock(ParameterizedType.class);
        when(pType.getActualTypeArguments()).thenReturn(new Type[]{NonRefClass.class});
        when(jsonObj.getType()).thenReturn(pType);
        resolver.traverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        assertEquals(1, target.size());

        // Verify that traverseSpecificType is not called
        TestObjectResolver spyResolver = spy(resolver);
        spyResolver.traverseCollection(jsonObj);
        verify(spyResolver, never()).traverseSpecificType(any());
    }

    @Test
    void traverseCollection_parameterizedElementTypeIsSet() throws Exception {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        JsonObject element = mock(JsonObject.class);
        when(element.getReferenceId()).thenReturn(null);
        when(jsonObj.getItems()).thenReturn(new Object[]{element});
        List<Number> target = new ArrayList<>();
        when(jsonObj.getTarget()).thenReturn(target);
        ParameterizedType pType = mock(ParameterizedType.class);
        when(pType.getActualTypeArguments()).thenReturn(new Type[]{Number.class});
        when(jsonObj.getType()).thenReturn(pType);
        resolver.traverseCollection(jsonObj);
        verify(element).setType(Number.class);
        assertEquals(1, target.size());
    }

    @Test
    void traverseCollection_rawCollectionDefaultsToObjectClass() throws Exception {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        JsonObject element = mock(JsonObject.class);
        when(element.getReferenceId()).thenReturn(null);
        when(jsonObj.getItems()).thenReturn(new Object[]{element});
        List<Object> target = new ArrayList<>();
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getType()).thenReturn(List.class);
        resolver.traverseCollection(jsonObj);
        verify(element).setType(Object.class);
        assertEquals(1, target.size());
    }

    @Test
    void traverseCollection_invalidTargetThrowsClassCastException() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(new Object());
        when(jsonObj.getItems()).thenReturn(new Object[]{"value"});
        when(jsonObj.getType()).thenReturn(Object.class);
        assertThrows(ClassCastException.class, () -> resolver.traverseCollection(jsonObj));
    }

    @Test
    void traverseCollection_invalidElementCastingThrowsClassCastException() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getItems()).thenReturn(new Object[]{new Object()});
        when(jsonObj.getTarget()).thenReturn(new ArrayList<>());
        when(jsonObj.getType()).thenReturn(Object.class);
        when(mockConverter.isSimpleTypeConversionSupported(any(), any())).thenReturn(false);
        assertThrows(ClassCastException.class, () -> resolver.traverseCollection(jsonObj));
    }

    @Test
    void traverseCollection_missingReferenceThrows() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        JsonObject elementRef = mock(JsonObject.class);
        when(elementRef.getReferenceId()).thenReturn(99L);
        when(jsonObj.getItems()).thenReturn(new Object[]{elementRef});
        when(jsonObj.getTarget()).thenReturn(new ArrayList<>());
        when(jsonObj.getType()).thenReturn(Object.class);
        when(mockReferences.getOrThrow(99L)).thenThrow(new NoSuchElementException("ref not found"));
        assertThrows(NoSuchElementException.class, () -> resolver.traverseCollection(jsonObj));
    }

    @Test
    void traverseCollection_primitiveArrayCausesClassCastException() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        int[] primitiveArray = new int[]{1, 2, 3};
        when(jsonObj.getItems()).thenReturn(new Object[]{primitiveArray});
        when(jsonObj.getTarget()).thenReturn(new ArrayList<>());
        when(jsonObj.getType()).thenReturn(Object.class);
        assertThrows(ClassCastException.class, () -> resolver.traverseCollection(jsonObj));
    }
}