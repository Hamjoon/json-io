import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_contains_Test {

    // created with default ctor
//     private SingletonList<String> emptyList;

    // created with ctor(null)
//     private SingletonList<String> nullElementList;

    // created with a real element
//     private SingletonList<String> populatedList;

    class Wrapper {

        final int id;

        Wrapper(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Wrapper) && (((Wrapper) o).id == this.id);
        }
    }

//     class Wrapper {

        final int id;

        Wrapper(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Wrapper) && (((Wrapper) o).id == this.id);
        }
    }

    class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Bad equals!");
        }
    }

    class CastEquals {

        @Override
        public boolean equals(Object o) {
            // Force a cast to String – will throw ClassCastException for non‑String args
            String s = ((String) o);
            return s.equals("cast");
        }
    }

//     class Wrapper {

        final int id;

        Wrapper(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Wrapper) && (((Wrapper) o).id == this.id);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
//         emptyList = new SingletonList<>();
//         nullElementList = new SingletonList<>(null);
//         populatedList = new SingletonList<>("hello");
    }

    static Stream<Arguments> differentArgumentProvider() {
        // Integer and Date – both are incompatible with the stored String element
        return Stream.of(Arguments.of(123), Arguments.of(new Date()));
    }

    @Test
    @DisplayName("contains returns false when list is empty (UNINITIALIZED)")
    void containsReturnsFalseWhenEmpty() {
        assertFalse(emptyList.contains("any"));
        assertFalse(emptyList.contains(null));
    }

    @Test
    @DisplayName("contains returns false when constructed with null (treated as empty)")
    void containsReturnsFalseWhenConstructedWithNull() {
        assertFalse(nullElementList.contains("any"));
        assertFalse(nullElementList.contains(null));
    }

    @Test
    @DisplayName("contains returns true when the stored element equals the argument")
    void containsReturnsTrueForEqualElement() {
        assertTrue(populatedList.contains("hello"));
    }

    @Test
    @DisplayName("contains returns false when the stored element does not equal the argument")
    void containsReturnsFalseForNonEqualElement() {
        assertFalse(populatedList.contains("world"));
        assertFalse(populatedList.contains(null));
    }

//     @Test
//     @DisplayName("contains works with custom objects that implement equals")
//     void containsWorksWithCustomEquals() {
//         // Local Wrapper class (identical to the outer one) – used to verify that
//         // equals logic is respected.
//         class Wrapper {
// 
//             final int id;
// 
//             Wrapper(int id) {
//                 this.id = id;
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 return (o instanceof Wrapper) && (((Wrapper) o).id == this.id);
//             }
//         }
//         SingletonList<Wrapper> list = new SingletonList<>(new Wrapper(42));
//         assertTrue(list.contains(new Wrapper(42)));
//         assertFalse(list.contains(new Wrapper(7)));
//     }

    @Test
    @DisplayName("contains throws NullPointerException when stored element is null")
    void containsThrowsNPEWhenElementIsNull() {
        // nullElementList already holds a null element
        assertThrows(NullPointerException.class, () -> nullElementList.contains(null));
        assertThrows(NullPointerException.class, () -> nullElementList.contains("any"));
    }

    @Test
    @DisplayName("contains returns false after clear() is called")
    void containsReturnsFalseAfterClear() {
        // should reset to UNINITIALIZED
        populatedList.clear();
        assertFalse(populatedList.contains("any"));
        assertFalse(populatedList.contains(null));
    }

    @Test
    @DisplayName("contains reflects changes made by set(0, newValue)")
    void containsReflectsSetOperation() {
        // replace "hello" with "new"
        populatedList.set(0, "new");
        assertTrue(populatedList.contains("new"));
        assertFalse(populatedList.contains("hello"));
    }

//     @ParameterizedTest(name = "contains with argument of type {0} should return false")
//     @MethodSource("differentArgumentProvider")
//     @DisplayName("contains returns false for arguments of incompatible type")
//     void containsReturnsFalseForDifferentArgumentTypes(Object arg) {
//         // List stores a String "test"
//         SingletonList<String> list = new SingletonList<>("test");
//         assertFalse(list.contains(arg));
//     }

//     @Test
//     @DisplayName("contains propagates RuntimeException from faulty equals implementation")
//     void containsPropagatesRuntimeExceptionFromEquals() {
//         SingletonList<BadEquals> list = new SingletonList<>(new BadEquals());
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> list.contains("any"));
//         assertEquals("Bad equals!", ex.getMessage());
//     }

//     @Test
//     @DisplayName("contains works correctly with Boolean.FALSE element")
//     void containsWorksWithBooleanFalseElement() {
//         SingletonList<Boolean> boolList = new SingletonList<>(Boolean.FALSE);
//         assertTrue(boolList.contains(Boolean.FALSE));
//         assertFalse(boolList.contains(Boolean.TRUE));
//     }

//     @Test
//     @DisplayName("contains propagates ClassCastException from equals that casts argument")
//     void containsPropagatesClassCastExceptionFromEquals() {
//         SingletonList<CastEquals> list = new SingletonList<>(new CastEquals());
//         assertThrows(ClassCastException.class, () -> list.contains(123));
//     }
}