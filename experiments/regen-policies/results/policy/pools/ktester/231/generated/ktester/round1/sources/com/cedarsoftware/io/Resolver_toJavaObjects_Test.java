package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Type;
import java.lang.reflect.Field;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- correct Converter type
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_toJavaObjects_Test {

    // -----------------------------------------------------------------------
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    // concrete subclass of Resolver
    TestResolver resolver;

    // spy to verify protected method calls
    @Spy
    TestResolver spyResolver;

    /**
     * A very small concrete subclass of {@link Resolver}.  All abstract methods
     * are implemented as no‑ops or simple stubs because the tests focus solely
     * on {@link Resolver#toJavaObjects(JsonObject, Type)}.
     */
    static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        // -------------------------------------------------------------------
        // Abstract methods – stub implementations
        // -------------------------------------------------------------------
        @Override
        protected Object readWithFactoryIfExists(final Object o, final Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(Type suggestedType, java.util.List<Object> list) {
            return null;
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
            // no‑op
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public void traverseFields(final JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            // Default behaviour – subclasses/tests can spy and stub this method.
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
        // The remaining protected methods used by the base class are already
        // provided by Resolver (e.g., createInstance, getReferences, etc.).
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete resolver instance with mocked collaborators
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        // Wrap it in a spy so we can stub/verify protected methods
        spyResolver = spy(resolver);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /**
     * Sets a (possibly private) field on the given object via reflection.
     */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns a fresh mock {@link JsonObject} with the {@code isFinished} field initialised to {@code false}.
     */
    private JsonObject freshJsonObjectMock() {
        JsonObject mock = mock(JsonObject.class);
        setField(mock, "isFinished", false);
        return mock;
    }

    @Test
    void toJavaObjects_nullRoot_returnsNull() {
        assertNull(spyResolver.toJavaObjects(null, Object.class));
    }

    @Test
    void toJavaObjects_rootAlreadyFinished_returnsTarget() {
        JsonObject root = mock(JsonObject.class);
        when(root.isFinished()).thenReturn(true);
        when(root.getTarget()).thenReturn("alreadyFinishedTarget");
        Object result = spyResolver.toJavaObjects(root, String.class);
        assertEquals("alreadyFinishedTarget", result);
        // No instance creation or traversal should happen
        verify(spyResolver, never()).createInstance(any());
        verify(spyResolver, never()).traverseJsonObject(any());
    }

    @Test
    void toJavaObjects_rootNotFinished_createsInstanceAndTraverses() {
        // ----- arrange -------------------------------------------------------
        JsonObject root = mock(JsonObject.class);
        when(root.isFinished()).thenReturn(false);
        // Simulate a missing type on the JsonObject so that setType is exercised
        when(root.getType()).thenReturn(null);
        // Stub setType – we only need to ensure it is called
        doNothing().when(root).setType(any());
        // createInstance will be stubbed to return a fresh object that is NOT finished
        Object createdInstance = new Object();
        doReturn(createdInstance).when(spyResolver).createInstance(root);
        // After creation the root is still not finished, so traverseJsonObject should be called
        when(spyResolver.traverseJsonObject(root)).thenReturn("traversalResult");
        // ----- act -----------------------------------------------------------
        Object result = spyResolver.toJavaObjects(root, Integer.class);
        // ----- assert --------------------------------------------------------
        assertEquals("traversalResult", result);
        // Verify that type was set because it was initially null
        verify(root).setType(Integer.class);
        // Verify that instance creation was attempted
        verify(spyResolver).createInstance(root);
        // Verify that traversal was performed
        verify(spyResolver).traverseJsonObject(root);
    }

    @Test
    void toJavaObjects_rootNotFinished_instanceBecomesFinished_returnsInstance() {
        // ----- arrange -------------------------------------------------------
        JsonObject root = mock(JsonObject.class);
        when(root.isFinished()).thenReturn(false);
        when(root.getType()).thenReturn(null);
        doNothing().when(root).setType(any());
        // Simulate createInstance returning an object that is already marked as finished.
        doAnswer(invocation -> {
            // after creation, pretend the root is now finished
            when(root.isFinished()).thenReturn(true);
            when(root.getTarget()).thenReturn("instanceFinishedTarget");
            // the actual instance is irrelevant
            return new Object();
        }).when(spyResolver).createInstance(root);
        // ----- act -----------------------------------------------------------
        Object result = spyResolver.toJavaObjects(root, String.class);
        // ----- assert --------------------------------------------------------
        assertEquals("instanceFinishedTarget", result);
        // traverseJsonObject must NOT be called because the root became finished
        verify(spyResolver, never()).traverseJsonObject(any());
    }

    @Test
    void toJavaObjects_referenceIsResolved_returnsReferencedJsonObject() {
        // arrange
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(true);
        // reference id
        setField(root, "refId", 1L);
        // the object stored in the reference map
        JsonObject referenced = freshJsonObjectMock();
        // stub the ReferenceTracker to return the referenced object
        when(spyResolver.getReferences()).thenReturn(mockReferenceTracker);
        when(mockReferenceTracker.get(1L)).thenReturn(referenced);
        // act
        Object result = spyResolver.toJavaObjects(root, String.class);
        // assert – the method should return the *referenced* JsonObject itself
        assertSame(referenced, result);
        // No further processing should happen
        verify(spyResolver, never()).createInstance(any());
        verify(spyResolver, never()).traverseJsonObject(any());
    }

    @Test
    void toJavaObjects_referenceMissingContinuesProcessing() {
        // arrange
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(true);
        // id not present in the map
        setField(root, "refId", 99L);
        when(spyResolver.getReferences()).thenReturn(mockReferenceTracker);
        when(mockReferenceTracker.get(99L)).thenReturn(null);
        // after the failed lookup the code sets rootObj to null, so the method returns null.
        // This matches the actual implementation.
        Object result = spyResolver.toJavaObjects(root, Integer.class);
        assertNull(result);
    }

    @Test
    void toJavaObjects_referenceResolvedFinishedObjectReturnedDirectly() {
        // root is a reference that resolves to a JsonObject that is already finished.
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(true);
        setField(root, "refId", 2L);
        JsonObject resolved = freshJsonObjectMock();
        setField(resolved, "isFinished", true);
        when(spyResolver.getReferences()).thenReturn(mockReferenceTracker);
        when(mockReferenceTracker.get(2L)).thenReturn(resolved);
        Object result = spyResolver.toJavaObjects(root, Object.class);
        assertSame(resolved, result);
        // No traversal – the early‑return short‑circuits.
        verify(spyResolver, never()).traverseJsonObject(any());
    }

    @Test
    void toJavaObjects_typeAlreadySetNoOverride() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        // already set
        when(root.getType()).thenReturn(List.class);
        when(root.getTarget()).thenReturn(null);
        setField(root, "isFinished", false);
        // createInstance should be called with the existing type
        doReturn(new ArrayList<>()).when(spyResolver).createInstance(root);
        when(spyResolver.traverseJsonObject(root)).thenReturn("listResult");
        Object result = spyResolver.toJavaObjects(root, Set.class);
        assertEquals("listResult", result);
        // verify that setType was NOT called (type already present)
        verify(root, never()).setType(any());
        verify(spyResolver).createInstance(root);
        verify(spyResolver).traverseJsonObject(root);
    }

    @Test
    void toJavaObjects_existingTargetAndFinishedAfterCheck_returnsTarget() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(null);
        Set<String> existing = new HashSet<>(Arrays.asList("a", "b"));
        when(root.getTarget()).thenReturn(existing);
        // after getTarget() call the JsonObject becomes finished
        doAnswer(invocation -> {
            setField(root, "isFinished", true);
            return existing;
        }).when(root).getTarget();
        Object result = spyResolver.toJavaObjects(root, Set.class);
        assertSame(existing, result);
        verify(spyResolver, never()).traverseJsonObject(any());
    }

    @Test
    void toJavaObjects_createInstanceThrowsException_propagates() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(null);
        doThrow(new IllegalStateException("cannot create")).when(spyResolver).createInstance(root);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyResolver.toJavaObjects(root, Object.class));
        assertEquals("cannot create", ex.getMessage());
    }

    @Test
    void toJavaObjects_typeSetCreateInstanceMarksFinished_returnsInstance() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(Map.class);
        // createInstance creates a HashMap and marks the JsonObject finished
        doAnswer(invocation -> {
            setField(root, "isFinished", true);
            return new HashMap<>();
        }).when(spyResolver).createInstance(root);
        Object result = spyResolver.toJavaObjects(root, HashMap.class);
        assertTrue(result instanceof HashMap);
        verify(spyResolver, never()).traverseJsonObject(any());
    }

    @Test
    void toJavaObjects_typeSetCreateInstanceNotFinished_traverses() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(TreeSet.class);
        // createInstance returns a TreeSet but does NOT mark finished
        doReturn(new TreeSet<>()).when(spyResolver).createInstance(root);
        when(spyResolver.traverseJsonObject(root)).thenReturn("traversed");
        Object result = spyResolver.toJavaObjects(root, TreeSet.class);
        assertEquals("traversed", result);
        verify(spyResolver).traverseJsonObject(root);
    }

    @Test
    void toJavaObjects_referenceTrackerNull_throwsNPE() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(true);
        setField(root, "refId", 5L);
        // make getReferences() return null
        when(spyResolver.getReferences()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> spyResolver.toJavaObjects(root, String.class));
    }

    @Test
    void toJavaObjects_isReferenceThrows_propagates() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenThrow(new IllegalStateException("isReference failed"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyResolver.toJavaObjects(root, Object.class));
        assertEquals("isReference failed", ex.getMessage());
    }

    @Test
    void toJavaObjects_setTypeThrows_propagates() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(null);
        // setType throws
        doThrow(new IllegalArgumentException("type not allowed")).when(root).setType(any());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spyResolver.toJavaObjects(root, null));
        assertEquals("type not allowed", ex.getMessage());
    }

    @Test
    void toJavaObjects_traverseJsonObjectThrows_propagates() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(null);
        doNothing().when(root).setType(any());
        doReturn(new Object()).when(spyResolver).createInstance(root);
        when(spyResolver.traverseJsonObject(root)).thenThrow(new RuntimeException("traverse failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyResolver.toJavaObjects(root, Map.class));
        assertEquals("traverse failed", ex.getMessage());
    }

    @Test
    void toJavaObjects_getTargetThrows_propagates() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        setField(root, "isFinished", true);
        when(root.getTarget()).thenThrow(new IllegalStateException("target error"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyResolver.toJavaObjects(root, List.class));
        assertEquals("target error", ex.getMessage());
    }

    @Test
    void toJavaObjects_setTypeThrows_propagate() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(null);
        // setType throws
        doThrow(new IllegalArgumentException("type not allowed")).when(root).setType(any());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spyResolver.toJavaObjects(root, null));
        assertEquals("type not allowed", ex.getMessage());
    }

    @Test
    void toJavaObjects_traverseJsonObjectThrows_propagate() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(null);
        doNothing().when(root).setType(any());
        doReturn(new Object()).when(spyResolver).createInstance(root);
        when(spyResolver.traverseJsonObject(root)).thenThrow(new RuntimeException("traverse failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyResolver.toJavaObjects(root, Map.class));
        assertEquals("traverse failed", ex.getMessage());
    }

    @Test
    void toJavaObjects_getTargetThrows_propagate() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        setField(root, "isFinished", true);
        when(root.getTarget()).thenThrow(new IllegalStateException("target error"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyResolver.toJavaObjects(root, List.class));
        assertEquals("target error", ex.getMessage());
    }

    @Test
    void toJavaObjects_setTypeThrows_propagate_1() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(null);
        // setType throws
        doThrow(new IllegalArgumentException("type not allowed")).when(root).setType(any());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spyResolver.toJavaObjects(root, null));
        assertEquals("type not allowed", ex.getMessage());
    }

    @Test
    void toJavaObjects_traverseJsonObjectThrows_propagate_1() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(null);
        doNothing().when(root).setType(any());
        doReturn(new Object()).when(spyResolver).createInstance(root);
        when(spyResolver.traverseJsonObject(root)).thenThrow(new RuntimeException("traverse failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyResolver.toJavaObjects(root, Map.class));
        assertEquals("traverse failed", ex.getMessage());
    }

    @Test
    void toJavaObjects_getTargetThrows_propagate_1() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        setField(root, "isFinished", true);
        when(root.getTarget()).thenThrow(new IllegalStateException("target error"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyResolver.toJavaObjects(root, List.class));
        assertEquals("target error", ex.getMessage());
    }

    @Test
    void toJavaObjects_setTypeThrows_propagate_2() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(null);
        // setType throws
        doThrow(new IllegalArgumentException("type not allowed")).when(root).setType(any());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spyResolver.toJavaObjects(root, null));
        assertEquals("type not allowed", ex.getMessage());
    }

    @Test
    void toJavaObjects_traverseJsonObjectThrows_propagate_2() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        when(root.getType()).thenReturn(null);
        doNothing().when(root).setType(any());
        doReturn(new Object()).when(spyResolver).createInstance(root);
        when(spyResolver.traverseJsonObject(root)).thenThrow(new RuntimeException("traverse failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyResolver.toJavaObjects(root, Map.class));
        assertEquals("traverse failed", ex.getMessage());
    }

    @Test
    void toJavaObjects_getTargetThrows_propagate_2() {
        JsonObject root = freshJsonObjectMock();
        when(root.isReference()).thenReturn(false);
        setField(root, "isFinished", true);
        when(root.getTarget()).thenThrow(new IllegalStateException("target error"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyResolver.toJavaObjects(root, List.class));
        assertEquals("target error", ex.getMessage());
    }
}
