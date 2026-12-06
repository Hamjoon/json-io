package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SingletonList_hashCode_Test {

    // No shared resources needed, but the fields are kept for potential future extensions
    private SingletonList<Integer> listWithElement;

    private SingletonList<Integer> listEmpty;

    /**
     * Helper class whose {@code hashCode()} throws {@link IllegalStateException}.
     */
    private static final class IllegalStateExceptionThrowingObject {

        @Override
        public int hashCode() {
            throw new IllegalStateException("Intentional IllegalStateException from element");
        }
    }

    /**
     * Helper class whose {@code hashCode()} throws {@link NullPointerException}.
     */
    private static final class NullPointerExceptionThrowingObject {

        @Override
        public int hashCode() {
            throw new NullPointerException("Intentional NullPointerException from element");
        }
    }

    /**
     * Simple immutable holder describing a hashCode scenario.
     */
    private static final class HashCodeScenario {

        final String description;

        final Runnable setup;

        final int expected;

        HashCodeScenario(String description, Runnable setup, int expected) {
            this.description = description;
            this.setup = setup;
            this.expected = expected;
        }

        Runnable setup() {
            return setup;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instances before each test
        listEmpty = new SingletonList<>();
        listWithElement = new SingletonList<>(42);
    }

    @AfterEach
    void teardownAfterEach() {
        listEmpty = null;
        listWithElement = null;
    }

//     private static Stream<HashCodeScenario> hashCodeScenarios() {
//         return Stream.of(// 1️⃣ New list – already covered above but included for completeness
//         new HashCodeScenario("When a new SingletonList is created its internal element is UNINITIALIZED, so hashCode() should return 1.", () -> {
//             // no extra setup
//         }, 1), // 2️⃣ After adding a null element
//         new HashCodeScenario("After adding a null element, hashCode() should compute Arrays.hashCode(new Object[]{null}) which equals 31.", () -> listEmpty.add(null), 31), // 3️⃣ After adding a non‑null element (Integer 5)
//         new HashCodeScenario("After adding a non‑null element (Integer 5), hashCode() should compute Arrays.hashCode(new Object[]{5}) which equals 36.", () -> listEmpty.add(5), 36));
//     }

    @Test
    void hashCode_returnsOneWhenListIsUninitialized() {
        // listEmpty is freshly created in @BeforeEach and therefore UNINITIALIZED
        int hash = listEmpty.hashCode();
        assertEquals(1, hash, "hashCode should be 1 when the element is UNINITIALIZED");
    }

    @Test
    void hashCode_returnsOneWhenConstructedWithNull() {
        // Null is treated as UNINITIALIZED by the implementation
        SingletonList<String> nullList = new SingletonList<>(null);
        int hash = nullList.hashCode();
        assertEquals(1, hash, "hashCode should be 1 when the element is null (treated as UNINITIALIZED)");
    }

    @Test
    void hashCode_returnsArraysHashCodeForNonNullElement() {
        // listWithElement holds the Integer 42
        int hash = listWithElement.hashCode();
        int expected = Arrays.hashCode(new Object[] { 42 });
        assertEquals(expected, hash, "hashCode should delegate to Arrays.hashCode for a real element");
    }

    @Test
    void hashCode_variesWithDifferentElements() {
        SingletonList<String> listA = new SingletonList<>("alpha");
        SingletonList<String> listB = new SingletonList<>("beta");
        int hashA = listA.hashCode();
        int hashB = listB.hashCode();
        assertNotEquals(hashA, hashB, "Different elements should produce different hash codes");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("hashCodeScenarios")
    void hashCode_parameterized(HashCodeScenario scenario) {
        // Apply the scenario‑specific setup (add element, etc.)
        scenario.setup().run();
        // Compute the hash code on the shared listEmpty
        int actual = listEmpty.hashCode();
        // Verify the expected value
        assertEquals(scenario.expected, actual, () -> "Unexpected hashCode for scenario: " + scenario.description);
    }

//     @Test
//     void hashCode_propagatesIllegalStateExceptionFromElement() {
//         // List whose internal element throws IllegalStateException on hashCode()
//         IllegalStateExceptionThrowingObject badObj = new IllegalStateExceptionThrowingObject();
//         listEmpty.add(badObj);
//         // The exception should propagate unchanged
//         assertThrows(IllegalStateException.class, listEmpty::hashCode, "hashCode() should propagate IllegalStateException thrown by the element");
//     }

//     @Test
//     void hashCode_propagatesNullPointerExceptionFromElement() {
//         // List whose internal element throws NullPointerException on hashCode()
//         NullPointerExceptionThrowingObject badObj = new NullPointerExceptionThrowingObject();
//         listEmpty.add(badObj);
//         // The exception should propagate unchanged
//         assertThrows(NullPointerException.class, listEmpty::hashCode, "hashCode() should propagate NullPointerException thrown by the element");
//     }
}