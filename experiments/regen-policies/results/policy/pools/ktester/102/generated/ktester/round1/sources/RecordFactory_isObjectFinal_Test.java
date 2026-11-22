package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;

class RecordFactory_isObjectFinal_Test {

    /**
     * Instance of the class under test, created via reflection.
     */
    private RecordFactory recordFactory;

    /**
     * Runs before each test: creates a fresh {@code RecordFactory} instance.
     */
    @BeforeEach
    void setupBeforeEach() throws Exception {
        // RecordFactory has a default (package‑private) constructor.
        Constructor<RecordFactory> ctor = RecordFactory.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        recordFactory = ctor.newInstance();
    }

    /**
     * Runs after each test: clears the instance reference.
     */
    @AfterEach
    void teardownAfterEach() {
        recordFactory = null;
    }

    /**
     * Verifies that {@code isObjectFinal()} always returns {@code true}.
     */
    @Test
    void testIsObjectFinalReturnsTrue() {
        // Given: a RecordFactory instance (created in @BeforeEach)
        // When: invoking the method under test
        boolean result = recordFactory.isObjectFinal();
        // Then: the result must be true
        assertTrue(result, "RecordFactory.isObjectFinal() should return true");
    }
}
