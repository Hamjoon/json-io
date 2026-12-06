import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class SingletonSet_remove_Test {

//     private SingletonSet<String> singletonSet;

    class SubNumber extends Number {

        private final int value;

        SubNumber(int value) {
            this.value = value;
        }

        @Override
        public int intValue() {
            return value;
        }

        @Override
        public long longValue() {
            return value;
        }

        @Override
        public float floatValue() {
            return value;
        }

        @Override
        public double doubleValue() {
            return value;
        }
    }

    /**
     * Simple {@link Number} subclass used in the argument provider.
     */
//     class SubNumber extends Number {

        private final int value;

        SubNumber(int value) {
            this.value = value;
        }

        @Override
        public int intValue() {
            return value;
        }

        @Override
        public long longValue() {
            return value;
        }

        @Override
        public float floatValue() {
            return value;
        }

        @Override
        public double doubleValue() {
            return value;
        }
    }

//     class SubNumber extends Number {

        private final int value;

        SubNumber(int value) {
            this.value = value;
        }

        @Override
        public int intValue() {
            return value;
        }

        @Override
        public long longValue() {
            return value;
        }

        @Override
        public float floatValue() {
            return value;
        }

        @Override
        public double doubleValue() {
            return value;
        }
    }

    /**
     * Simple {@link Number} subclass used in the argument provider.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonSet with a non‑null element for the tests
//         singletonSet = new SingletonSet<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference
        singletonSet = null;
    }

    /**
     * Supplies a stream of arguments covering all scenarios described in the
     * test case JSON. Each argument is a distinct object (or {@code null})
     * that will be supplied to the parameterized test above.
     *
     * @return a stream of {@link Arguments}
     */
    private static Stream<Arguments> removeArgumentProvider() {
        String storedElement = "element";
        // Local subclass of Number to test inheritance handling
        class SubNumber extends Number {

            private final int value;

            SubNumber(int value) {
                this.value = value;
            }

            @Override
            public int intValue() {
                return value;
            }

            @Override
            public long longValue() {
                return value;
            }

            @Override
            public float floatValue() {
                return value;
            }

            @Override
            public double doubleValue() {
                return value;
            }
        }
        Object mockObject = Mockito.mock(Object.class);
        return Stream.of(Arguments.of((Object) null), Arguments.of("anyString"), Arguments.of(Integer.valueOf(42)), Arguments.of(new Object()), Arguments.of(storedElement), Arguments.of(new SubNumber(7)), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(List.of("a", "b")), Arguments.of((Runnable) () -> {
        }), Arguments.of(mockObject), Arguments.of(Boolean.TRUE), Arguments.of(Double.valueOf(3.14)), Arguments.of(Character.valueOf('c')));
    }

    @Test
    void removeShouldThrowUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.remove("anyObject"));
        assertEquals("Cannot remove item from singleton set", ex.getMessage());
    }

//     @Test
//     void removeOnEmptySingletonSetShouldThrowUnsupportedOperationException() {
//         // Empty set created with the no‑arg constructor
//         SingletonSet<String> emptySet = new SingletonSet<>();
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptySet.remove("anything"));
//         assertEquals("Cannot remove item from singleton set", ex.getMessage());
//     }

    /**
     * Parameterized test that verifies {@code remove(Object)} throws
     * {@link UnsupportedOperationException} for a comprehensive set of inputs.
     *
     * @param argument
     * 		the object passed to {@code remove}
     */
    @ParameterizedTest(name = "{index}: remove({0}) throws UnsupportedOperationException")
    @MethodSource("removeArgumentProvider")
    void removeShouldThrowUnsupportedOperationExceptionForVariousInputs(Object argument) {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.remove(argument));
        assertEquals("Cannot remove item from singleton set", ex.getMessage());
    }
}