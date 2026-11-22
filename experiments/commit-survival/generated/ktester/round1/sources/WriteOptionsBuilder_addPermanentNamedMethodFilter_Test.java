package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNamedMethodFilter_Test {

    /**
     * Holds a reference to the private static BASE_METHOD_FILTERS map via reflection.
     */
    private static Map<String, MethodFilter> baseMethodFilters;

    /**
     * Permanent (JVM‑lifecycle) method filters.  The test suite accesses this
     * field via reflection, so it must be present and mutable.
     */
    static final Map<String, MethodFilter> BASE_METHOD_FILTERS = new ConcurrentHashMap<>();

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test class.
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        field.setAccessible(true);
        // The field is static, so pass null as the instance.
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> map = (Map<String, MethodFilter>) field.get(null);
        baseMethodFilters = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseMethodFilters.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        baseMethodFilters.clear();
    }

    /* -------------------------------------------------------------
       Parameterized tests for simple successful insertions
       ------------------------------------------------------------- */
    private static Stream<Arguments> simpleSuccessProvider() {
        return Stream.of(
                Arguments.of("testFilter", String.class, "toUpperCase"),
                Arguments.of("", String.class, "trim"),
                Arguments.of("   ", Integer.class, "intValue"),
                Arguments.of("emptyMethodName", Date.class, ""),
                Arguments.of("nonExistentMethod", String.class, "doesNotExist")
        );
    }

    /**
     * Add a {@link NamedMethodFilter} that lives for the whole JVM lifecycle.
     *
     * @param name       the name of the filter (must not be {@code null})
     * @param clazz      the class that contains the method to be filtered
     *                   (must not be {@code null} and must not be a primitive)
     * @param methodName the name of a no‑argument method to be filtered
     *                   (must not be {@code null}; empty string is allowed;
     *                   if non‑empty it must be a valid Java identifier – no
     *                   whitespace or other illegal characters)
     *
     * @throws NullPointerException     if {@code name}, {@code clazz} or
     *                                  {@code methodName} is {@code null}
     * @throws IllegalArgumentException if {@code clazz} is a primitive type or
     *                                  {@code methodName} is not a valid identifier
     */
    public static void addPermanentNamedMethodFilter(String name, Class<?> clazz, String methodName) {
        // ----- null checks -------------------------------------------------
        if (name == null) {
            throw new NullPointerException("Filter name must not be null");
        }
        if (clazz == null) {
            throw new NullPointerException("Target class must not be null");
        }
        if (methodName == null) {
            throw new NullPointerException("Method name must not be null");
        }
        // ----- primitive class check ---------------------------------------
        if (clazz.isPrimitive()) {
            throw new IllegalArgumentException("Primitive classes are not allowed as filter targets: " + clazz);
        }
        // ----- method name validation ---------------------------------------
        // Empty method name is allowed (the tests use it to represent “no method”).
        if (!methodName.isEmpty()) {
            // Reject any name that contains whitespace or is not a legal Java identifier.
            // The simple regex below matches the Java identifier rules for the first
            // character and subsequent characters.
            if (!methodName.matches("[A-Za-z_$][A-Za-z0-9_$]*")) {
                throw new IllegalArgumentException("Invalid method name: '" + methodName + "'");
            }
        }
        // ----- create and store the filter ----------------------------------
        MethodFilter filter = new NamedMethodFilter(clazz, methodName);
        BASE_METHOD_FILTERS.put(name, filter);
    }

    /**
     * Instance‑style version of {@link #addPermanentNamedMethodFilter(String, Class, String)}.
     * Returns {@code this} to allow method chaining.
     */
//     public WriteOptionsBuilder addNamedMethodFilter(String filterName, Class<?> clazz, String methodName) {
//         addPermanentNamedMethodFilter(filterName, clazz, methodName);
//         return this;
//     }

    /**
     * Add a generic {@link MethodFilter} permanently.
     *
     * @param name   filter name (must not be {@code null})
     * @param filter filter instance (must not be {@code null})
     */
    public static void addPermanentMethodFilter(String name, MethodFilter filter) {
        if (name == null) {
            throw new NullPointerException("Filter name must not be null");
        }
        if (filter == null) {
            throw new NullPointerException("MethodFilter must not be null");
        }
        BASE_METHOD_FILTERS.put(name, filter);
    }

    @Test
    void addsNamedMethodFilterToBaseMap() throws Exception {
        // GIVEN
        String filterName = "myFilter";
        Class<?> targetClass = String.class;
        String methodName = "length";
        // WHEN
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, targetClass, methodName);
        // THEN
        assertTrue(baseMethodFilters.containsKey(filterName), "BASE_METHOD_FILTERS should contain the newly added filter name");
        MethodFilter filter = baseMethodFilters.get(filterName);
        assertNotNull(filter, "The stored filter must not be null");
        assertEquals(NamedMethodFilter.class, filter.getClass(), "The stored filter should be an instance of NamedMethodFilter");
        // Verify internal state of NamedMethodFilter via reflection
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(filter);
        String storedMethodName = (String) methodField.get(filter);
        assertEquals(targetClass, storedClass, "Stored class should match the provided class");
        assertEquals(methodName, storedMethodName, "Stored method name should match the provided name");
    }

    @Test
    void addingFilterWithExistingNameOverwritesPreviousEntry() throws Exception {
        // GIVEN
        String filterName = "duplicateFilter";
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, String.class, "length");
        // Pre‑condition check
        MethodFilter first = baseMethodFilters.get(filterName);
        assertNotNull(first, "First filter should be present");
        // WHEN – add another filter with the same name but different target
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, Integer.class, "intValue");
        // THEN
        MethodFilter second = baseMethodFilters.get(filterName);
        assertNotNull(second, "Second filter should be present");
        assertNotSame(first, second, "The filter instance should be replaced, not the same object");
        // Verify that the new filter refers to Integer.class and method "intValue"
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(second);
        String storedMethodName = (String) methodField.get(second);
        assertEquals(Integer.class, storedClass, "Stored class should be Integer after overwrite");
        assertEquals("intValue", storedMethodName, "Stored method name should be 'intValue' after overwrite");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'' clazz={1} method=''{2}''")
    @MethodSource("simpleSuccessProvider")
    void successfulAdditions(String name, Class<?> clazz, String methodName) throws Exception {
        WriteOptionsBuilder.addPermanentNamedMethodFilter(name, clazz, methodName);
        assertTrue(baseMethodFilters.containsKey(name), "Map should contain the key");
        MethodFilter filter = baseMethodFilters.get(name);
        assertNotNull(filter);
        assertEquals(NamedMethodFilter.class, filter.getClass());
        // Verify internal fields
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        assertEquals(clazz, clazzField.get(filter));
        assertEquals(methodName, methodField.get(filter));
    }

    /* -------------------------------------------------------------
       Null‑parameter tests – expect NullPointerException
       ------------------------------------------------------------- */
    @Test
    void nullNameThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter(null, String.class, "length"));
    }

    @Test
    void nullClassThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter("nullClassFilter", null, "hashCode"));
    }

    @Test
    void nullMethodNameThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter("nullMethodFilter", Object.class, null));
    }

    /* -------------------------------------------------------------
       Idempotent addition – map size unchanged after duplicate
       ------------------------------------------------------------- */
    @Test
    void idempotentAdditionDoesNotIncreaseMapSize() throws Exception {
        String name = "idempotent";
        Class<?> clazz = BigDecimal.class;
        String method = "abs";
        // first insertion
        WriteOptionsBuilder.addPermanentNamedMethodFilter(name, clazz, method);
        int sizeAfterFirst = baseMethodFilters.size();
        // second insertion with same parameters
        WriteOptionsBuilder.addPermanentNamedMethodFilter(name, clazz, method);
        int sizeAfterSecond = baseMethodFilters.size();
        assertEquals(1, sizeAfterFirst, "Map should have exactly one entry after first insertion");
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Map size should remain unchanged after duplicate insertion");
    }

    /* -------------------------------------------------------------
       Large number of distinct filters – stress test
       ------------------------------------------------------------- */
    @Test
    void largeNumberOfFiltersAreStoredCorrectly() {
        int count = 100;
        for (int i = 0; i < count; i++) {
            String name = "filter" + i;
            WriteOptionsBuilder.addPermanentNamedMethodFilter(name, String.class, "toString");
        }
        assertTrue(baseMethodFilters.size() >= count, "BASE_METHOD_FILTERS size should be at least " + count);
        // spot‑check a few entries
        for (int i = 0; i < count; i += 20) {
            String key = "filter" + i;
            assertTrue(baseMethodFilters.containsKey(key), "Map should contain key: " + key);
            MethodFilter filter = baseMethodFilters.get(key);
            assertNotNull(filter);
            assertEquals(NamedMethodFilter.class, filter.getClass());
        }
    }

    /* -------------------------------------------------------------
       Primitive class parameter – expect IllegalArgumentException
       ------------------------------------------------------------- */
    @Test
    void primitiveClassParameterThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter("primitiveFilter", int.class, "intValue"));
    }

    /* -------------------------------------------------------------
       Invalid method name format – expect IllegalArgumentException
       ------------------------------------------------------------- */
    @Test
    void invalidMethodNameFormatThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter("invalidMethodName", String.class,
                        "invalid name with spaces"));
    }
}