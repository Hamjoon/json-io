import com.cedarsoftware.io.util.SingletonMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.Serializable;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.DayOfWeek;
import java.util.Collections;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class SingletonMap_remove_Test {

    private SingletonMap<String, Integer> map;

    class CustomKey {

        final String id;

        CustomKey(String id) {
            this.id = id;
        }
    }

    /**
     * Simple custom key class used in some test cases.
     */
//     class CustomKey {

        final String id;

        CustomKey(String id) {
            this.id = id;
        }
    }

//     class CustomKey {

        final String id;

        CustomKey(String id) {
            this.id = id;
        }
    }

    /**
     * Simple custom key class used in some test cases.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonMap with a known key/value pair.
        map = new SingletonMap<>("one", 1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required but keeps the pattern consistent
        map = null;
    }

    /**
     * Supplies a wide range of key objects to the parameterized test.
     */
    private static Stream<Arguments> provideVariousKeys() {
        // custom key class for testing (local to this method)
        class CustomKey {

            final String id;

            CustomKey(String id) {
                this.id = id;
            }
        }
        Object brokenEquals = new Object() {

            @Override
            public boolean equals(Object o) {
                throw new RuntimeException("equals broken");
            }
        };
        // dynamic proxy implementing Serializable
        Object proxy = Proxy.newProxyInstance(SingletonMap_remove_Test.class.getClassLoader(), new Class[] { Serializable.class }, (p, m, a) -> null);
        // lambda supplier
        Supplier<String> lambdaSupplier = () -> "test";
        return Stream.of(Arguments.of((Object) null), Arguments.of("someKey"), Arguments.of(12345), Arguments.of(Boolean.TRUE), Arguments.of(Long.valueOf(123L)), Arguments.of(Double.valueOf(3.14159)), Arguments.of(Float.valueOf(1.23F)), Arguments.of(Short.valueOf((short) 5)), Arguments.of(Byte.valueOf((byte) 2)), Arguments.of(new char[] { 'a', 'b' }), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(new int[][] { { 1 }, { 2 } }), Arguments.of(Collections.emptyList()), Arguments.of(Collections.emptyMap()), Arguments.of(Collections.emptySet()), Arguments.of(new CustomKey("id")), Arguments.of(new String("sameKey")), Arguments.of(Integer.valueOf(42)), Arguments.of(new Object()), Arguments.of(new BigInteger("123")), Arguments.of(new BigDecimal("45.67")), Arguments.of(DayOfWeek.MONDAY), Arguments.of(String.class), Arguments.of(lambdaSupplier), Arguments.of(proxy), Arguments.of(brokenEquals), Arguments.of(new Thread()), Arguments.of(Optional.empty()));
    }

    @Test
    void remove_ShouldThrowUnsupportedOperationException() {
        // GIVEN a SingletonMap containing a single entry
        // WHEN remove is invoked with the existing key
        // THEN an UnsupportedOperationException is thrown
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.remove("one"));
        assertEquals("Cannot remove item from SingletonMap", ex.getMessage());
    }

    @Test
    void remove_WithNonExistingKey_ShouldThrowUnsupportedOperationException() {
        // GIVEN a SingletonMap containing a single entry
        // WHEN remove is invoked with a key that is not present
        // THEN an UnsupportedOperationException is still thrown (behavior is independent of key)
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.remove("two"));
        assertEquals("Cannot remove item from SingletonMap", ex.getMessage());
    }

    @Test
    void remove_WithNullKey_ShouldThrowUnsupportedOperationException() {
        // GIVEN a SingletonMap containing a single entry
        // WHEN remove is invoked with a null key
        // THEN an UnsupportedOperationException is thrown
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.remove(null));
        assertEquals("Cannot remove item from SingletonMap", ex.getMessage());
    }

    /**
     * Parameterized test that exercises {@code remove} with many different key types.
     * All cases must result in {@link UnsupportedOperationException} with the same message.
     */
    @ParameterizedTest(name = "[{index}] remove({0}) throws UnsupportedOperationException")
    @MethodSource("provideVariousKeys")
    void remove_ShouldThrowUnsupportedOperationException_ForVariousKeys(Object key) {
        // WHEN attempting to remove any key from the immutable map
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.remove(key));
        // THEN the exception message matches the contract
        assertEquals("Cannot remove item from SingletonMap", ex.getMessage(), () -> "Unexpected message for key: " + key);
    }
}