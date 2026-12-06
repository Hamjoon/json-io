import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class SingletonList_contains_Test {

    /**
     * Simple point class used by a few tests.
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
            if (!(o instanceof Point))
                return false;
            Point p = (Point) o;
            return (p.x == x) && (p.y == y);
        }

        @Override
        public int hashCode() {
            return (x * 31) + y;
        }
    }

    /**
     * Class whose {@code equals} always throws an exception.
     */
    class ExplodingEquals {

        @Override
        public boolean equals(Object o) {
            throw new IllegalStateException("boom");
        }
    }

    static Stream<Arguments> uninitializedArguments() {
        return Stream.of(// explicit cast to avoid ambiguity
        Arguments.of("anyValue"), Arguments.of((Object) null));
    }

    static Stream<Arguments> initializedEqualArguments() {
        return Stream.of(Arguments.of("alpha"));
    }

    static Stream<Arguments> nullElementArguments() {
        return Stream.of(Arguments.of("anyValue"), Arguments.of((Object) null));
    }

//     @Test
//     void containsReturnsFalseWhenListIsUninitialized() {
//         SingletonList<String> list = new SingletonList<>();
//         assertFalse(list.contains("anything"));
//         assertFalse(list.contains(null));
//     }

//     @Test
//     void containsReturnsTrueWhenElementMatches() {
//         SingletonList<String> list = new SingletonList<>("hello");
//         assertTrue(list.contains("hello"));
//     }

//     @Test
//     void containsReturnsFalseWhenElementDoesNotMatch() {
//         SingletonList<String> list = new SingletonList<>("hello");
//         assertFalse(list.contains("world"));
//         assertFalse(list.contains(null));
//     }

//     @Test
//     void containsThrowsNPEWhenStoredElementIsNull() {
//         SingletonList<String> list = new SingletonList<>();
//         // Initialise the list with a null element via set (the API permits this)
//         list.set(0, null);
//         // The implementation calls element.equals(o) which triggers NPE
//         assertThrows(NullPointerException.class, () -> list.contains(null));
//         assertThrows(NullPointerException.class, () -> list.contains("anything"));
//     }

//     @Test
//     void containsWorksWithNonStringTypes() {
//         SingletonList<Integer> list = new SingletonList<>(42);
//         assertTrue(list.contains(42));
//         assertFalse(list.contains(43));
//         // Different type but equal value – should be false because Integer.equals(Long) is false
//         assertFalse(list.contains(42L));
//     }

//     @Test
//     void containsUsesObjectEqualsSemantics() {
//         // Custom class with overridden equals (the inner Point defined above)
//         Point p1 = new Point(1, 2);
//         Point p2 = new Point(1, 2);
//         Point p3 = new Point(2, 3);
//         SingletonList<Point> list = new SingletonList<>(p1);
//         assertTrue(list.contains(p2), "contains should rely on equals, not identity");
//         assertFalse(list.contains(p3));
//     }

    /**
     * Group: SingletonList.contains(Object) - Uninitialized element
     * The list has never been given a real element (still holds the sentinel).
     * Any argument must result in {@code false}.
     */
//     @ParameterizedTest(name = "[{index}] contains({0}) → false")
//     @MethodSource("uninitializedArguments")
//     void containsReturnsFalseWhenUninitialized(Object argument) {
//         SingletonList<String> list = new SingletonList<>();
//         assertFalse(list.contains(argument));
//     }

    /**
     * Group: SingletonList.contains(Object) - Initialized element equals argument
     * After the list is initialised with a concrete value, {@code contains}
     * must return {@code true} when the argument equals that value.
     */
//     @ParameterizedTest(name = "[{index}] contains({0}) → true")
//     @MethodSource("initializedEqualArguments")
//     void containsReturnsTrueWhenElementEqualsArgument(String argument) {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         assertTrue(list.contains(argument));
//     }

    /**
     * Group: SingletonList.contains(Object) - Null element throws NullPointerException
     * The stored element is {@code null}.  The implementation invokes
     * {@code element.equals(o)} which leads to an NPE for any argument.
     */
//     @ParameterizedTest(name = "[{index}] contains({0}) → NPE")
//     @MethodSource("nullElementArguments")
//     void containsThrowsNPEWhenElementIsNull(Object argument) {
//         SingletonList<String> list = new SingletonList<>();
//         // Directly set the internal element to null via the public API.
//         list.set(0, null);
//         assertThrows(NullPointerException.class, () -> list.contains(argument));
//     }

    /**
     * Group: SingletonList.contains(Object) - Element equals throws RuntimeException
     * The stored element's {@code equals} method deliberately throws an
     * {@link IllegalStateException}.  The {@code contains} method must not
     * swallow the exception – it should propagate it unchanged.
     */
//     @Test
//     void containsPropagatesExceptionFromElementEquals() {
//         SingletonList<ExplodingEquals> list = new SingletonList<>(new ExplodingEquals());
//         assertThrows(IllegalStateException.class, () -> list.contains("trigger"));
//     }
}