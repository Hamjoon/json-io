package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;

class ArrayFactory_isObjectFinal_Test {

    /**
     * Instance under test – created for each test method.
     */
    private ArrayFactory<?> factory;

    /**
     * Initialise a fresh {@link ArrayFactory} before each test.
     * The generic type is irrelevant for {@code isObjectFinal()}, therefore we
     * use {@code Object.class} as a generic placeholder.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The generic type is irrelevant for isObjectFinal().
        factory = new ArrayFactory<>(Object.class);
    }

    /**
     * Clean up after each test – currently nothing to clean.
     */
    @AfterEach
    void teardownAfterEach() {
        // No per‑test resources to release.
        factory = null;
    }

    /**
     * Verify that {@code isObjectFinal()} returns {@code true}.
     */
    @Test
    void testIsObjectFinalReturnsTrue() {
        // Given – factory is already created in {@code setupBeforeEach}.
        // When
        boolean result = factory.isObjectFinal();
        // Then
        assertTrue(result, "ArrayFactory.isObjectFinal() should always return true");
    }

    /**
     * Additional sanity check: a second instance also returns {@code true}.
     */
    @Test
    void testIsObjectFinalMultipleInstances() {
        // Given
        ArrayFactory<Integer> anotherFactory = new ArrayFactory<>(Integer.class);
        // When
        boolean firstResult = factory.isObjectFinal();
        boolean secondResult = anotherFactory.isObjectFinal();
        // Then
        assertTrue(firstResult, "First instance should return true");
        assertTrue(secondResult, "Second instance should also return true");
    }

    /**
     * Call {@code isObjectFinal()} three times on the same instance and verify each result.
     */
    @Test
    void testMultipleCallsOnSameInstance() {
        // When / Then
        for (int i = 0; i < 3; i++) {
            assertTrue(factory.isObjectFinal(), "Call #" + (i + 1) + " to isObjectFinal() should return true");
        }
    }

    /**
     * Ensure that invoking {@code newInstance(...)} does not change the outcome of
     * {@code isObjectFinal()}.  The {@code newInstance} method is stubbed with Mockito
     * because its real implementation is irrelevant for this contract test.
     */
    @Test
    void testIsObjectFinalAfterNewInstanceInvocation() {
        // Create a spy so we can stub newInstance while keeping the real isObjectFinal().
        ArrayFactory<Object> spyFactory = Mockito.spy(new ArrayFactory<>(Object.class));
        // Stub newInstance to return a dummy object (null is acceptable for this test).
        Mockito.doReturn(null).when(spyFactory).newInstance(any(Class.class), any(JsonObject.class), any(Resolver.class));
        // Prepare minimal dummy arguments.
        Class<?> dummyClass = Object.class;
        // assuming a no‑arg constructor exists
        JsonObject dummyJson = new JsonObject();
        Resolver dummyResolver = Mockito.mock(Resolver.class);
        // Invoke newInstance – the call is mocked, so no side effects occur.
        spyFactory.newInstance(dummyClass, dummyJson, dummyResolver);
        // After the call, isObjectFinal() must still return true.
        assertTrue(spyFactory.isObjectFinal(), "isObjectFinal() should remain true after newInstance() invocation");
    }
}
