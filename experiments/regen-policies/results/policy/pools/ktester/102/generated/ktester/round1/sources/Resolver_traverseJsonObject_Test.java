package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.Type;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import com.cedarsoftware.util.convert.Converter;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class Resolver_traverseJsonObject_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    /* --------------------------------------------------------------------- */
    private TestResolver resolver;

    /**
     * A minimal concrete implementation of {@link Resolver} that supplies
     * no‑op implementations for all abstract members.  This allows the
     * {@code traverseJsonObject} logic to be exercised without pulling in the
     * full resolution machinery of the library.
     */
    private static final class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        /* ----------------------------------------------------------------- */
        /*  Abstract / overridable methods – all implemented as no‑ops      */
        /* ----------------------------------------------------------------- */
        @Override
        protected Object readWithFactoryIfExists(Object o, Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null;
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
            // no‑op
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
            // Not needed for these tests
            return null;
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
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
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
            // The real implementation would dispatch based on the JSON type.
            // For the purpose of this unit test we simply do nothing.
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }

        /* ----------------------------------------------------------------- */
        /*  Helper for the test – expose the protected 'visited' map state   */
        /* ----------------------------------------------------------------- */
        boolean visitedContains(JsonObject obj) {
            try {
                Field f = Resolver.class.getDeclaredField("visited");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Object, Object> visitedMap = (Map<Object, Object>) f.get(this);
                return visitedMap.containsKey(obj);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test – the concrete subclass is defined
        // at the bottom of this file.
        resolver = spy(new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter));
    }

    /* --------------------------------------------------------------------- */
    private JsonObject mockJsonObject(boolean isFinished, Object target) {
        JsonObject json = mock(JsonObject.class);
        when(json.isFinished()).thenReturn(isFinished);
        when(json.getTarget()).thenReturn(target);
        return json;
    }

    /**
     * Verifies that {@code traverseJsonObject} pushes the root object onto the
     * internal stack, visits it, calls {@code traverseSpecificType} exactly once
     * and finally returns the target stored in the {@link JsonObject}.
     */
    @Test
    void testTraverseJsonObjectReturnsRootTarget() {
        JsonObject mockRoot = mock(JsonObject.class);
        Object expectedTarget = new Object();
        when(mockRoot.isFinished()).thenReturn(false);
        when(mockRoot.getTarget()).thenReturn(expectedTarget);
        doNothing().when(resolver).traverseSpecificType(any(JsonObject.class));
        Object actual = resolver.traverseJsonObject(mockRoot);
        assertSame(expectedTarget, actual, "The method should return the target stored in the root JsonObject.");
        verify(resolver, times(1)).traverseSpecificType(mockRoot);
        Assertions.assertTrue(resolver.visitedContains(mockRoot), "The visited map should contain the root JsonObject after traversal.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSkipFinishedRootObject() {
        JsonObject root = mockJsonObject(true, "ignored");
        doNothing().when(resolver).traverseSpecificType(any());
        Object result = resolver.traverseJsonObject(root);
        assertEquals("ignored", result, "Result should be the root target even when finished.");
        verify(resolver, never()).traverseSpecificType(any());
        assertTrue(resolver.visitedContains(root), "Even a finished root should be recorded in the visited map.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testMixedFinishedFlagsInStack() {
        JsonObject objB = mockJsonObject(true, "Btarget");
        JsonObject objC = mockJsonObject(false, "Ctarget");
        JsonObject rootA = mockJsonObject(false, "finalTarget");
        resolver.push(objB);
        resolver.push(objC);
        doNothing().when(resolver).traverseSpecificType(any(JsonObject.class));
        Object result = resolver.traverseJsonObject(rootA);
        assertEquals("finalTarget", result, "The method must return the root target.");
        InOrder inOrder = inOrder(resolver);
        inOrder.verify(resolver).traverseSpecificType(rootA);
        inOrder.verify(resolver).traverseSpecificType(objC);
        inOrder.verify(resolver, never()).traverseSpecificType(objB);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSingleRootOnly() {
        JsonObject root = mockJsonObject(false, new Object());
        doNothing().when(resolver).traverseSpecificType(any());
        Object result = resolver.traverseJsonObject(root);
        assertSame(root.getTarget(), result, "Should return the root target.");
        verify(resolver, times(1)).traverseSpecificType(root);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testTraverseSpecificTypeExceptionPropagates() {
        JsonObject root = mockJsonObject(false, "shouldNotReturn");
        doThrow(new IllegalStateException("boom")).when(resolver).traverseSpecificType(root);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.traverseJsonObject(root));
        assertEquals("boom", ex.getMessage(), "Exception message must be preserved.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullRootThrowsNPE() {
        assertThrows(NullPointerException.class, () -> resolver.traverseJsonObject(null), "Passing null as root must result in NPE (push dereferences argument).");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testRootTargetNull() {
        JsonObject root = mockJsonObject(false, null);
        doNothing().when(resolver).traverseSpecificType(any());
        Object result = resolver.traverseJsonObject(root);
        assertNull(result, "Method should return null when root.getTarget() is null.");
        verify(resolver, times(1)).traverseSpecificType(root);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDuplicateInstanceInStack() {
        JsonObject root = mockJsonObject(false, "final");
        resolver.push(root);
        doNothing().when(resolver).traverseSpecificType(any());
        Object result = resolver.traverseJsonObject(root);
        assertEquals("final", result, "Returned target must be from the root object.");
        verify(resolver, times(2)).traverseSpecificType(root);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDynamicPushDuringTraversal() {
        JsonObject root = mockJsonObject(false, "rootTarget");
        JsonObject child = mockJsonObject(false, "childTarget");
        doAnswer(invocation -> {
            resolver.push(child);
            return null;
        }).when(resolver).traverseSpecificType(root);
        doNothing().when(resolver).traverseSpecificType(child);
        Object result = resolver.traverseJsonObject(root);
        assertEquals("rootTarget", result, "Result must be the root target.");
        InOrder inOrder = inOrder(resolver);
        inOrder.verify(resolver).traverseSpecificType(root);
        inOrder.verify(resolver).traverseSpecificType(child);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGenericReturnType() {
        JsonObject root = mockJsonObject(false, Integer.valueOf(42));
        doNothing().when(resolver).traverseSpecificType(any());
        Integer result = resolver.traverseJsonObject(root);
        assertEquals(42, result);
        assertTrue(result instanceof Integer, "Returned value must be an Integer.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testFinishedChildPushedDynamicallyIsSkipped() {
        JsonObject root = mockJsonObject(false, "root");
        JsonObject finishedChild = mockJsonObject(true, "shouldBeSkipped");
        doAnswer(invocation -> {
            resolver.push(finishedChild);
            return null;
        }).when(resolver).traverseSpecificType(root);
        Object result = resolver.traverseJsonObject(root);
        assertEquals("root", result, "Result must be the root target.");
        verify(resolver, times(1)).traverseSpecificType(root);
        verify(resolver, never()).traverseSpecificType(finishedChild);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullEntryOnStackLeadsToNPE() {
        JsonObject root = mockJsonObject(false, "dummy");
        resolver.push(null);
        doNothing().when(resolver).traverseSpecificType(root);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> resolver.traverseJsonObject(root), "Processing a null stack entry must throw NPE when accessed.");
        assertNotNull(npe.getMessage());
    }
}
