package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Deque;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_push_Test {

    /**
     * Mocked dependencies required by the {@code Resolver} constructor.
     */
    @Mock
    private ReadOptions readOptions;

    @Mock
    private ReferenceTracker references;

    @Mock
    private Converter converter;

    /**
     * Instance of the concrete test resolver.
     */
    private TestResolver resolver;

    /**
     * Simple {@link JsonObject} used in the tests.
     */
    private JsonObject jsonObject1;

    private JsonObject jsonObject2;

    /**
     * Minimal concrete implementation of {@link Resolver}.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // -----------------------------------------------------------------
        // Stub implementations – the methods are not relevant for the push()
        // tests, so they return harmless defaults.
        // -----------------------------------------------------------------
        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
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
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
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

        /**
         * Expose the protected stack for verification.
         */
        Deque<JsonObject> getStack() {
            return super.stack;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test to avoid cross‑test contamination.
        resolver = new TestResolver(readOptions, references, converter);
        // Two distinct JsonObject instances for multi‑push scenarios.
        jsonObject1 = new JsonObject();
        jsonObject2 = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the GC and makes the intent explicit.
        resolver = null;
        jsonObject1 = null;
        jsonObject2 = null;
    }

    @Test
    @DisplayName("push adds a JsonObject to an empty stack")
    void pushAddsToEmptyStack() {
        // When: push a single non‑null JsonObject
        resolver.push(jsonObject1);
        // Then: the stack contains exactly that object on top
        Deque<JsonObject> stack = resolver.getStack();
        assertEquals(1, stack.size(), "Stack size should be 1 after a single push");
        assertSame(jsonObject1, stack.peek(), "Top of the stack should be the pushed JsonObject");
    }

    @Test
    @DisplayName("push maintains LIFO order when multiple objects are added")
    void pushMaintainsLifoOrder() {
        // Given: an empty stack
        // When: push two objects sequentially
        resolver.push(jsonObject1);
        resolver.push(jsonObject2);
        // Then:
        Deque<JsonObject> stack = resolver.getStack();
        assertEquals(2, stack.size(), "Stack size should be 2 after two pushes");
        // The most recent push should be on top.
        assertSame(jsonObject2, stack.peek(), "Top of the stack should be the last pushed JsonObject");
        // Removing the top should reveal the first pushed object.
        JsonObject popped = stack.pop();
        assertSame(jsonObject2, popped, "Popped element should be the last pushed JsonObject");
        assertSame(jsonObject1, stack.peek(), "After popping, the remaining top should be the first pushed JsonObject");
    }

    @Test
    @DisplayName("push(null) throws NullPointerException")
    void pushNullThrowsNullPointerException() {
        // The underlying ArrayDeque does not permit null elements, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> resolver.push(null), "Pushing null should throw NullPointerException");
        // Verify that the stack remains unchanged (still empty) after the exception.
        Deque<JsonObject> stack = resolver.getStack();
        assertTrue(stack.isEmpty(), "Stack should remain empty after attempting to push null");
    }
}
