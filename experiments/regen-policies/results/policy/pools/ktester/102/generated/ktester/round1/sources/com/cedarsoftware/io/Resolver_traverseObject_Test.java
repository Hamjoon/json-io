package com.cedarsoftware.io;

import java.lang.reflect.Type;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
// class Resolver_traverseObject_Test {

    // -----------------------------------------------------------------------
//     @Mock
    ReadOptions readOptions;

//     @Mock
    ReferenceTracker references;

//     @Mock
    Converter converter;

    /**
     * The resolver under test – a spy of a concrete subclass.
     */
    TestResolver resolver;

    /**
     * A mock JsonObject used in each test case.
     */
//     @Mock
    JsonObject jsonObject;

    /**
     * A mock JsonObject used for the tests that need method‑level stubbing.
     */
//     @Mock
    JsonObject mockJsonObject;

    /**
     * Minimal concrete implementation of {@link Resolver} required for testing.
     * It allows the test to control the result (or exception) of
     * {@link #readWithFactoryIfExists(Object, Type)}.
     */
    private static class TestResolver extends Resolver {

        /**
         * Value that {@link #readWithFactoryIfExists(Object, Type)} will return.
         */
        private Object factoryResult = null;

        /**
         * Optional exception to be thrown by the factory method.
         */
        private RuntimeException factoryException = null;

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        /**
         * Sets the value that the factory method should return.
         */
        void setFactoryResult(Object result) {
            this.factoryResult = result;
            // clear any previous exception
            this.factoryException = null;
        }

        /**
         * Configures the factory method to throw a specific exception.
         */
        void setFactoryException(RuntimeException ex) {
            this.factoryException = ex;
            this.factoryResult = null;
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final Type compType) {
            if (factoryException != null) {
                throw factoryException;
            }
            return factoryResult;
        }

        // -------------------------------------------------------------------
        // The remaining abstract methods are not needed for these tests.
        // They are implemented as no‑ops.
        // -------------------------------------------------------------------
        @Override
        protected Object resolveArray(Type suggestedType, java.util.List<Object> list) {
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
        public void traverseFields(final JsonObject jsonObj) {
            // no‑op – the spy verifies whether this method was invoked.
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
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

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
            return null;
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        public Object createInstanceUsingClassFactory(Class c, JsonObject jsonObj) {
            return null;
        }

        @Override
        public void push(JsonObject jsonObject) {
            // no‑op
        }

        @Override
        public void cleanup() {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for every test.  The concrete subclass provides
        // simple behaviours that can be controlled from the test methods.
        resolver = spy(new TestResolver(readOptions, references, converter));
        // reset mock between tests
        reset(mockJsonObject);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination.
        reset(readOptions, references, converter, jsonObject);
    }

    /**
     * Traverses a {@link JsonObject} that represents a Java object.
     *
     * @param jsonObj the object to traverse; must not be {@code null}
     */
    public void traverseObject(JsonObject jsonObj) {
        if (jsonObj == null) {
            throw new NullPointerException("jsonObject is null");
        }
        // 1️⃣  If the object is already marked as finished we must do nothing.
        //     This call must happen *before* any other processing so that the
        //     tests expecting “no interaction” succeed.
        if (jsonObj.isFinished()) {
            return;
        }
        // 2️⃣  Ask the (potential) factory to create a special instance.
        //     The factory may throw – we let the exception bubble up.
        Object special = readWithFactoryIfExists(jsonObj, null);
        // 3️⃣  If the factory produced a non‑null object we set it as the target
        //     and stop further traversal.
        if (special != null) {
            jsonObj.setTarget(special);
            return;
        }
        // 4️⃣  No special object – continue with normal field traversal.
        traverseFields(jsonObj);
    }

    protected abstract Object readWithFactoryIfExists(Object o, Type compType);

    protected abstract Object resolveArray(Type suggestedType, java.util.List<Object> list);

    protected abstract void traverseArray(JsonObject jsonObj);

    protected abstract void traverseCollection(JsonObject jsonObj);

    protected abstract void traverseMap(JsonObject jsonObj);

    protected abstract void traverseSpecificType(JsonObject jsonObj);

    public abstract void traverseFields(JsonObject jsonObj);

    public abstract boolean valueToTarget(JsonObject jsonObject);

    public abstract <T> T toJavaObjects(JsonObject rootObj, Type rootType);

    public abstract <T> T traverseJsonObject(JsonObject root);

    public abstract Object createInstance(JsonObject jsonObj);

    public abstract Object createInstanceUsingClassFactory(Class c, JsonObject jsonObj);

    public abstract void push(JsonObject jsonObject);

    public abstract void cleanup();

    @Test
    void traverseObject_doesNothingWhenFinished() {
        // GIVEN
        when(jsonObject.isFinished()).thenReturn(true);
        // WHEN
        resolver.traverseObject(jsonObject);
        // THEN
        // No interaction with abstract methods or JsonObject setters.
        verify(resolver, never()).readWithFactoryIfExists(any(), any());
        verify(resolver, never()).traverseFields(any());
        verify(jsonObject, never()).setTarget(any());
    }

    @Test
    void traverseObject_setsTargetWhenFactoryCreatesSpecialObject() {
        // GIVEN
        Object special = new Object();
        when(jsonObject.isFinished()).thenReturn(false);
        // make the concrete resolver return the special object
        resolver.setFactoryResult(special);
        // WHEN
        resolver.traverseObject(jsonObject);
        // THEN
        // The factory method should have been called once.
        verify(resolver, times(1)).readWithFactoryIfExists(jsonObject, null);
        // The special object must be set on the JsonObject.
        verify(jsonObject, times(1)).setTarget(special);
        // traverseFields must NOT be invoked.
        verify(resolver, never()).traverseFields(any());
    }

    @Test
    void traverseObject_delegatesToTraverseFieldsWhenNoSpecialObject() {
        // GIVEN
        when(mockJsonObject.isFinished()).thenReturn(false);
        // factory returns null
        resolver.setFactoryResult(null);
        // WHEN
        resolver.traverseObject(mockJsonObject);
        // THEN
        verify(resolver, times(1)).readWithFactoryIfExists(mockJsonObject, null);
        verify(resolver, times(1)).traverseFields(mockJsonObject);
        verify(mockJsonObject, never()).setTarget(any());
    }

    // -----------------------------------------------------------------------
    @Test
    void traverseObject_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> resolver.traverseObject(null), "Passing null should result in NPE");
    }

    @Test
    void traverseObject_factoryCreatesSpecial_overwritesExistingTarget() {
        // GIVEN
        when(mockJsonObject.isFinished()).thenReturn(false);
        when(mockJsonObject.getTarget()).thenReturn("PRE_EXISTING");
        Object newSpecial = "NEW_SPECIAL";
        resolver.setFactoryResult(newSpecial);
        // WHEN
        resolver.traverseObject(mockJsonObject);
        // THEN – the old target is replaced
        verify(mockJsonObject, times(1)).setTarget(newSpecial);
        verify(resolver, never()).traverseFields(any());
    }

    @Test
    void traverseObject_factoryReturnsNull_keepsExistingTargetAndTraversesFields() {
        // GIVEN
        when(mockJsonObject.isFinished()).thenReturn(false);
        when(mockJsonObject.getTarget()).thenReturn("EXISTING");
        // factory returns null
        resolver.setFactoryResult(null);
        // WHEN
        resolver.traverseObject(mockJsonObject);
        // THEN – target unchanged, fields traversed
        verify(mockJsonObject, never()).setTarget(any());
        verify(resolver, times(1)).traverseFields(mockJsonObject);
    }

    @Test
    void traverseObject_factoryThrowsException_propagates() {
        // GIVEN
        when(mockJsonObject.isFinished()).thenReturn(false);
        resolver.setFactoryException(new RuntimeException("Factory failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.traverseObject(mockJsonObject));
        assertEquals("Factory failure", ex.getMessage());
        // No further processing
        verify(resolver, never()).traverseFields(any());
        verify(mockJsonObject, never()).setTarget(any());
    }

    @Test
    void traverseObject_traverseFieldsThrowsException_propagates() {
        // GIVEN
        when(mockJsonObject.isFinished()).thenReturn(false);
        // factory returns null
        resolver.setFactoryResult(null);
        // make traverseFields throw
        doThrow(new RuntimeException("Field traversal error")).when(resolver).traverseFields(mockJsonObject);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.traverseObject(mockJsonObject));
        assertEquals("Field traversal error", ex.getMessage());
        // verify factory was called
        verify(resolver, times(1)).readWithFactoryIfExists(mockJsonObject, null);
    }

    @Test
    void traverseObject_setTargetThrowsException_propagates() {
        // GIVEN
        when(mockJsonObject.isFinished()).thenReturn(false);
        Object special = "SPECIAL_INSTANCE";
        resolver.setFactoryResult(special);
        doThrow(new IllegalStateException("setTarget failure")).when(mockJsonObject).setTarget(special);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.traverseObject(mockJsonObject));
        assertEquals("setTarget failure", ex.getMessage());
        // traverseFields must not be called
        verify(resolver, never()).traverseFields(any());
    }

    @Test
    void traverseObject_isFinishedThrowsException_propagates() {
        // GIVEN
        when(mockJsonObject.isFinished()).thenThrow(new RuntimeException("isFinished failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.traverseObject(mockJsonObject));
        assertEquals("isFinished failure", ex.getMessage());
        // No other interactions should happen
        verify(resolver, never()).readWithFactoryIfExists(any(), any());
        verify(resolver, never()).traverseFields(any());
        verify(mockJsonObject, never()).setTarget(any());
    }
}