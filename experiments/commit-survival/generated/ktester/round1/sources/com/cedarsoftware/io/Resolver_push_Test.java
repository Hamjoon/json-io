package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.reflect.Injector;
// <-- correct Converter type
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_push_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    // ----- system under test ------------------------------------------------
    TestResolver resolver;

    /**
     * Simple concrete subclass that exposes the protected {@code stack}.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        /**
         * expose stack size for assertions
         */
        int getStackSize() {
            return stack.size();
        }

        /**
         * expose the top element for assertions
         */
        JsonObject peekStack() {
            return stack.peek();
        }

        // ----- abstract members – no‑op implementations for the test --------
        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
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
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test.
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        resolver = null;
    }

    @Test
    void pushAddsObjectToStack() {
        JsonObject obj = new JsonObject();
        // pre‑condition
        assertEquals(0, resolver.getStackSize(), "Stack should be empty before push");
        // act
        resolver.push(obj);
        // post‑condition
        assertEquals(1, resolver.getStackSize(), "Stack should contain exactly one element after push");
        assertSame(obj, resolver.peekStack(), "The object on top of the stack should be the one that was pushed");
    }

    @Test
    void pushMaintainsLifoOrder() {
        JsonObject first = new JsonObject();
        JsonObject second = new JsonObject();
        resolver.push(first);
        resolver.push(second);
        assertEquals(2, resolver.getStackSize(), "Stack should contain two elements");
        assertSame(second, resolver.peekStack(), "The most recently pushed object should be on top");
        // pop via the protected stack to verify order without exposing a pop method
        // allowed because test class is in same package
        JsonObject popped = resolver.stack.pop();
        assertSame(second, popped, "First pop should return the second object");
        assertSame(first, resolver.peekStack(), "After popping, the first object should be on top");
    }

    /**
     * Group: pushSingleObject
     *
     * <p>Push a single non‑null {@link JsonObject} onto an empty {@code Resolver}
     * stack and verify that the stack size becomes {@code 1} and that
     * {@code peek()} returns the exact same instance.
     */
    @Test
    void pushSingleObject() {
        JsonObject obj = new JsonObject();
        // pre‑condition
        assertEquals(0, resolver.getStackSize(), "Stack should be empty before push");
        // act
        resolver.push(obj);
        // post‑condition
        assertEquals(1, resolver.getStackSize(), "Stack should contain exactly one element after push");
        assertSame(obj, resolver.peekStack(), "The object on top of the stack should be the one that was pushed");
    }

    /**
     * Group: pushNullObject
     *
     * <p>Attempt to push a {@code null} {@link JsonObject}.  The underlying
     * {@link java.util.ArrayDeque} throws a {@link NullPointerException},
     * which we assert is propagated.
     */
    @Test
    void pushNullObject() {
        // act & assert
        assertThrows(NullPointerException.class, () -> resolver.push(null), "Pushing a null JsonObject should result in NullPointerException");
    }
}
