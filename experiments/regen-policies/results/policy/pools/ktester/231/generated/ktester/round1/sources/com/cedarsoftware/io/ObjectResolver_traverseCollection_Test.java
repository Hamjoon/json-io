package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ObjectResolver_traverseCollection_Test {

    /**
     * The resolver under test – a concrete subclass that exposes the protected method.
     */
    private TestableObjectResolver resolver;

    /**
     * Mocks for the collaborators required by {@link ObjectResolver}.
     */
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferences;

    @Mock
//     private Converter mockConverter;

    /**
     * Simple collection used as the target of the {@link JsonObject}.
     */
    private List<Object> targetCollection;

    /**
     * Simple generic type holder used to create ParameterizedType instances.
     */
    private static abstract class TypeReference<T> {

        private final Type type;

        protected TypeReference() {
            ParameterizedType superClass = (ParameterizedType) getClass().getGenericSuperclass();
            this.type = superClass.getActualTypeArguments()[0];
        }

        public Type getType() {
            return type;
        }
    }

    /**
     * Dummy class used for the non‑referenceable test.
     */
    private static class SomeClass {
    }

    /**
     * Concrete subclass that only adds a public wrapper for the protected
     * {@code traverseCollection} method.
     */
    private static class TestableObjectResolver extends ObjectResolver {

//         TestableObjectResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        /**
         * Exposes the protected {@code traverseCollection} for testing.
         */
        void invokeTraverseCollection(JsonObject jsonObj) {
            traverseCollection(jsonObj);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh collection for each test.
        targetCollection = new ArrayList<>();
        // Create the concrete resolver, injecting the mocked collaborators.
        resolver = new TestableObjectResolver(mockReadOptions, mockReferences, mockConverter);
        // Lenient stubs for the converter – the implementation sometimes calls the
        // method with one argument and sometimes with two.
        lenient().when(mockConverter.isSimpleTypeConversionSupported(any(Class.class))).thenReturn(true);
        lenient().when(mockConverter.isSimpleTypeConversionSupported(any(Class.class), any(Class.class))).thenReturn(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockReadOptions, mockReferences, mockConverter);
    }

    /**
     * Helper to read the private {@code index} field of {@link Resolver.UnresolvedReference}
     * via reflection (the field is private in the library).
     */
    private int getUnresolvedIndex(Resolver.UnresolvedReference ref) {
        try {
            Field f = Resolver.UnresolvedReference.class.getDeclaredField("index");
            f.setAccessible(true);
            return (int) f.get(ref);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies that simple (non‑reference, non‑array) elements are added to the collection
     * unchanged when the converter reports that simple‑type conversion is supported.
     */
    @Test
    void testTraverseCollection_simpleElementsAdded() {
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(targetCollection);
        jsonObj.setItems(new Object[] { 42, "hello" });
        jsonObj.setType(List.class);
        resolver.invokeTraverseCollection(jsonObj);
        assertEquals(2, targetCollection.size(), "Collection should contain two elements");
        assertEquals(42, targetCollection.get(0));
        assertEquals("hello", targetCollection.get(1));
    }

    /**
     * Verifies that a {@code null} element in the items array is added as {@code null}
     * to the target collection.
     */
    @Test
    void testTraverseCollection_nullElementHandled() {
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(targetCollection);
        jsonObj.setItems(new Object[] { null, "world" });
        jsonObj.setType(List.class);
        resolver.invokeTraverseCollection(jsonObj);
        assertEquals(2, targetCollection.size());
        assertNull(targetCollection.get(0), "First element should be null");
        assertEquals("world", targetCollection.get(1));
    }

    @Test
    void testEarlyExitWhenJsonObjectAlreadyFinished() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(true);
        resolver.invokeTraverseCollection(jsonObj);
        // The method should simply return; we only verify that no further
        // interactions with collaborators occur.
        verifyNoInteractions(mockConverter, mockReadOptions, mockReferences);
    }

    @Test
    void testNoItemsArrayMethodExitsAfterMarkingFinished() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(new ArrayList<>());
        when(jsonObj.getItems()).thenReturn(null);
        when(jsonObj.getType()).thenReturn(List.class);
        resolver.invokeTraverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        verifyNoInteractions(mockConverter, mockReadOptions, mockReferences);
    }

    @Test
    void testEmptyItemsArrayCollectionUnchanged() {
        Set<String> prePopulated = new HashSet<>(Set.of("x", "y"));
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(prePopulated);
        when(jsonObj.getItems()).thenReturn(new Object[0]);
        when(jsonObj.getType()).thenReturn(Set.class);
        resolver.invokeTraverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        assertEquals(Set.of("x", "y"), prePopulated);
        verifyNoInteractions(mockConverter, mockReadOptions, mockReferences);
    }

    @Test
    void testCustomFactoryConversionSpecialObjectAdded() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(new LinkedList<>());
        when(jsonObj.getItems()).thenReturn(new Object[] { "custom" });
        when(jsonObj.getType()).thenReturn(List.class);
        // Use a spy so we can stub the protected method.
        TestableObjectResolver spyResolver = spy(resolver);
        Object special = new Object();
        doReturn(special).when(spyResolver).readWithFactoryIfExists("custom", Object.class);
        spyResolver.invokeTraverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        LinkedList<?> list = (LinkedList<?>) jsonObj.getTarget();
        assertEquals(1, list.size());
        assertSame(special, list.getFirst());
    }

    @Test
    void testArrayElementInsideCollectionNestedArrayHandling() throws Exception {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(targetCollection);
        String[] innerArray = new String[] { "a", "b" };
        when(jsonObj.getItems()).thenReturn(new Object[] { innerArray });
        ParameterizedType listStringType = (ParameterizedType) ((new TypeReference<List<String>>() {
        })).getType();
        when(jsonObj.getType()).thenReturn(listStringType);
        TestableObjectResolver spyResolver = spy(resolver);
        doAnswer(inv -> {
            JsonObject jo = inv.getArgument(0);
            List<String> created = new ArrayList<>(Arrays.asList("a", "b"));
            jo.setTarget(created);
            return null;
        }).when(spyResolver).createInstance(any(JsonObject.class));
        doNothing().when(spyResolver).push(any(JsonObject.class));
        spyResolver.invokeTraverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        assertEquals(1, targetCollection.size());
        @SuppressWarnings("unchecked")
        List<String> added = (List<String>) targetCollection.get(0);
        assertEquals(List.of("a", "b"), added);
    }

    @Test
    void testReferenceElementResolvedTargetAdded() {
        JsonObject refJsonObj = mock(JsonObject.class);
        when(refJsonObj.getReferenceId()).thenReturn(123L);
        JsonObject resolvedJsonObj = mock(JsonObject.class);
        when(resolvedJsonObj.getTarget()).thenReturn("resolved");
        when(mockReferences.getOrThrow(123L)).thenReturn(resolvedJsonObj);
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(new LinkedList<>());
        when(jsonObj.getItems()).thenReturn(new Object[] { refJsonObj });
        when(jsonObj.getType()).thenReturn(List.class);
        resolver.invokeTraverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        LinkedList<?> list = (LinkedList<?>) jsonObj.getTarget();
        assertEquals(1, list.size());
        assertEquals("resolved", list.getFirst());
        assertTrue(getUnresolvedRefs(resolver).isEmpty());
    }

    @Test
    void testReferenceElementUnresolved_ListAddsNullAndRecordsUnresolved() {
        JsonObject refJsonObj = mock(JsonObject.class);
        when(refJsonObj.getReferenceId()).thenReturn(456L);
        JsonObject emptyJsonObj = mock(JsonObject.class);
        when(emptyJsonObj.getTarget()).thenReturn(null);
        when(mockReferences.getOrThrow(456L)).thenReturn(emptyJsonObj);
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(new ArrayList<>());
        when(jsonObj.getItems()).thenReturn(new Object[] { refJsonObj });
        when(jsonObj.getType()).thenReturn(List.class);
        resolver.invokeTraverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        List<?> list = (List<?>) jsonObj.getTarget();
        assertEquals(1, list.size());
        assertNull(list.get(0));
        List<Resolver.UnresolvedReference> unresolved = getUnresolvedRefs(resolver);
        assertEquals(1, unresolved.size());
        assertEquals(0, getUnresolvedIndex(unresolved.get(0)));
    }

    @Test
    void testReferenceElementUnresolved_SetDoesNotAddNullButRecordsUnresolved() {
        JsonObject refJsonObj = mock(JsonObject.class);
        when(refJsonObj.getReferenceId()).thenReturn(789L);
        JsonObject emptyJsonObj = mock(JsonObject.class);
        when(emptyJsonObj.getTarget()).thenReturn(null);
        when(mockReferences.getOrThrow(789L)).thenReturn(emptyJsonObj);
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        Set<Object> set = new HashSet<>();
        when(jsonObj.getTarget()).thenReturn(set);
        when(jsonObj.getItems()).thenReturn(new Object[] { refJsonObj });
        when(jsonObj.getType()).thenReturn(Set.class);
        resolver.invokeTraverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        assertTrue(set.isEmpty());
        List<Resolver.UnresolvedReference> unresolved = getUnresolvedRefs(resolver);
        assertEquals(1, unresolved.size());
        assertEquals(0, getUnresolvedIndex(unresolved.get(0)));
    }

    @Test
    void testNonReferenceableClassTraverseSpecificTypeSkipped() {
        JsonObject element = mock(JsonObject.class);
        when(element.getReferenceId()).thenReturn(null);
        doReturn((Class<?>) SomeClass.class).when(element).getRawType();
        when(element.getTarget()).thenReturn(null);
        doReturn(null).when(resolver).readWithFactoryIfExists(any(), any());
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(new ArrayList<>());
        when(jsonObj.getItems()).thenReturn(new Object[] { element });
        when(jsonObj.getType()).thenReturn(List.class);
        when(mockReadOptions.isNonReferenceableClass(SomeClass.class)).thenReturn(true);
        TestableObjectResolver spyResolver = spy(resolver);
        doAnswer(inv -> {
            JsonObject jo = inv.getArgument(0);
            jo.setTarget(new SomeClass());
            return null;
        }).when(spyResolver).createInstance(any(JsonObject.class));
        spyResolver.invokeTraverseCollection(jsonObj);
        verify(jsonObj).setFinished();
        verify(spyResolver).createInstance(any(JsonObject.class));
        verify(spyResolver, never()).traverseSpecificType(any(JsonObject.class));
        List<?> list = (List<?>) jsonObj.getTarget();
        assertEquals(1, list.size());
        assertTrue(list.get(0) instanceof SomeClass);
    }

    @Test
    void testNullJsonObjectArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> resolver.invokeTraverseCollection(null));
    }

    @Test
    void testTargetObjectNotACollectionThrowsClassCastException() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn("I am not a collection");
        when(jsonObj.getItems()).thenReturn(new Object[] { "x" });
        when(jsonObj.getType()).thenReturn(String.class);
        assertThrows(ClassCastException.class, () -> resolver.invokeTraverseCollection(jsonObj));
    }

    @Test
    void testUnsupportedElementTypeThrowsClassCastException() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(new ArrayList<>());
        when(jsonObj.getItems()).thenReturn(new Object[] { new Date() });
        when(jsonObj.getType()).thenReturn(List.class);
        TestableObjectResolver spyResolver = spy(resolver);
        doReturn(null).when(spyResolver).readWithFactoryIfExists(any(), any());
        assertThrows(ClassCastException.class, () -> spyResolver.invokeTraverseCollection(jsonObj));
    }

    @Test
    void testPrimitiveArrayElementThrowsClassCastException() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(new ArrayList<>());
        when(jsonObj.getItems()).thenReturn(new Object[] { new int[] { 1, 2, 3 } });
        ParameterizedType listIntType = (ParameterizedType) ((new TypeReference<List<Integer>>() {
        })).getType();
        when(jsonObj.getType()).thenReturn(listIntType);
        assertThrows(ClassCastException.class, () -> resolver.invokeTraverseCollection(jsonObj));
    }

    @Test
    void testNullTargetCollectionThrowsNPE() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getItems()).thenReturn(new Object[] { "value" });
        when(jsonObj.getType()).thenReturn(List.class);
        assertThrows(NullPointerException.class, () -> resolver.invokeTraverseCollection(jsonObj));
    }

    @Test
    void testReferenceResolutionThrowsExceptionPropagates() {
        JsonObject refJsonObj = mock(JsonObject.class);
        when(refJsonObj.getReferenceId()).thenReturn(999L);
        when(mockReferences.getOrThrow(999L)).thenThrow(new IllegalStateException("boom"));
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(new ArrayList<>());
        when(jsonObj.getItems()).thenReturn(new Object[] { refJsonObj });
        when(jsonObj.getType()).thenReturn(List.class);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.invokeTraverseCollection(jsonObj));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Retrieves the protected {@code unresolvedRefs} list via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<Resolver.UnresolvedReference> getUnresolvedRefs(Object resolverInstance) {
        try {
            Field f = Resolver.class.getDeclaredField("unresolvedRefs");
            f.setAccessible(true);
            return (List<Resolver.UnresolvedReference>) f.get(resolverInstance);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testNullTargetCollectionThrowsClassCastException() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getItems()).thenReturn(new Object[] { "value" });
        when(jsonObj.getType()).thenReturn(List.class);
        assertThrows(ClassCastException.class, () -> resolver.invokeTraverseCollection(jsonObj));
    }
}