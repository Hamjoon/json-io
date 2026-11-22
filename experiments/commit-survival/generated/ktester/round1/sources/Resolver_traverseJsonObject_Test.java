package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_traverseJsonObject_Test {

    /**
     * System under test – a spy so that we can verify calls to abstract helpers.
     */
    private Resolver resolver;

    @Mock
    private ReadOptions readOptions;

    @Mock
    private ReferenceTracker references;

    @Mock
    private Converter converter;

    /**
     * Creates a concrete Resolver with empty implementations of the abstract methods.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            /* no‑op */
        }

        @Override
        protected void cleanup() {
            /* no‑op */
        }

        @Override
        Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        Object createInstanceUsingClassFactory(Class c, JsonObject jsonObj) {
            return null;
        }

        @Override
        Object createJavaFromJson(Object root) {
            return null;
        }

        @Override
        public Converter getConverter() {
            return null;
        }

        @Override
        public ReadOptions getReadOptions() {
            return null;
        }

        @Override
        public ReferenceTracker getReferences() {
            return null;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return null;
        }

        @Override
        public boolean isConvertable(Class<?> type) {
            return false;
        }

        @Override
        public void push(JsonObject jsonObject) {
            super.push(jsonObject);
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) {
            return null;
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            /* no‑op */
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            /* no‑op */
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            /* no‑op */
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            /* no‑op */
        }

        @Override
        public void traverseSpecificType(JsonObject jsonObj) {
            /* no‑op */
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    /**
     * Resolver that deliberately throws inside {@code traverseSpecificType}.
     * The method now accesses {@code jsonObj.getTarget()} before throwing so that
     * the stubbed {@code getTarget()} call in the test is exercised, avoiding
     * Mockito's {@code UnnecessaryStubbingException}.
     */
    private static class ExceptionThrowingResolver extends Resolver {

        ExceptionThrowingResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
        }

        @Override
        protected void cleanup() {
        }

        @Override
        Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        Object createInstanceUsingClassFactory(Class c, JsonObject jsonObj) {
            return null;
        }

        @Override
        Object createJavaFromJson(Object root) {
            return null;
        }

        @Override
        public Converter getConverter() {
            return null;
        }

        @Override
        public ReadOptions getReadOptions() {
            return null;
        }

        @Override
        public ReferenceTracker getReferences() {
            return null;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return null;
        }

        @Override
        public boolean isConvertable(Class<?> type) {
            return false;
        }

        @Override
        public void push(JsonObject jsonObject) {
            super.push(jsonObject);
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) {
            return null;
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
        }

        /**
         * Throws an {@link IllegalStateException} after reading the target from the
         * supplied {@link JsonObject}.  Reading the target ensures that the stubbed
         * {@code getTarget()} call in the test is exercised, preventing an
         * {@code UnnecessaryStubbingException}.
         */
        @Override
        public void traverseSpecificType(JsonObject jsonObj) {
            // Access the target (this call is stubbed in the test).
            jsonObj.getTarget();
            // Now force the exception required for the test.
            throw new IllegalStateException("forced exception for testing");
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real resolver and then spy on it so we can verify internal calls.
        resolver = Mockito.spy(new TestResolver(readOptions, references, converter));
    }

    /**
     * Helper that forces the package‑private {@code isFinished} flag to a desired value.
     */
    private static void setFinishedFlag(JsonObject jsonObj, boolean value) throws Exception {
        Class<?> cls = jsonObj.getClass();
        Field f = null;
        while (cls != null) {
            try {
                f = cls.getDeclaredField("isFinished");
                break;
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new NoSuchFieldException("Field 'isFinished' not found in class hierarchy of " + jsonObj.getClass());
        }
        f.setAccessible(true);
        f.setBoolean(jsonObj, value);
    }

    @Test
    void traverseJsonObject_whenRootIsReference_skipsProcessingAndReturnsTarget() throws Exception {
        // Arrange
        JsonObject root = mock(JsonObject.class);
        when(root.isReference()).thenReturn(true);
        when(root.getTarget()).thenReturn("theTarget");
        // ensure not finished
        setFinishedFlag(root, false);
        // Act
        Object result = resolver.traverseJsonObject(root);
        // Assert
        assertEquals("theTarget", result);
        // The abstract helper should never be invoked for a reference node.
        verify(resolver, never()).traverseSpecificType(any());
    }

    @Test
    void traverseJsonObject_whenRootIsFinished_returnsExistingTargetWithoutCallingHelper() throws Exception {
        // Arrange
        JsonObject root = mock(JsonObject.class);
        when(root.isReference()).thenReturn(false);
        when(root.getTarget()).thenReturn("alreadyDone");
        // mark as finished
        setFinishedFlag(root, true);
        // Act
        Object result = resolver.traverseJsonObject(root);
        // Assert
        assertEquals("alreadyDone", result);
        verify(resolver, never()).traverseSpecificType(any());
    }

    @Test
    void traverseJsonObject_normalPath_callsTraverseSpecificTypeAndReturnsTarget() throws Exception {
        // Arrange
        JsonObject root = mock(JsonObject.class);
        when(root.isReference()).thenReturn(false);
        when(root.getTarget()).thenReturn("finalObject");
        // not finished yet
        setFinishedFlag(root, false);
        // Act
        Object result = resolver.traverseJsonObject(root);
        // Assert
        assertEquals("finalObject", result);
        // The concrete implementation should have been invoked exactly once.
        verify(resolver, times(1)).traverseSpecificType(root);
    }

    @Test
    void traverseJsonObject_visitedNodeIsMarkedFinishedAndHelperNotInvokedAgain() throws Exception {
        // Arrange – first call processes the node normally.
        JsonObject root = mock(JsonObject.class);
        when(root.isReference()).thenReturn(false);
        when(root.getTarget()).thenReturn("once");
        setFinishedFlag(root, false);
        // First traversal – should invoke the helper.
        resolver.traverseJsonObject(root);
        verify(resolver, times(1)).traverseSpecificType(root);
        // After the first call the resolver has stored the node in its visited map.
        // Reset interactions to focus on the second call.
        clearInvocations(resolver);
        // Second traversal – the node is now visited, so helper must NOT be called.
        Object secondResult = resolver.traverseJsonObject(root);
        // Assert
        assertEquals("once", secondResult);
        verify(resolver, never()).traverseSpecificType(any());
    }

    @Test
    void traverseJsonObject_nullRoot_throwsNullPointerException() {
        // The contract of traverseJsonObject does not allow a null argument.
        // Pushing a null onto the internal stack should result in NPE.
        assertThrows(NullPointerException.class, () -> resolver.traverseJsonObject(null), "Expected NullPointerException when root is null");
    }

    @Test
    void traverseJsonObject_traverseSpecificTypeThrows_exceptionPropagates() throws Exception {
        // Arrange a resolver that deliberately throws inside traverseSpecificType.
        Resolver throwingResolver = Mockito.spy(new ExceptionThrowingResolver(readOptions, references, converter));
        JsonObject root = mock(JsonObject.class);
        when(root.isReference()).thenReturn(false);
        // The stub for getTarget is now required because the overridden method reads it before throwing.
        when(root.getTarget()).thenReturn("dummy");
        setFinishedFlag(root, false);
        // Act & Assert – the IllegalStateException must bubble up unchanged.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> throwingResolver.traverseJsonObject(root), "Exception from traverseSpecificType should not be swallowed");
        assertEquals("forced exception for testing", ex.getMessage());
        // Verify that the helper was indeed invoked (the spy records the call before the throw).
        verify(throwingResolver, times(1)).traverseSpecificType(root);
    }
}
