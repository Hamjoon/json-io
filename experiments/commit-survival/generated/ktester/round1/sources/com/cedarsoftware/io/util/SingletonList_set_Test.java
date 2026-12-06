import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class SingletonList_set_Test {

//     private SingletonList<String> list;

    class CustomObject {

        final String name;

        CustomObject(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomObject))
                return false;
            return name.equals(((CustomObject) o).name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }

        @Override
        public String toString() {
            return ("CustomObject{" + name) + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a list with a known element before each test.
        // Most tests start with a non‑null element; individual tests
        // will overwrite this if a different initial state is required.
//         list = new SingletonList<>("initial");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state
        list = null;
    }

    private static Stream<Integer> invalidIndexProvider() {
        return Stream.of(-1, 1, Integer.MAX_VALUE);
    }

    @Test
    void set_ReplacesElementAtIndexZero_ReturnsOldElement() {
        // given
        String newElement = "new";
        // when
        String oldElement = list.set(0, newElement);
        // then
        assertEquals("initial", oldElement, "set should return the previous element");
        assertEquals(newElement, list.get(0), "element at index 0 should be replaced");
    }

    @Test
    void set_WithNullElement_ReplacesAndReturnsOld() {
        // when
        String oldElement = list.set(0, null);
        // then
        assertEquals("initial", oldElement, "old element should be returned even when new element is null");
        assertNull(list.get(0), "element at index 0 should become null");
    }

    @Test
    void set_InvalidIndex_ThrowsIndexOutOfBoundsException() {
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(1, "ignored"), "set should throw IndexOutOfBoundsException for any index other than 0");
    }

    /* -------------------------------------------------------------
     Normal replacement scenarios (sequential calls)
    -------------------------------------------------------------
     */
//     @Test
//     void set_NormalReplacementScenarios_Sequential() {
//         // start with an empty list (element == null)
//         list = new SingletonList<>(null);
//         // 1) set(0, "first") → old = null, new = "first"
//         String old1 = list.set(0, "first");
//         assertNull(old1, "First set should return null because previous element was null");
//         assertEquals("first", list.get(0), "Element should be updated to \"first\"");
//         // 2) set(0, "second") → old = "first", new = "second"
//         String old2 = list.set(0, "second");
//         assertEquals("first", old2, "Second set should return the previous element \"first\"");
//         assertEquals("second", list.get(0), "Element should be updated to \"second\"");
//         // 3) set(0, null) → old = "second", new = null
//         String old3 = list.set(0, null);
//         assertEquals("second", old3, "Replacing with null should return the previous non‑null element");
//         assertNull(list.get(0), "Element should become null after replacement with null");
//     }

    /* -------------------------------------------------------------
     Self‑replacement (same value) – also sequential
    -------------------------------------------------------------
     */
//     @Test
//     void set_SelfReplacement_Sequential() {
//         list = new SingletonList<>(null);
//         // first insertion of "same"
//         String old1 = list.set(0, "same");
//         assertNull(old1, "First insertion should return null");
//         assertEquals("same", list.get(0), "Element should be \"same\" after first set");
//         // second insertion of the same value
//         String old2 = list.set(0, "same");
//         assertEquals("same", old2, "Second set of the same value should return the previous value");
//         assertEquals("same", list.get(0), "Element should remain unchanged after self‑replacement");
//     }

    /* -------------------------------------------------------------
     Null replacement when element already null
    -------------------------------------------------------------
     */
//     @Test
//     void set_NullWhenAlreadyNull_ReturnsNullAndUnchanged() {
//         list = new SingletonList<>(null);
//         String old = list.set(0, null);
//         assertNull(old, "Setting null over null should return null");
//         assertNull(list.get(0), "Stored element should still be null");
//     }

    /* -------------------------------------------------------------
     Invalid index handling – each case independent
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "set_InvalidIndex_{index}_Throws")
//     @MethodSource("invalidIndexProvider")
//     void set_InvalidIndex_ThrowsException(int invalidIndex) {
//         // Use a fresh list with a known element
//         list = new SingletonList<>("initial");
//         // Verify exception is thrown
//         IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> list.set(invalidIndex, "any"), "set should throw IndexOutOfBoundsException for index " + invalidIndex);
//         assertTrue(ex.getMessage().contains(String.valueOf(invalidIndex)));
//         // Ensure the stored element was not modified
//         assertEquals("initial", list.get(0), "Element should remain unchanged after exception");
//     }

    /* -------------------------------------------------------------
     Exception does not modify stored element (mixed scenario)
    -------------------------------------------------------------
     */
//     @Test
//     void set_ExceptionDoesNotModifyStoredElement() {
//         // prime the list with a known element "initial"
//         list = new SingletonList<>("initial");
//         // first set with index 0, element "initial" (old element is null)
//         String old1 = list.set(0, "initial");
//         assertNull(old1, "First set on a list with null element should return null");
//         assertEquals("initial", list.get(0), "Element should now be \"initial\"");
//         // attempt invalid set at index 1 – should throw and leave element unchanged
//         assertThrows(IndexOutOfBoundsException.class, () -> list.set(1, "new"), "Invalid index should throw IndexOutOfBoundsException");
//         assertEquals("initial", list.get(0), "Element must remain \"initial\" after failed set");
//     }

    /* -------------------------------------------------------------
     Type variance – Integer elements
    -------------------------------------------------------------
     */
//     @Test
//     void set_TypeVariance_IntegerElements_Sequential() {
//         // start with an empty list of Integer (element == null)
//         SingletonList<Integer> intList = new SingletonList<>(null);
//         // set 42
//         Integer old1 = intList.set(0, 42);
//         assertNull(old1, "First integer set should return null");
//         assertEquals(42, intList.get(0));
//         // set 100
//         Integer old2 = intList.set(0, 100);
//         assertEquals(42, old2, "Second integer set should return previous value 42");
//         assertEquals(100, intList.get(0));
//     }

    /* -------------------------------------------------------------
     Custom object replacement – uses a simple POJO with proper equals()
    -------------------------------------------------------------
     */
//     @Test
//     void set_CustomObjectReplacement_Sequential() {
//         // simple custom object used for testing
//         SingletonList<CustomObject> objList = new SingletonList<>(null);
//         CustomObject a = new CustomObject("A");
//         CustomObject b = new CustomObject("B");
//         // store A
//         CustomObject old1 = objList.set(0, a);
//         assertNull(old1, "First custom object set should return null");
//         assertEquals(a, objList.get(0), "Stored object should be A");
//         // replace with B
//         CustomObject old2 = objList.set(0, b);
//         assertEquals(a, old2, "Replacing A with B should return the previous object A");
//         assertEquals(b, objList.get(0), "Stored object should now be B");
//     }
}