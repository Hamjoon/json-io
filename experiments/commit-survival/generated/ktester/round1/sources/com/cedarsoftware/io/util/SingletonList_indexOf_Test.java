import com.cedarsoftware.io.util.SingletonList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class SingletonList_indexOf_Test {

    private SingletonList<String> listWithElement;

    private SingletonList<String> emptyList;

    private SingletonList<Object> listWithNullElement;

    class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new IllegalArgumentException("bad equals");
        }
    }

//     class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new IllegalArgumentException("bad equals");
        }
    }

    /**
     * Simple point class used in some tests.
     */
    class Point {

        final int x;

        final int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Point))
                return false;
            Point p = (Point) o;
            return (x == p.x) && (y == p.y);
        }

        @Override
        public int hashCode() {
            return (31 * x) + y;
        }
    }

//     class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new IllegalArgumentException("bad equals");
        }
    }

    /**
     * Helper class whose equals always throws.
     */
    @BeforeEach
    void setupBeforeEach() {
        // List that contains a non‑null element.
        listWithElement = new SingletonList<>("hello");
        // List created with the no‑arg constructor – element stays UNINITIALIZED.
        emptyList = new SingletonList<>();
        // List created with a null element – constructor converts null to UNINITIALIZED.
        listWithNullElement = new SingletonList<>(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        listWithElement = null;
        emptyList = null;
        listWithNullElement = null;
    }

    private static Stream<Arguments> provideIndexOfScenarios() {
        return Stream.of(arguments("hello", 0), arguments("different", -1));
    }

//     @Test
//     void indexOf_ElementMatches_ReturnsZero() {
//         // given
//         Object search = "hello";
//         // when
//         int result = listWithElement.indexOf(search);
//         // then
//         assertEquals(0, result, "indexOf should return 0 when the stored element equals the argument");
//     }

//     @Test
//     void indexOf_ElementDoesNotMatch_ReturnsMinusOne() {
//         // given
//         Object search = "world";
//         // when
//         int result = listWithElement.indexOf(search);
//         // then
//         assertEquals(-1, result, "indexOf should return -1 when the stored element does not equal the argument");
//     }

//     @Test
//     void indexOf_UninitializedList_ReturnsMinusOne() {
//         // given
//         Object search = "anything";
//         // when
//         int result = emptyList.indexOf(search);
//         // then
//         assertEquals(-1, result, "indexOf should return -1 for a list created with the no‑arg constructor (UNINITIALIZED)");
//     }

//     @Test
//     void indexOf_NullArgumentWhenElementIsUninitialized_ReturnsMinusOne() {
//         // given
//         Object search = null;
//         // when
//         int result = listWithNullElement.indexOf(search);
//         // then
//         assertEquals(-1, result, "indexOf should return -1 when the list element is UNINITIALIZED, even if the argument is null");
//     }

//     @Test
//     void indexOf_ElementIsCustomObject_EqualityChecked() {
//         // given
//         Point stored = new Point(1, 2);
//         SingletonList<Point> pointList = new SingletonList<>(stored);
//         // when
//         int resultSame = pointList.indexOf(new Point(1, 2));
//         int resultDifferent = pointList.indexOf(new Point(2, 3));
//         // then
//         assertEquals(0, resultSame, "indexOf should return 0 for an equal custom object");
//         assertEquals(-1, resultDifferent, "indexOf should return -1 for a non‑equal custom object");
//     }

    /**
     * Same reference test – the exact object stored in the list is passed to {@code indexOf}.
     */
//     @Test
//     void indexOf_SameReference_ReturnsZero() {
//         String obj = "sameInstance";
//         SingletonList<String> list = new SingletonList<>(obj);
//         assertEquals(0, list.indexOf(obj), "indexOf should return 0 when the same object reference is supplied");
//     }

    /**
     * Null argument with a non‑null stored element must return -1.
     */
//     @Test
//     void indexOf_NullArgumentWithNonNullElement_ReturnsMinusOne() {
//         SingletonList<String> list = new SingletonList<>("test");
//         assertEquals(-1, list.indexOf(null), "indexOf(null) should return -1 when stored element is non‑null");
//     }

    /**
     * Simulate a list whose internal element is {@code null}. The public API does not allow
     * creating such a list, so we use reflection to inject the state. The method should
     * throw a {@link NullPointerException} because {@code element.equals(o)} dereferences
     * a null reference.
     */
//     @Test
//     void indexOf_NullStoredElement_ThrowsNullPointerException() throws Exception {
//         // Create a list that would normally have UNINITIALIZED.
//         SingletonList<Object> list = new SingletonList<>();
//         // Force the private field 'element' to be null via reflection.
//         Field elementField = SingletonList.class.getDeclaredField("element");
//         elementField.setAccessible(true);
//         elementField.set(list, null);
//         // The call must propagate NPE.
//         assertThrows(NullPointerException.class, () -> list.indexOf("anything"), "indexOf should propagate NullPointerException when stored element is null");
//     }

    /**
     * After calling {@code clear()}, the internal element is reset to {@code UNINITIALIZED},
     * therefore {@code indexOf} must behave like an empty list.
     */
//     @Test
//     void indexOf_AfterClear_ReturnsMinusOne() {
//         // resets to UNINITIALIZED
//         listWithElement.clear();
//         assertEquals(-1, listWithElement.indexOf("any"), "indexOf should return -1 after clear()");
//     }

    /**
     * After removing the sole element, the list becomes empty (element becomes UNINITIALIZED).
     */
//     @Test
//     void indexOf_AfterRemove_ReturnsMinusOne() {
//         // remove the only element
//         listWithElement.remove(0);
//         assertEquals(-1, listWithElement.indexOf("any"), "indexOf should return -1 after remove(0)");
//     }

    /**
     * Stored element overrides {@code equals} to always throw {@link IllegalArgumentException}.
     * The exception must propagate out of {@code indexOf}.
     */
//     @Test
//     void indexOf_ElementEqualsThrowsIllegalArgumentException_Propagates() throws Exception {
//         class BadEquals {
// 
//             @Override
//             public boolean equals(Object o) {
//                 throw new IllegalArgumentException("bad equals");
//             }
//         }
//         BadEquals bad = new BadEquals();
//         // Build a list and inject the bad element via reflection.
//         SingletonList<Object> list = new SingletonList<>();
//         Field elementField = SingletonList.class.getDeclaredField("element");
//         elementField.setAccessible(true);
//         elementField.set(list, bad);
//         // The call should propagate the IllegalArgumentException.
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> list.indexOf("anyValue"), "indexOf must propagate IllegalArgumentException thrown by element.equals()");
//         assertEquals("bad equals", thrown.getMessage());
//     }

    /**
     * Parameterized test covering both matching and non‑matching scenarios for a
     * list that contains a single string element.
     */
//     @ParameterizedTest(name = "{index} => search={0}, expected={1}")
//     @MethodSource("provideIndexOfScenarios")
//     void indexOf_ParameterizedScenarios(Object search, int expected) {
//         assertEquals(expected, listWithElement.indexOf(search), () -> "indexOf should return " + expected + " for search=" + search);
//     }
}