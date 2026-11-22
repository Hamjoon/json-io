package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class JsonValue_setFinished_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete implementation of the abstract JsonValue for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    /**
     * Concrete implementation that reports itself as an array. Used for the
     * {@code isArray} side‑effect test.
     */
    private static class TestJsonArrayValue extends JsonValue {

        @Override
        public boolean isArray() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps the garbage collector in long test suites.
        jsonValue = null;
    }

    /**
     * Sets a private (or package‑private) field via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName name of the field
     * @param value     value to assign
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            fail("Unable to set private field '" + fieldName + "': " + e.getMessage());
        }
    }

    @Test
    @DisplayName("setFinished() should mark the JsonValue as finished")
    void setFinishedMarksAsFinished() {
        // Given: a newly created JsonValue (isFinished defaults to false)
        assertFalse(jsonValue.isFinished(), "Pre‑condition: isFinished should be false");
        // When: setFinished() is invoked
        jsonValue.setFinished();
        // Then: the JsonValue reports it is finished
        assertTrue(jsonValue.isFinished(), "After setFinished(), isFinished should be true");
    }

    @Test
    @DisplayName("setFinished() is idempotent")
    void setFinishedIsIdempotent() {
        // Given: call setFinished() once
        jsonValue.setFinished();
        assertTrue(jsonValue.isFinished(), "First call should set isFinished to true");
        // When: call setFinished() again
        jsonValue.setFinished();
        // Then: isFinished remains true and no side‑effects occur
        assertTrue(jsonValue.isFinished(), "Second call should leave isFinished true");
        // Verify that other state (e.g., id) is unchanged
        assertEquals(-1L, jsonValue.getId(), "Id should remain unchanged");
    }

    @Test
    @DisplayName("setFinished() does not affect reference id")
    void setFinishedDoesNotAffectReferenceId() {
        // Given: reference id is null initially
        assertNull(jsonValue.getReferenceId(), "Reference id should start as null");
        // When: setFinished() is called
        jsonValue.setFinished();
        // Then: reference id is still null
        assertNull(jsonValue.getReferenceId(), "Reference id should remain null after setFinished()");
    }

    @Test
    @DisplayName("Other fields (id, refId) remain unchanged after setFinished()")
    void otherFieldsUnaffected() {
        // Arrange known values
        jsonValue.setId(42L);
        jsonValue.setReferenceId(99L);
        jsonValue.setTarget("myTarget");
        jsonValue.setType(String.class);
        // Use reflection to set line/col (no public setters)
        setPrivateField(jsonValue, "line", 7);
        setPrivateField(jsonValue, "col", 13);
        // Act
        jsonValue.setFinished();
        // Assert all fields retain their original values
        assertEquals(42L, jsonValue.getId(), "Id must remain unchanged");
        assertEquals(99L, jsonValue.getReferenceId(), "ReferenceId must remain unchanged");
        assertEquals("myTarget", jsonValue.getTarget(), "Target must remain unchanged");
        assertEquals(String.class, jsonValue.getType(), "Type must remain unchanged");
        assertEquals(7, jsonValue.getLine(), "Line number must remain unchanged");
        assertEquals(13, jsonValue.getCol(), "Column number must remain unchanged");
    }

    @Test
    @DisplayName("type field remains unchanged after setFinished()")
    void typeUnchanged() {
        Type original = Integer.class;
        jsonValue.setType(original);
        jsonValue.setFinished();
        assertEquals(original, jsonValue.getType(), "Type should stay the same after setFinished()");
    }

    @Test
    @DisplayName("target field remains unchanged after setFinished()")
    void targetUnchanged() {
        Object target = new Object();
        jsonValue.setTarget(target);
        jsonValue.setFinished();
        assertSame(target, jsonValue.getTarget(), "Target object must be unchanged after setFinished()");
    }

    @Test
    @DisplayName("line and column numbers remain unchanged after setFinished()")
    void lineAndColumnUnaffected() throws Exception {
        // Set private fields via reflection
        setPrivateField(jsonValue, "line", 21);
        setPrivateField(jsonValue, "col", 34);
        jsonValue.setFinished();
        assertEquals(21, jsonValue.getLine(), "Line should stay the same");
        assertEquals(34, jsonValue.getCol(), "Column should stay the same");
    }

    @Test
    @DisplayName("isReference flag remains unchanged after setFinished()")
    void isReferenceUnaffected() {
        jsonValue.setReferenceId(123L);
        assertTrue(jsonValue.isReference(), "Pre‑condition: should be a reference");
        jsonValue.setFinished();
        assertTrue(jsonValue.isReference(), "Reference status must stay true after setFinished()");
    }

    @Test
    @DisplayName("isArray flag remains unchanged after setFinished()")
    void isArrayUnaffected() {
        TestJsonArrayValue arrayValue = new TestJsonArrayValue();
        assertTrue(arrayValue.isArray(), "Pre‑condition: isArray must be true");
        arrayValue.setFinished();
        assertTrue(arrayValue.isArray(), "isArray must remain true after setFinished()");
    }

    @Test
    @DisplayName("isFinished is true after concurrent invocations of setFinished()")
    void concurrentSetFinishedFlag() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // All threads wait on startLatch, then invoke setFinished()
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // synchronize start
                    startLatch.await();
                    jsonValue.setFinished();
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for completion
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish quickly");
        executor.shutdownNow();
        assertTrue(jsonValue.isFinished(), "After concurrent calls, isFinished must be true");
    }

    @Test
    @DisplayName("no other fields are altered by concurrent setFinished calls")
    void concurrentSetFinishedNoSideEffects() throws Exception {
        // Seed fields with known values
        jsonValue.setId(555L);
        jsonValue.setReferenceId(777L);
        jsonValue.setTarget(Collections.singletonList("elem"));
        jsonValue.setType(java.util.List.class);
        setPrivateField(jsonValue, "line", 99);
        setPrivateField(jsonValue, "col", 88);
        int threadCount = 12;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    jsonValue.setFinished();
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should complete");
        executor.shutdownNow();
        // Verify every field is still the original value
        assertEquals(555L, jsonValue.getId(), "Id must stay unchanged");
        assertEquals(777L, jsonValue.getReferenceId(), "ReferenceId must stay unchanged");
        assertEquals(Collections.singletonList("elem"), jsonValue.getTarget(), "Target must stay unchanged");
        assertEquals(java.util.List.class, jsonValue.getType(), "Type must stay unchanged");
        assertEquals(99, jsonValue.getLine(), "Line must stay unchanged");
        assertEquals(88, jsonValue.getCol(), "Column must stay unchanged");
        assertTrue(jsonValue.isFinished(), "isFinished must be true after concurrent calls");
    }
}
