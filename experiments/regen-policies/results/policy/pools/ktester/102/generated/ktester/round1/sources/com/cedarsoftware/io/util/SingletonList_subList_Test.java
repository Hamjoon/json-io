package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SingletonList_subList_Test {

    // constructed with no element
    private SingletonList<String> emptySingleton;

    // constructed with a non‑null element
    private SingletonList<String> singletonWithValue;

    @BeforeEach
    void setupBeforeEach() {
        // element == UNINITIALIZED
        emptySingleton = new SingletonList<>();
        // element is initialized
        singletonWithValue = new SingletonList<>("value");
    }

    /**
     * Helper that uses reflection to set the private {@code element} field.
     */
    private static void setInternalElement(SingletonList<?> list, Object value) {
        try {
            Field elementField = SingletonList.class.getDeclaredField("element");
            elementField.setAccessible(true);
            elementField.set(list, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set internal element via reflection", e);
        }
    }

    /**
     * Supplies arguments for the {@link #subListBehaviorMatrix} test.
     *
     * Each argument consists of:
     * <ul>
     *   <li>fromIndex</li>
     *   <li>toIndex</li>
     *   <li>whether the internal element should be initialized</li>
     *   <li>the value to initialise the element with (null allowed)</li>
     *   <li>expected outcome type: "EMPTY", "SINGLETON", or "EXCEPTION"</li>
     *   <li>optional description (used only for readability in the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> subListScenarios() {
        return Stream.of(// ---- empty list scenarios -------------------------------------------------
        Arguments.of(0, 0, false, null, "EMPTY", "both zero, element UNINITIALIZED"), Arguments.of(0, 0, true, "any", "EMPTY", "both zero, element initialized (shortcut)"), Arguments.of(3, 7, false, null, "EMPTY", "non‑zero indices, element UNINITIALIZED"), Arguments.of(-5, 10, false, null, "EMPTY", "negative fromIndex, element UNINITIALIZED"), Arguments.of(0, 1, false, null, "EMPTY", "range (0,1) but element UNINITIALIZED"), // ---- singleton list scenarios --------------------------------------------
        Arguments.of(0, 1, true, "test", "SINGLETON", "valid range, element = \"test\""), Arguments.of(0, 1, true, null, "SINGLETON", "valid range, element = null"), // Integer element – we will use a raw SingletonList for this case
        Arguments.of(0, 1, true, 42, "SINGLETON", "valid range, element = Integer 42"), // ---- exception scenarios --------------------------------------------------
        Arguments.of(1, 1, true, "x", "EXCEPTION", "fromIndex != 0"), Arguments.of(0, 2, true, "x", "EXCEPTION", "toIndex != 1"), Arguments.of(5, 1, true, "x", "EXCEPTION", "fromIndex != 0, toIndex == 1"), Arguments.of(-1, 0, true, "x", "EXCEPTION", "negative fromIndex, element initialized"), Arguments.of(0, -1, true, "x", "EXCEPTION", "negative toIndex, element initialized"), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, true, "x", "EXCEPTION", "both indices max int"), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, true, "x", "EXCEPTION", "both indices min int"), Arguments.of(0, Integer.MAX_VALUE, true, "x", "EXCEPTION", "toIndex max int"), Arguments.of(Integer.MAX_VALUE, 1, true, "x", "EXCEPTION", "fromIndex max int, toIndex 1"), Arguments.of(Integer.MIN_VALUE, 1, true, "x", "EXCEPTION", "fromIndex min int, toIndex 1"), Arguments.of(0, Integer.MIN_VALUE, true, "x", "EXCEPTION", "toIndex min int"));
    }

    @Test
    void subListReturnsEmptyListWhenFromAndToAreZeroAndElementUninitialized() {
        List<String> result = emptySingleton.subList(0, 0);
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Result should be an empty list");
        assertEquals(0, result.size(), "Size of the result list must be zero");
    }

    @Test
    void subListReturnsEmptyListWhenFromAndToAreZeroEvenIfElementIsInitialized() {
        // According to the implementation, the (fromIndex == 0 && toIndex == 0) shortcut
        // returns an empty list regardless of the element state.
        List<String> result = singletonWithValue.subList(0, 0);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void subListReturnsSingletonListWhenFromIsZeroAndToIsOne() {
        List<String> result = singletonWithValue.subList(0, 1);
        assertNotNull(result);
        assertEquals(1, result.size(), "Result should contain exactly one element");
        assertEquals("value", result.get(0), "The element in the sub‑list must match the stored value");
        // Verify immutability of the returned list (Collections.singletonList is immutable)
        assertThrows(UnsupportedOperationException.class, () -> result.add("another"));
    }

    @Test
    void subListThrowsWhenFromIndexIsNotZero() {
        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> singletonWithValue.subList(1, 1));
        assertTrue(ex.getMessage().contains("fromIndex: 1"));
    }

    @Test
    void subListThrowsWhenToIndexIsNotOne() {
        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> singletonWithValue.subList(0, 2));
        assertTrue(ex.getMessage().contains("toIndex: 2"));
    }

    @Test
    void subListThrowsWhenBothIndicesAreInvalid() {
        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> emptySingleton.subList(5, 10));
        assertTrue(ex.getMessage().contains("fromIndex: 5"));
        assertTrue(ex.getMessage().contains("toIndex: 10"));
    }

    @ParameterizedTest(name = "[{index}] from={0}, to={1}, init={2}, value={3} ⇒ {4}")
    @MethodSource("subListScenarios")
    void subListBehaviorMatrix(int fromIndex, int toIndex, boolean initElement, Object elementValue, String expectedOutcome, String description) {
        // Choose the appropriate generic type for the list.
        SingletonList<?> list;
        if (elementValue instanceof Integer) {
            // Raw type is sufficient for the integer case.
            list = new SingletonList<>();
        } else {
            // Use a String‑typed list for all other cases.
            @SuppressWarnings("unchecked")
            SingletonList<String> typed = new SingletonList<>();
            list = typed;
        }
        // Initialise the internal element if required.
        if (initElement) {
            setInternalElement(list, elementValue);
        }
        // Execute and verify according to the expected outcome.
        switch(expectedOutcome) {
            case "EMPTY":
                List<?> resultEmpty = list.subList(fromIndex, toIndex);
                assertNotNull(resultEmpty, description + " – result must not be null");
                assertTrue(resultEmpty.isEmpty(), description + " – expected empty list");
                break;
            case "SINGLETON":
                List<?> resultSingleton = list.subList(fromIndex, toIndex);
                assertNotNull(resultSingleton, description + " – result must not be null");
                assertEquals(1, resultSingleton.size(), description + " – expected singleton list size 1");
                assertEquals(elementValue, resultSingleton.get(0), description + " – element mismatch");
                // Verify immutability of the returned singleton list.
                assertThrows(UnsupportedOperationException.class, () -> ((List) resultSingleton).add(new Object()), description + " – singleton list should be immutable");
                break;
            case "EXCEPTION":
                IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> list.subList(fromIndex, toIndex), description + " – expected IndexOutOfBoundsException");
                // The message always contains both indices; checking for their presence makes the test robust.
                assertTrue(ex.getMessage().contains("fromIndex: " + fromIndex), "Exception message must contain the fromIndex");
                assertTrue(ex.getMessage().contains("toIndex: " + toIndex), "Exception message must contain the toIndex");
                break;
            default:
                fail("Unexpected expectedOutcome value: " + expectedOutcome);
        }
    }

    @Test
    void subListReturnsSingletonListWhenElementIsNull() {
        SingletonList<String> list = new SingletonList<>();
        // explicitly initialise to null
        setInternalElement(list, null);
        List<String> result = list.subList(0, 1);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNull(result.get(0), "The singleton list should contain the null element");
    }

    @Test
    void subListReturnsSingletonListWhenElementIsInteger() {
        // Use raw type because the generic parameter is Integer, not String.
        @SuppressWarnings("unchecked")
        SingletonList<Integer> intList = new SingletonList<>();
        setInternalElement(intList, 42);
        List<Integer> result = intList.subList(0, 1);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Integer.valueOf(42), result.get(0));
    }
}
