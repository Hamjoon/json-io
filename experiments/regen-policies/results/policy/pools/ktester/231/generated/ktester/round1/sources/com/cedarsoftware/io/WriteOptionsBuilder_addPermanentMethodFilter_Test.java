package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.stream.Stream;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentMethodFilter_Test {

    // Name of the permanent filter we will register; used for cleanup.
    private static final String FILTER_NAME = "testPermanentMethodFilter";

    // Example class used for the test – a simple POJO with a getter method.
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the filter is not present before each test (defensive cleanup).
        WriteOptionsBuilder.removePermanentMethodFilter(FILTER_NAME);
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove the filter after each test to avoid side‑effects on other tests.
        WriteOptionsBuilder.removePermanentMethodFilter(FILTER_NAME);
    }

    /**
     * Supplies the edge‑case arguments described in the JSON specification.
     */
    private static Stream<Arguments> edgeCaseProvider() {
        // 1. Empty string name
        MethodFilter emptyFilter = (c, n) -> true;
        // 2. Whitespace‑only name
        MethodFilter wsFilter = (c, n) -> false;
        // 3. Unicode name
        MethodFilter unicodeFilter = (c, n) -> true;
        // 4. Lambda filter (still matches the MethodFilter signature)
        MethodFilter lambdaFilter = (c, n) -> false;
        // 5. Same instance added twice – we will add it twice in the test method itself.
        MethodFilter sameInstance = (c, n) -> true;
        // 6. Very long name (1000 characters)
        String longName = "a".repeat(1000);
        MethodFilter longNameFilter = (c, n) -> true;
        return Stream.of(Arguments.of("", emptyFilter, "Empty string as name should be accepted and stored"), Arguments.of("   ", wsFilter, "Whitespace‑only name should be accepted and stored"), Arguments.of("过滤器", unicodeFilter, "Unicode characters in the filter name should be handled correctly"), Arguments.of("lambdaFilter", lambdaFilter, "Lambda expression implementing MethodFilter should be stored like any other filter"), // The sameInstance case requires a special handling: we add it twice and assert the reference stays the same.
        Arguments.of("sameInstanceFilter", sameInstance, "Adding the same MethodFilter instance twice should leave the map entry unchanged"), Arguments.of(longName, longNameFilter, "Very long filter name (1000 chars) should be accepted and stored"));
    }

    @Test
    void testAddPermanentMethodFilter() {
        // 1. Build options *before* registering the permanent filter.
        WriteOptions before = new WriteOptionsBuilder().build();
        List<Accessor> beforeAccessors = before.getAccessorsForClass(Example.class);
        boolean beforeIsMethod = beforeAccessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found")).isMethod();
        // 2. Register a permanent MethodFilter that excludes Example.getValue().
        MethodFilter filter = (clazz, methodName) -> Example.class.equals(clazz) && "getValue".equals(methodName);
        WriteOptionsBuilder.addPermanentMethodFilter(FILTER_NAME, filter);
        // 3. Build options *after* the filter has been added.
        WriteOptions after = new WriteOptionsBuilder().build();
        List<Accessor> afterAccessors = after.getAccessorsForClass(Example.class);
        boolean afterIsMethod = afterAccessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found")).isMethod();
        // 4. Verify that the accessor changed from a method to a field.
        assertTrue(beforeIsMethod, "Before adding filter the accessor should be a method");
        assertFalse(afterIsMethod, "After adding filter the accessor should be a field");
    }

    @Test
    void testAddPermanentMethodFilter_normal() {
        // accept everything
        MethodFilter filter = (c, n) -> true;
        WriteOptionsBuilder.addPermanentMethodFilter(FILTER_NAME, filter);
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertTrue(map.containsKey(FILTER_NAME), "Map should contain the added filter name");
        assertSame(filter, map.get(FILTER_NAME), "Stored filter should be the same instance that was added");
    }

    @Test
    void testAddPermanentMethodFilter_nullName() {
        MethodFilter filter = (c, n) -> false;
        Executable call = () -> WriteOptionsBuilder.addPermanentMethodFilter(null, filter);
        assertThrows(NullPointerException.class, call, "Adding a filter with a null name must throw NullPointerException");
    }

    @Test
    void testAddPermanentMethodFilter_nullFilter() {
        Executable call = () -> WriteOptionsBuilder.addPermanentMethodFilter(FILTER_NAME, null);
        assertThrows(NullPointerException.class, call, "Adding a null MethodFilter must throw NullPointerException");
    }

    @Test
    void testAddPermanentMethodFilter_duplicateNameOverwrites() {
        MethodFilter first = (c, n) -> true;
        MethodFilter second = (c, n) -> false;
        WriteOptionsBuilder.addPermanentMethodFilter(FILTER_NAME, first);
        // Overwrite with a second filter instance
        WriteOptionsBuilder.addPermanentMethodFilter(FILTER_NAME, second);
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertSame(second, map.get(FILTER_NAME), "The second filter should replace the first one for the same name");
    }

    @ParameterizedTest(name = "{index}: name=''{0}''")
    @MethodSource("edgeCaseProvider")
    void testAddPermanentMethodFilter_edgeCases(String name, MethodFilter filter, String description) {
        // Add the filter under the supplied name.
        WriteOptionsBuilder.addPermanentMethodFilter(name, filter);
        // Verify that the map contains the entry and that the stored instance matches.
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertTrue(map.containsKey(name), description + " – map should contain the key");
        assertSame(filter, map.get(name), description + " – stored filter should be the same instance");
    }

    /**
     * Special test for the “sameInstanceFilter” case because it needs to add the
     * filter twice and verify that the reference does not change.
     */
    @Test
    void testAddPermanentMethodFilter_sameInstanceAddedTwice() {
        String name = "sameInstanceFilter";
        MethodFilter filterInstance = (c, n) -> true;
        // First addition
        WriteOptionsBuilder.addPermanentMethodFilter(name, filterInstance);
        // Second addition with the *same* instance
        WriteOptionsBuilder.addPermanentMethodFilter(name, filterInstance);
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertTrue(map.containsKey(name), "Map should contain the key after two identical adds");
        assertSame(filterInstance, map.get(name), "Map entry should still reference the original filter instance after a duplicate add");
    }

    /**
     * Helper to obtain the private static BASE_METHOD_FILTERS map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, MethodFilter> getBaseMethodFilters() {
        try {
            Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
            f.setAccessible(true);
            return (Map<String, MethodFilter>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
