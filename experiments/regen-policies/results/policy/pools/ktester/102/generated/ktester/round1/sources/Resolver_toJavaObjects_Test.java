package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Type;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- corrected import
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_toJavaObjects_Test {

    /* --------------------------------------------------------------------- */
    private static ReadOptions staticReadOptions;

    private static ReferenceTracker staticReferences;

    private static Converter staticConverter;

    // the concrete resolver under test
    private Resolver resolver;

    // mock representing the root JsonObject
    private JsonObject jsonObject;

    // a dummy Type (can be any class)
    private Type rootType;

    /**
     * Minimal concrete subclass of {@link Resolver}.  All abstract methods are
     * implemented with no‑op or simple return values because the unit tests
     * focus on the logic inside {@code toJavaObjects}.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final Type compType) {
            return o;
        }

        @Override
        protected Object resolveArray(Type suggestedType, java.util.List<Object> list) {
            return list.toArray();
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
            java.lang.reflect.Array.set(array, index, element);
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
        }

        @Override
        public void traverseFields(final JsonObject jsonObj) {
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        staticReadOptions = mock(ReadOptions.class);
        staticReferences = mock(ReferenceTracker.class);
        staticConverter = mock(Converter.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real JsonObject – no mocking of final methods.
        jsonObject = new JsonObject();
        rootType = Object.class;
        resolver = Mockito.spy(new TestResolver(staticReadOptions, staticReferences, staticConverter));
    }

    @AfterEach
    void teardownAfterEach() {
        resolver = null;
        jsonObject = null;
        rootType = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        staticReadOptions = null;
        staticReferences = null;
        staticConverter = null;
    }

    /* --------------------------------------------------------------------- */
    private static void setJsonObjectField(JsonObject obj, String fieldName, Object value) {
        try {
            Field f = JsonValue.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(obj, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void givenNullRootObject_thenReturnsNull() {
        Object result = resolver.toJavaObjects(null, rootType);
        assertNull(result);
    }

    @Test
    void givenReferenceObject_thenResolvesReference() {
        // mark as reference
        setJsonObjectField(jsonObject, "refId", 123L);
        JsonObject referenced = new JsonObject();
        when(staticReferences.get(123L)).thenReturn(referenced);
        // referenced object is finished and has a target
        setJsonObjectField(referenced, "isFinished", true);
        setJsonObjectField(referenced, "target", "resolvedValue");
        Object result = resolver.toJavaObjects(jsonObject, rootType);
        assertEquals("resolvedValue", result);
    }

    @Test
    void givenFinishedObject_thenReturnsTargetDirectly() {
        setJsonObjectField(jsonObject, "isFinished", true);
        setJsonObjectField(jsonObject, "target", 42);
        Object result = resolver.toJavaObjects(jsonObject, rootType);
        assertEquals(42, result);
    }

    @Test
    void givenUnfinishedObject_withoutExplicitType_thenSetsRootType() {
        setJsonObjectField(jsonObject, "isFinished", false);
        setJsonObjectField(jsonObject, "type", null);
        when(resolver.createInstance(jsonObject)).thenReturn(new HashMap<>());
        Object result = resolver.toJavaObjects(jsonObject, String.class);
        verify(jsonObject).setType(String.class);
        // traverseJsonObject returns null in TestResolver
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenReferenceObject_whenReferenceExists_thenReturnsReferencedObject() {
        setJsonObjectField(jsonObject, "refId", 1L);
        JsonObject referenced = new JsonObject();
        when(staticReferences.get(1L)).thenReturn(referenced);
        Object result = resolver.toJavaObjects(jsonObject, Object.class);
        assertSame(referenced, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenReferenceObject_whenReferenceMissing_thenThrowsNPE() {
        setJsonObjectField(jsonObject, "refId", 999L);
        when(staticReferences.get(999L)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> resolver.toJavaObjects(jsonObject, Object.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenUnfinishedObject_withoutExplicitType_andNoTarget_thenTraverses() {
        setJsonObjectField(jsonObject, "isFinished", false);
        setJsonObjectField(jsonObject, "type", null);
        when(resolver.createInstance(jsonObject)).thenReturn(new ArrayList<>());
        when(resolver.traverseJsonObject(jsonObject)).thenReturn("traversed");
        Object result = resolver.toJavaObjects(jsonObject, ArrayList.class);
        verify(jsonObject).setType(ArrayList.class);
        assertEquals("traversed", result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenUnfinishedObject_withExistingTarget_andIsFinishedAfterCreation_thenReturnsTarget() {
        Set<Integer> existing = new HashSet<>(Set.of(1, 2));
        setJsonObjectField(jsonObject, "isFinished", true);
        setJsonObjectField(jsonObject, "type", HashSet.class);
        setJsonObjectField(jsonObject, "target", existing);
        Object result = resolver.toJavaObjects(jsonObject, Set.class);
        assertSame(existing, result);
        verify(resolver, never()).createInstance(any());
        verify(resolver, never()).traverseJsonObject(any());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenUnfinishedObject_targetNull_instanceCreated_andBecomesFinished_thenReturnsInstance() {
        LinkedList<String> created = new LinkedList<>();
        setJsonObjectField(jsonObject, "isFinished", false);
        setJsonObjectField(jsonObject, "type", LinkedList.class);
        setJsonObjectField(jsonObject, "target", null);
        // after creation we simulate that the JsonObject becomes finished
        doAnswer(invocation -> {
            setJsonObjectField(jsonObject, "isFinished", true);
            return created;
        }).when(resolver).createInstance(jsonObject);
        Object result = resolver.toJavaObjects(jsonObject, List.class);
        assertSame(created, result);
        verify(resolver, never()).traverseJsonObject(any());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenExplicitTypeHint_targetNull_instanceCreated_notFinished_thenTraverses() {
        HashMap<String, Integer> created = new HashMap<>();
        setJsonObjectField(jsonObject, "isFinished", false);
        setJsonObjectField(jsonObject, "type", HashMap.class);
        setJsonObjectField(jsonObject, "target", null);
        when(resolver.createInstance(jsonObject)).thenReturn(created);
        when(resolver.traverseJsonObject(jsonObject)).thenReturn("traversedMap");
        Object result = resolver.toJavaObjects(jsonObject, Map.class);
        assertEquals("traversedMap", result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenExplicitTypeHint_targetPresent_notFinished_thenTraverses() {
        ArrayDeque<Integer> target = new ArrayDeque<>(List.of(1, 2, 3));
        setJsonObjectField(jsonObject, "isFinished", false);
        setJsonObjectField(jsonObject, "type", ArrayDeque.class);
        setJsonObjectField(jsonObject, "target", target);
        when(resolver.traverseJsonObject(jsonObject)).thenReturn("traversedDeque");
        Object result = resolver.toJavaObjects(jsonObject, Deque.class);
        assertEquals("traversedDeque", result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenExplicitTypeHint_targetPresent_finished_thenReturnsTarget() {
        TreeSet<String> target = new TreeSet<>(Set.of("a", "b"));
        setJsonObjectField(jsonObject, "isFinished", true);
        setJsonObjectField(jsonObject, "type", TreeSet.class);
        setJsonObjectField(jsonObject, "target", target);
        Object result = resolver.toJavaObjects(jsonObject, Set.class);
        assertSame(target, result);
        verify(resolver, never()).traverseJsonObject(any());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenMissingTypeHint_targetPresent_notFinished_thenSetsTypeAndTraverses() {
        LinkedHashSet<Integer> target = new LinkedHashSet<>(Set.of(5, 6));
        setJsonObjectField(jsonObject, "isFinished", false);
        setJsonObjectField(jsonObject, "type", null);
        setJsonObjectField(jsonObject, "target", target);
        when(resolver.traverseJsonObject(jsonObject)).thenReturn("traversedSet");
        Object result = resolver.toJavaObjects(jsonObject, Set.class);
        verify(jsonObject).setType(Set.class);
        assertEquals("traversedSet", result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenMissingTypeHint_targetPresent_finished_thenSetsTypeAndReturnsTarget() {
        List<String> target = List.of("x", "y");
        setJsonObjectField(jsonObject, "isFinished", true);
        setJsonObjectField(jsonObject, "type", null);
        setJsonObjectField(jsonObject, "target", target);
        Object result = resolver.toJavaObjects(jsonObject, List.class);
        verify(jsonObject).setType(List.class);
        assertSame(target, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenCreateInstanceReturnsNull_thenTraverses() {
        setJsonObjectField(jsonObject, "isFinished", false);
        setJsonObjectField(jsonObject, "type", HashSet.class);
        setJsonObjectField(jsonObject, "target", null);
        when(resolver.createInstance(jsonObject)).thenReturn(null);
        when(resolver.traverseJsonObject(jsonObject)).thenReturn("traversedAfterNull");
        Object result = resolver.toJavaObjects(jsonObject, Set.class);
        assertEquals("traversedAfterNull", result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenRootTypeNull_andMissingHint_thenThrowsNPE() {
        setJsonObjectField(jsonObject, "isFinished", false);
        setJsonObjectField(jsonObject, "type", null);
        setJsonObjectField(jsonObject, "target", null);
        // createInstance will be called with a null class → NPE inside Resolver
        assertThrows(NullPointerException.class, () -> resolver.toJavaObjects(jsonObject, null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenReferenceObject_pointingToFinishedJsonObject_thenReturnsJsonObjectItself() {
        setJsonObjectField(jsonObject, "refId", 2L);
        JsonObject referenced = new JsonObject();
        setJsonObjectField(referenced, "isFinished", true);
        setJsonObjectField(referenced, "target", "resolved");
        when(staticReferences.get(2L)).thenReturn(referenced);
        Object result = resolver.toJavaObjects(jsonObject, Object.class);
        assertSame(referenced, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void givenReferenceObject_andNullReferenceTracker_thenThrowsNPE() {
        Resolver resolverWithNullRefs = Mockito.spy(new TestResolver(staticReadOptions, null, staticConverter));
        setJsonObjectField(jsonObject, "refId", 1L);
        assertThrows(NullPointerException.class, () -> resolverWithNullRefs.toJavaObjects(jsonObject, Object.class));
    }
}
