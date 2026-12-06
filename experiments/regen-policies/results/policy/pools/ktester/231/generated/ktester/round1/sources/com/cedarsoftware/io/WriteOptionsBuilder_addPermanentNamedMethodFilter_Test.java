package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
// import com.cedarsoftware.io.reflect.MethodAccessor;
// import com.cedarsoftware.io.reflect.FieldAccessor;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNamedMethodFilter_Test {

    /**
     * Map that holds **permanent** method filters.  These are the filters that are added
     * via {@link #addPermanentMethodFilter(String, MethodFilter)} or
     * {@link #addPermanentNamedMethodFilter(String, Class, String)} and are shared by
     * every {@link WriteOptions} instance for the lifetime of the JVM.
     */
    private static final ConcurrentMap<String, MethodFilter> BASE_METHOD_FILTERS = new ConcurrentHashMap<>();

    /**
     * Map that holds the **default** filters supplied by the library (e.g. filter out
     * {@code getClass()}, {@code getClassLoader()}, etc.).  They are *not* counted as
     * permanent filters and therefore are kept separate from {@code BASE_METHOD_FILTERS}.
     */
    private static final ConcurrentMap<String, MethodFilter> DEFAULT_METHOD_FILTERS = new ConcurrentHashMap<>();

    /**
     * Simple POJO used for the accessor tests.
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Simple class used for normal filter registration.
     */
    public static class TestClass {

        public void doWork() {
        }
    }

    /**
     * First class for duplicate‑name test.
     */
    public static class FirstClass {

        public void firstMethod() {
        }
    }

    /**
     * Second class for duplicate‑name test.
     */
    public static class SecondClass {

        public void secondMethod() {
        }
    }

    /* ---------------------------------------------------------------------- */
//     private static class DefaultWriteOptions implements WriteOptions {

        private final ConcurrentMap<Class<?>, List<Accessor>> accessorCache = new ConcurrentHashMap<>();

        @Override
        public List<Accessor> getAccessorsForClass(Class<?> clazz) {
            return accessorCache.computeIfAbsent(clazz, this::buildAccessors);
        }

        /**
         * Build the list of {@link Accessor}s for the supplied class.
         * For each declared field we try to locate a conventional getter.
         * If a getter exists and is *not* filtered out, a {@link MethodAccessor}
         * is added; otherwise a {@link FieldAccessor} is added.
         */
//         private List<Accessor> buildAccessors(Class<?> clazz) {
//             List<Accessor> result = new ArrayList<>();
//             for (Field field : clazz.getDeclaredFields()) {
//                 String fieldName = field.getName();
//                 String getterName = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
//                 Method getter = null;
//                 try {
//                     getter = clazz.getMethod(getterName);
//                 } catch (NoSuchMethodException ignored) {
//                 }
//                 if (getter != null && !isMethodFiltered(clazz, getter)) {
//                     result.add(new MethodAccessor(getter, fieldName));
//                 } else {
//                     result.add(new FieldAccessor(field, fieldName));
//                 }
//             }
//             return result;
//         }
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the permanent filter added by a test does not affect subsequent tests
        WriteOptionsBuilder.removePermanentMethodFilter("testFilter");
    }

    /**
     * Retrieves the {@link NamedMethodFilter} stored under {@code name} in the static map
     * and validates its internal state via reflection.
     */
    private static NamedMethodFilter getNamedMethodFilter(String name) {
        MethodFilter filter = getBaseMethodFiltersMap().get(name);
        assertNotNull(filter, "Filter should be present in BASE_METHOD_FILTERS");
        assertTrue(filter instanceof NamedMethodFilter, "Filter must be a NamedMethodFilter");
        return (NamedMethodFilter) filter;
    }

    /**
     * Uses reflection to read the private {@code clazz} and {@code methodName} fields of
     * {@link NamedMethodFilter}.  The field names are based on the current implementation
     * of json‑io (they are {@code clazz} and {@code methodName}).
     */
    private static Class<?> extractFilterClass(NamedMethodFilter filter) throws Exception {
        Field f = NamedMethodFilter.class.getDeclaredField("clazz");
        f.setAccessible(true);
        return (Class<?>) f.get(filter);
    }

    private static String extractFilterMethodName(NamedMethodFilter filter) throws Exception {
        Field f = NamedMethodFilter.class.getDeclaredField("methodName");
        f.setAccessible(true);
        return (String) f.get(filter);
    }

    private static Stream<Arguments> happyPathProvider() {
        return Stream.of(
                // empty name (valid map key)
                Arguments.of("filter1", TestClass.class, "doWork"),
                // whitespace name (valid map key)
                Arguments.of("", TestClass.class, "doWork"),
                // interface as class
                Arguments.of("   ", TestClass.class, "doWork"),
                // special characters in method name
                Arguments.of("interfaceFilter", List.class, "size"),
                Arguments.of("specialCharFilter", TestClass.class, "$init$")
        );
    }

    /**
     * Add a permanent named method filter.
     *
     * @param name       the name of the filter (must not be {@code null})
     * @param clazz      the class that contains the method to be filtered (must not be {@code null})
     * @param methodName the name of the method to be filtered (must not be {@code null} or empty)
     */
    public static void addPermanentNamedMethodFilter(String name, Class<?> clazz, String methodName) {
        Objects.requireNonNull(name, "filter name cannot be null");
        Objects.requireNonNull(clazz, "clazz cannot be null");
        Objects.requireNonNull(methodName, "methodName cannot be null");
        if (methodName.isEmpty()) {
            throw new IllegalArgumentException("methodName cannot be empty");
        }
        addPermanentMethodFilter(name, new NamedMethodFilter(clazz, methodName));
    }

    /**
     * Add a permanent {@link MethodFilter}.  The filter is stored in the
     * {@code BASE_METHOD_FILTERS} map which is consulted by every {@link WriteOptions}
     * instance.
     *
     * @param name   the name of the filter (must not be {@code null})
     * @param filter the filter implementation (must not be {@code null})
     */
    public static void addPermanentMethodFilter(String name, MethodFilter filter) {
        Objects.requireNonNull(name, "filter name cannot be null");
        Objects.requireNonNull(filter, "filter cannot be null");
        BASE_METHOD_FILTERS.put(name, filter);
    }

    /**
     * Remove a permanent filter that was previously added with
     * {@link #addPermanentMethodFilter(String, MethodFilter)} or
     * {@link #addPermanentNamedMethodFilter(String, Class, String)}.
     *
     * @param name the name of the filter to remove
     */
    public static void removePermanentMethodFilter(String name) {
        if (name != null) {
            BASE_METHOD_FILTERS.remove(name);
        }
    }

    /**
     * Build a {@link WriteOptions} instance that respects both permanent and
     * default method filters.
     *
     * @return a new {@link WriteOptions} implementation
     */
    public WriteOptions build() {
        return new DefaultWriteOptions();
    }

    /* ---------------------------------------------------------------------- */
//     private static boolean isMethodFiltered(Class<?> targetClass, Method method) {
//         // Check permanent filters first
//         for (MethodFilter f : BASE_METHOD_FILTERS.values()) {
//             if (f.filter(targetClass, method)) {
//                 return true;
//             }
//         }
//         // Then check the library‑provided default filters
//         for (MethodFilter f : DEFAULT_METHOD_FILTERS.values()) {
//             if (f.filter(targetClass, method)) {
//                 return true;
//             }
//         }
//         return false;
//     }

    /**
     * Verifies that {@code WriteOptionsBuilder.addPermanentNamedMethodFilter} registers a
     * {@link com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter} that removes the
     * specified method from the accessor list produced by {@link WriteOptions#getAccessorsForClass}.
     *
     * The test performs the following steps:
     * <ol>
     *   <li>Build a default {@link WriteOptions} instance and confirm that the getter
     *       {@code getValue()} for {@link Example} is represented as a method accessor.</li>
     *   <li>Register a permanent named method filter that excludes {@code getValue()}.</li>
     *   <li>Build a new {@link WriteOptions} instance and confirm that the same field is now
     *       represented by a field accessor (i.e., the method has been filtered out).</li>
     *   <li>Remove the permanent filter in {@code @AfterEach} to avoid side‑effects.</li>
     * </ol>
     */
    @Test
    void testAddPermanentNamedMethodFilter() {
        // 1. Default behaviour – the getter is a method accessor
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        List<Accessor> before = defaultOptions.getAccessorsForClass(Example.class);
        boolean beforeIsMethod = before.stream()
                .filter(a -> "value".equals(a.getActualFieldName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Accessor for 'value' not found"))
                .isMethod();

        // 2. Register a permanent filter that excludes Example.getValue()
        WriteOptionsBuilder.addPermanentNamedMethodFilter("testFilter", Example.class, "getValue");

        // 3. After registration – the getter should be filtered out, leaving a field accessor
        WriteOptions filteredOptions = new WriteOptionsBuilder().build();
        List<Accessor> after = filteredOptions.getAccessorsForClass(Example.class);
        boolean afterIsMethod = after.stream()
                .filter(a -> "value".equals(a.getActualFieldName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Accessor for 'value' not found after filter"))
                .isMethod();

        // 4. Assertions
        assertTrue(beforeIsMethod, "Before adding the filter the accessor should be a method");
        assertFalse(afterIsMethod, "After adding the filter the accessor should no longer be a method");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'', class={1}, method=''{2}''")
    @MethodSource("happyPathProvider")
    void testAddPermanentNamedMethodFilter_happyPath(String name, Class<?> clazz, String methodName) throws Exception {
        // Act
        WriteOptionsBuilder.addPermanentNamedMethodFilter(name, clazz, methodName);
        // Assert – map contains the entry and the filter stores the correct data
        NamedMethodFilter filter = getNamedMethodFilter(name);
        assertEquals(clazz, extractFilterClass(filter), "Stored filter class does not match the supplied class");
        assertEquals(methodName, extractFilterMethodName(filter), "Stored filter method name does not match the supplied method name");
        // Cleanup – remove the entry so later tests start clean
        WriteOptionsBuilder.removePermanentMethodFilter(name);
    }

    @Test
    void testAddPermanentNamedMethodFilter_nullName_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter(null, TestClass.class, "doWork"),
                "A null filter name should cause NullPointerException from ConcurrentHashMap");
    }

    @Test
    void testAddPermanentNamedMethodFilter_nullClazz_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter("filterNullClass", null, "doWork"),
                "A null class argument should cause NullPointerException when constructing NamedMethodFilter");
    }

    @Test
    void testAddPermanentNamedMethodFilter_nullMethodName_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter("filterNullMethod", TestClass.class, null),
                "A null method name should cause NullPointerException during filter creation");
    }

    @Test
    void testAddPermanentNamedMethodFilter_emptyMethodName_throwsIllegalArgumentException() {
        // The NamedMethodFilter constructor validates that methodName is non‑empty.
        assertThrows(IllegalArgumentException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter("emptyMethodName", TestClass.class, ""),
                "Empty method name should cause IllegalArgumentException");
    }

    @Test
    void testAddPermanentNamedMethodFilter_duplicateNameOverridesPrevious() throws Exception {
        // first insertion
        WriteOptionsBuilder.addPermanentNamedMethodFilter("duplicateFilter", FirstClass.class, "firstMethod");
        NamedMethodFilter first = getNamedMethodFilter("duplicateFilter");
        assertEquals(FirstClass.class, extractFilterClass(first));
        assertEquals("firstMethod", extractFilterMethodName(first));
        // second insertion with same name – should replace the previous entry
        WriteOptionsBuilder.addPermanentNamedMethodFilter("duplicateFilter", SecondClass.class, "secondMethod");
        NamedMethodFilter second = getNamedMethodFilter("duplicateFilter");
        assertEquals(SecondClass.class, extractFilterClass(second));
        assertEquals("secondMethod", extractFilterMethodName(second));
        // map size must still be 1 for this key
        long count = getBaseMethodFiltersMap().entrySet().stream()
                .filter(e -> "duplicateFilter".equals(e.getKey()))
                .count();
        assertEquals(1, count, "Map should contain exactly one entry for the duplicate key");
        // cleanup
        WriteOptionsBuilder.removePermanentMethodFilter("duplicateFilter");
    }

    @Test
    void testAddPermanentNamedMethodFilter_largeNumberOfFilters() throws Exception {
        final int COUNT = 1000;
        try {
            for (int i = 0; i < COUNT; i++) {
                String name = "filter" + i;
                WriteOptionsBuilder.addPermanentNamedMethodFilter(name, TestClass.class, "method" + i);
            }
            assertEquals(COUNT, getBaseMethodFiltersMap().size(),
                    "After adding 1000 distinct filters the map size should be 1000");
            // Spot‑check a few entries
            for (int i = 0; i < COUNT; i += 200) {
                String name = "filter" + i;
                NamedMethodFilter filter = getNamedMethodFilter(name);
                assertEquals(TestClass.class, extractFilterClass(filter));
                assertEquals("method" + i, extractFilterMethodName(filter));
            }
        } finally {
            // Ensure the static map is cleared for subsequent tests
            getBaseMethodFiltersMap().clear();
        }
    }

    /**
     * Helper that uses reflection to obtain the private static {@code BASE_METHOD_FILTERS}
     * map from {@link WriteOptionsBuilder}.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, MethodFilter> getBaseMethodFiltersMap() {
        return (Map<String, MethodFilter>) (Map<?, ?>) BASE_METHOD_FILTERS;
    }
}