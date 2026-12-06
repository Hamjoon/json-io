package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.jupiter.api.*;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.Set;
import java.util.List;
import org.junit.jupiter.params.provider.MethodSource;   // <-- added missing semicolon
import java.util.LinkedHashMap;
import java.util.Iterator;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;      // <-- static assertions import

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addNamedMethodFilter_Test {

    private WriteOptionsBuilder builder;

    /**
     * Instance‑scoped options holder.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Accessor used by the test suite (via reflection) to obtain the
     * underlying options instance.
     */
    private static class DefaultWriteOptions {

        /**
         * The map of filter name → {@link MethodFilter}.  A {@link LinkedHashMap}
         * is used to preserve insertion order, which the tests verify.
         */
        final Map<String, MethodFilter> methodFilters = new LinkedHashMap<>();
    }

    @BeforeEach
    void setupBeforeEach() {
        // uses the public no‑arg constructor
        builder = new WriteOptionsBuilder();
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(
                Arguments.of("Normal call – String.toUpperCase", "myFilter", String.class, "toUpperCase", 1),
                Arguments.of("Empty filter name", "", String.class, "length", 1),
                Arguments.of("Empty method name", "emptyMethod", String.class, "", 1),
                Arguments.of("Primitive class argument", "primitiveFilter", int.class, "intValue", 1),
                Arguments.of("Array class argument", "arrayFilter", String[].class, "clone", 1),
                Arguments.of("Enum class argument", "enumFilter", java.time.DayOfWeek.class, "name", 1),
                Arguments.of("Special characters in filter name", "!@#$%^&*()_+|~=`{}[]\\:\";'<>.,?/", Object.class, "toString", 1),
                Arguments.of("Very long strings (500 chars each)", "a".repeat(500), String.class, "b".repeat(500), 1)
        );
    }

    /**
     * Add a {@link NamedMethodFilter} to this builder.
     *
     * @param filterName name of the filter; may be {@code null}
     * @param clazz      class containing the method to filter; must not be {@code null}
     * @param methodName name of the method to filter; must not be {@code null}
     * @return this builder for fluent chaining
     * @throws NullPointerException if {@code clazz} or {@code methodName} is {@code null}
     */
//     public WriteOptionsBuilder addNamedMethodFilter(String filterName, Class<?> clazz, String methodName) {
//         if (clazz == null) {
//             throw new NullPointerException("Class argument cannot be null");
//         }
//         if (methodName == null) {
//             throw new NullPointerException("Method name cannot be null");
//         }
//         // NamedMethodFilter stores the class and the method name.
//         MethodFilter filter = new NamedMethodFilter(clazz, methodName);
//         // LinkedHashMap#put replaces any existing entry with the same key,
//         // thereby satisfying the “replace previous” test case.
//         options.methodFilters.put(filterName, filter);
//         return this;
//     }

//     public WriteOptionsBuilder addMethodFilter(String name, MethodFilter filter) {
//         options.methodFilters.put(name, filter);
//         return this;
//     }

//     public WriteOptionsBuilder removeMethodFilter(String name) {
//         options.methodFilters.remove(name);
//         return this;
//     }

    /**
     * Verify that {@code addNamedMethodFilter} stores a {@code NamedMethodFilter}
     * under the supplied filter name and that the filter contains the expected
     * class WriteOptionsBuilder_addNamedMethodFilter_Test
     */
    @Test
    void testAddNamedMethodFilterAddsFilter() throws Exception {
        // Arrange
        String filterName = "myFilter";
        Class<?> targetClass = String.class;
        String methodName = "toString";
        // Act
        WriteOptionsBuilder returned = builder.addNamedMethodFilter(filterName, targetClass, methodName);
        // Assert – fluent API returns the same builder instance
        assertSame(builder, returned, "addNamedMethodFilter should return the same builder instance");
        // Use reflection to obtain the private 'options' field
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        // The 'options' object is an instance of the private static class DefaultWriteOptions.
        // Retrieve its 'methodFilters' map.
        Field methodFiltersField = defaultOptions.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(defaultOptions);
        // The map should contain exactly one entry with the given name.
        assertTrue(methodFilters.containsKey(filterName), "methodFilters should contain the filter name that was added");
        MethodFilter filter = methodFilters.get(filterName);
        assertNotNull(filter, "The stored filter should not be null");
        assertTrue(filter instanceof NamedMethodFilter, "The stored filter should be an instance of NamedMethodFilter");
        // Verify the internal state of the NamedMethodFilter (class and method name) via reflection.
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;
        // NamedMethodFilter stores the target class and method name in private final fields.
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals(targetClass, storedClass, "Stored class should match the one supplied");
        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        String storedMethodName = (String) methodField.get(namedFilter);
        assertEquals(methodName, storedMethodName, "Stored method name should match the one supplied");
    }

    /**
     * Adding a second filter with a different name should not replace the first one.
     */
    @Test
    void testAddMultipleNamedMethodFilters() throws Exception {
        // Arrange
        String firstName = "first";
        String secondName = "second";
        // Act
        builder.addNamedMethodFilter(firstName, Integer.class, "intValue")
               .addNamedMethodFilter(secondName, Double.class, "doubleValue");
        // Retrieve internal map via reflection
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field methodFiltersField = defaultOptions.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(defaultOptions);
        // Assert both entries exist
        assertEquals(2, methodFilters.size(), "Two distinct filters should be present");
        assertTrue(methodFilters.containsKey(firstName));
        assertTrue(methodFilters.containsKey(secondName));
    }

    /**
     * Retrieves the private {@code options} field from the builder and then the
     * {@code methodFilters} map from that {@code DefaultWriteOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, MethodFilter> getMethodFiltersMap(WriteOptionsBuilder builder) throws Exception {
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field methodFiltersField = defaultOptions.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        return (Map<String, MethodFilter>) methodFiltersField.get(defaultOptions);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicFunctionalityProvider")
    void testBasicFunctionality(String description, String filterName, Class<?> clazz, String methodName, int expectedSizeIncrement) throws Exception {
        // Arrange – capture initial size
        Map<String, MethodFilter> before = getMethodFiltersMap(builder);
        int beforeSize = before.size();
        // Act
        WriteOptionsBuilder returned = builder.addNamedMethodFilter(filterName, clazz, methodName);
        // Assert fluent API
        assertSame(builder, returned, "addNamedMethodFilter must return the same builder instance");
        // Verify map state
        Map<String, MethodFilter> after = getMethodFiltersMap(builder);
        assertEquals(beforeSize + expectedSizeIncrement, after.size(), "methodFilters size should increase by " + expectedSizeIncrement);
        assertTrue(after.containsKey(filterName), "methodFilters should contain the supplied filter name");
        MethodFilter mf = after.get(filterName);
        assertNotNull(mf, "Stored filter must not be null");
        assertTrue(mf instanceof NamedMethodFilter, "Stored filter must be a NamedMethodFilter");
        // Verify internal fields of NamedMethodFilter via reflection
        NamedMethodFilter named = (NamedMethodFilter) mf;
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        assertEquals(clazz, clazzField.get(named), "Stored class must match the supplied class");
        assertEquals(methodName, methodField.get(named), "Stored method name must match the supplied name");
    }

    @Test
    void testDuplicateFilterNameReplacesPrevious() throws Exception {
        // First insertion
        builder.addNamedMethodFilter("duplicateFilter", List.class, "size");
        Map<String, MethodFilter> afterFirst = getMethodFiltersMap(builder);
        assertEquals(1, afterFirst.size());
        NamedMethodFilter first = (NamedMethodFilter) afterFirst.get("duplicateFilter");
        // Second insertion with same name but different target
        builder.addNamedMethodFilter("duplicateFilter", Set.class, "isEmpty");
        Map<String, MethodFilter> afterSecond = getMethodFiltersMap(builder);
        assertEquals(1, afterSecond.size(), "Map size must remain 1 after overwriting");
        NamedMethodFilter second = (NamedMethodFilter) afterSecond.get("duplicateFilter");
        // Verify that the stored filter reflects the second call
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        assertEquals(Set.class, clazzField.get(second), "Class should be updated to Set.class");
        assertEquals("isEmpty", methodField.get(second), "Method name should be updated to 'isEmpty'");
        // Ensure the instance is actually replaced (not the same object)
        assertNotSame(first, second, "NamedMethodFilter instance should be replaced");
    }

    @Test
    void testNullFilterNameAccepted() throws Exception {
        builder.addNamedMethodFilter(null, Integer.class, "intValue");
        Map<String, MethodFilter> map = getMethodFiltersMap(builder);
        assertTrue(map.containsKey(null), "methodFilters must contain a null key");
        MethodFilter mf = map.get(null);
        assertNotNull(mf);
        assertTrue(mf instanceof NamedMethodFilter);
        NamedMethodFilter named = (NamedMethodFilter) mf;
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        assertEquals(Integer.class, clazzField.get(named));
    }

    @Test
    void testNullClassArgumentThrowsException() {
        assertThrows(NullPointerException.class,
                () -> builder.addNamedMethodFilter("nullClassFilter", null, "someMethod"),
                "Passing null as class should throw NullPointerException");
        // Verify map unchanged
        assertDoesNotThrow(() -> {
            Map<String, MethodFilter> map = getMethodFiltersMap(builder);
            assertFalse(map.containsKey("nullClassFilter"));
        });
    }

    @Test
    void testNullMethodNameThrowsException() {
        assertThrows(NullPointerException.class,
                () -> builder.addNamedMethodFilter("nullMethodFilter", Object.class, null),
                "Passing null as method name should throw NullPointerException");
        assertDoesNotThrow(() -> {
            Map<String, MethodFilter> map = getMethodFiltersMap(builder);
            assertFalse(map.containsKey("nullMethodFilter"));
        });
    }

    @Test
    void testMultipleFiltersPreserveInsertionOrder() throws Exception {
        builder.addNamedMethodFilter("first", String.class, "trim")
               .addNamedMethodFilter("second", List.class, "clear")
               .addNamedMethodFilter("third", Map.class, "size");
        Map<String, MethodFilter> map = getMethodFiltersMap(builder);
        assertEquals(3, map.size(), "Three filters should be present");
        // LinkedHashMap preserves insertion order – verify via keySet iterator
        Iterator<String> it = map.keySet().iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
    }

    @Test
    void testBuilderRemainsFluentAfterMultipleAdds() {
        WriteOptionsBuilder b = builder;
        for (int i = 0; i < 20; i++) {
            b = b.addNamedMethodFilter("filter" + i, String.class, "method" + i);
            assertSame(builder, b, "Fluent return should always be the original builder");
        }
        assertDoesNotThrow(() -> {
            Map<String, MethodFilter> map = getMethodFiltersMap(builder);
            assertEquals(20, map.size());
        });
    }
}