package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonList_add_Test {

    private SingletonList<String> list;

    /* -------------------------------------------------------------
     *  Helper class used in one of the parameterized tests.
     * ------------------------------------------------------------- */
    private static final class CustomObject {

        private final String id;

        CustomObject(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomObject))
                return false;
            CustomObject that = (CustomObject) o;
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return "CustomObject{id='" + id + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test starts with a fresh, uninitialized list
        list = new SingletonList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and avoid accidental reuse
        list = null;
    }

    private static Stream<Arguments> provideSuccessfulAdds() {
        return Stream.of(// Branch coverage group
        Arguments.of("first", "Add a non‑null element to a freshly created SingletonList"), Arguments.of(null, "Add a null element to a freshly created SingletonList"), // Additional valid adds group
        Arguments.of("", "Add an empty string as the first element"), Arguments.of(0, "Add an Integer (zero) as the first element"), Arguments.of(new CustomObject("id"), "Add a user‑defined object as the first element"));
    }

    @Test
    void testAddToEmptyListSucceeds() {
        // given
        String element = "first";
        // when
        boolean added = list.add(element);
        // then
        assertTrue(added, "add should return true for the first element");
        assertEquals(1, list.size(), "size should be 1 after adding");
        assertEquals(element, list.get(0), "retrieved element should match the added value");
    }

    @Test
    void testAddNullToEmptyListSucceeds() {
        // given
        String element = null;
        // when
        boolean added = list.add(element);
        // then
        assertTrue(added, "add should return true even when adding null");
        assertEquals(1, list.size(), "size should be 1 after adding null");
        assertNull(list.get(0), "retrieved element should be null");
    }

    @Test
    void testAddToInitializedListThrows() {
        // given
        list.add("initial");
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> list.add("second"), "Adding a second element must throw UnsupportedOperationException");
    }

    @Test
    void testAddAfterSetOnUninitializedWorks() {
        // given
        // initializes the list via set
        list.set(0, "setValue");
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> list.add("another"), "Adding after list has been initialized via set should fail");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the first two groups (branch coverage
     *  and additional valid adds). They all expect a successful add.
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] add({0}) → {1}")
//     @MethodSource("provideSuccessfulAdds")
//     void testAddSuccessful(Object element, String description) {
//         // when
//         boolean added = list.add(element);
//         // then
//         assertTrue(added, description + " – add should return true");
//         assertEquals(1, list.size(), description + " – size must be 1 after add");
//         assertSame(element, list.get(0), description + " – stored element must be the one added");
//     }

    /* -------------------------------------------------------------
     *  Tests that verify the second add always throws
     * ------------------------------------------------------------- */
    @Test
    void testAddSecondElementThrows_UniqueValue() {
        // given
        list.add("first");
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> list.add("second"), "Adding a second distinct element must throw UnsupportedOperationException");
    }

    @Test
    void testAddSecondElementThrows_NullValue() {
        // given
        list.add(null);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> list.add(null), "Adding a second null element must throw UnsupportedOperationException");
    }

    @Test
    void testAddSecondElementThrows_DuplicateValue() {
        // given
        list.add("duplicate");
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> list.add("duplicate"), "Adding the same value again must throw UnsupportedOperationException");
    }

    /* -------------------------------------------------------------
     *  Verify that after an exception the original element is still
     *  accessible and the list state is unchanged.
     * ------------------------------------------------------------- */
    @Test
    void testStateUnchangedAfterException() {
        // given: first successful add
        String first = "first";
        list.add(first);
        // when: second add throws
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.add("second"), "Second add should throw UnsupportedOperationException");
        // then: original element is still present and size unchanged
        assertEquals(1, list.size(), "Size must remain 1 after exception");
        assertEquals(first, list.get(0), "Original element must remain unchanged after exception");
        assertNotNull(ex.getMessage(), "Exception should contain a message");
    }
}