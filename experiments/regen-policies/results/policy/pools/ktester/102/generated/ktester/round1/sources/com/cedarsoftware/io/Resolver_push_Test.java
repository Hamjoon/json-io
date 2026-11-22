package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.IntStream;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_push_Test {

    /**
     * Mocked collaborators required by the {@code Resolver} constructor.
     */
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    /**
     * The concrete resolver used in the tests.
     */
    private TestResolver resolver;

    /**
     * Simple concrete subclass exposing the protected {@code stack}
     * and providing a few utility methods for the assertions.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        // -----------------------------------------------------------------
        // Minimal implementations of abstract methods – they are never
        // exercised by the push‑related tests.
        // -----------------------------------------------------------------
        @Override
        protected Object readWithFactoryIfExists(final Object o, final java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
            // no‑op
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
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
            // no‑op
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            // no‑op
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

        // -----------------------------------------------------------------
        // Helper methods used by the test cases to inspect the protected stack.
        // -----------------------------------------------------------------
        /**
         * Returns the current size of the internal stack.
         */
        int getStackSize() {
            return stack.size();
        }

        /**
         * Returns the element currently on top of the stack (or {@code null} if empty).
         */
        JsonObject peekStack() {
            return stack.peek();
        }

        /**
         * Returns a snapshot of the stack elements in LIFO order (top first).
         * Useful for verifying the order of multiple pushes.
         */
        JsonObject[] getStackSnapshot() {
            return stack.toArray(new JsonObject[0]);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete resolver with mocked dependencies.
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @Test
    @DisplayName("push(JsonObject) adds the object to the internal stack")
    void testPushAddsObjectToStack() {
        // GIVEN
        JsonObject jsonObject = new JsonObject();
        // WHEN
        resolver.push(jsonObject);
        // THEN
        assertEquals(1, resolver.getStackSize(), "Stack size should be 1 after a single push");
        assertSame(jsonObject, resolver.peekStack(), "The object on top of the stack should be the one that was pushed");
    }

    @Test
    @DisplayName("push(JsonObject) maintains LIFO order on successive pushes")
    void testPushMaintainsLifoOrder() {
        // GIVEN
        JsonObject first = new JsonObject();
        JsonObject second = new JsonObject();
        // WHEN
        resolver.push(first);
        resolver.push(second);
        // THEN
        assertEquals(2, resolver.getStackSize(), "Stack size should reflect both pushes");
        assertSame(second, resolver.peekStack(), "The most recently pushed object should be on top of the stack");
    }

    @Test
    @DisplayName("push(JsonObject) throws NullPointerException when null is supplied")
    void testPushNullThrowsException() {
        // GIVEN
        JsonObject nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> resolver.push(nullObject), "Pushing a null JsonObject should propagate NullPointerException");
    }

    @Test
    @DisplayName("push(JsonObject) records duplicate references as separate entries")
    void testPushDuplicateReference() {
        // GIVEN
        JsonObject shared = new JsonObject();
        // WHEN
        resolver.push(shared);
        // push the same instance again
        resolver.push(shared);
        // THEN
        assertEquals(2, resolver.getStackSize(), "Stack size should be 2 after pushing the same instance twice");
        JsonObject[] snapshot = resolver.getStackSnapshot();
        // snapshot[0] is the top of the stack (most recent push)
        assertSame(shared, snapshot[0], "Top element should be the shared instance");
        assertSame(shared, snapshot[1], "Second element should also be the same shared instance");
    }

    @Test
    @DisplayName("push(JsonObject) can handle a large number of elements without error")
    void testPushLargeNumberOfElements() {
        // GIVEN
        final int COUNT = 1_000;
        // WHEN
        IntStream.range(0, COUNT).forEach(i -> resolver.push(new JsonObject()));
        // THEN
        assertEquals(COUNT, resolver.getStackSize(), "Stack size should equal the number of pushed objects");
        // Spot‑check the top element to ensure it's not null
        assertNotNull(resolver.peekStack(), "Top element after many pushes should be non‑null");
    }
}
