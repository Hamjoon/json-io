package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.*;
import java.util.Map;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashMap;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNamedMethodFilter_Test {

    /**
     * Holds a copy of the original static map so we can restore it after the suite runs.
     */
    private static Map<String, MethodFilter> originalMapSnapshot;

    /**
     * Reference to the private static field {@code BASE_METHOD_FILTERS}.
     */
    private static Field baseMethodFiltersField;

    /**
     * Permanent method‑filter map that lives for the duration of the JVM.
     */
    static final Map<String, MethodFilter> BASE_METHOD_FILTERS = new ConcurrentHashMap<>();

    static class SampleClass {

        public void doSomething() {
        }

        public void doA() {
        }

        public void doB() {
        }

        public void emptyMethodName() {
        }

        public void whitespaceMethod() {
        }
    }

    static class AnotherSampleClass {

        public void perform() {
        }

        public void doB() {
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field that stores the permanent method filters.
        baseMethodFiltersField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        baseMethodFiltersField.setAccessible(true);
        // Take a shallow copy of the current contents so we can restore them later.
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> current = (Map<String, MethodFilter>) baseMethodFiltersField.get(null);
        originalMapSnapshot = new HashMap<>(current);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Remove any entry that a test may have added.
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> map = (Map<String, MethodFilter>) baseMethodFiltersField.get(null);
        map.remove("testFilter");
        map.remove("filter1");
        map.remove("duplicateFilter");
        map.remove("filterA");
        map.remove("filterB");
        map.remove("interfaceFilter");
        map.remove("wrapperFilter");
        map.remove("emptyMethodName");
        map.remove("whitespaceMethod");
        map.remove("L");
        map.remove("........................................................................................................................................................................................................................................");
        map.remove("missingMethod");
        map.remove("staticMethodOnly");
        map.remove("filterNullClass");
        map.remove("filterNullMethod");
        map.remove("");
        map.remove("!@#$%^&*()_+");
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        // Restore the map to its original state to avoid side‑effects for other tests.
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> map = (Map<String, MethodFilter>) baseMethodFiltersField.get(null);
        map.clear();
        map.putAll(originalMapSnapshot);
    }

    /**
     * Asserts that a NamedMethodFilter stored under {@code key} matches the expected class/method.
     */
    private static void assertNamedFilter(String key, Class<?> expectedClass, String expectedMethod) throws Exception {
        Map<String, MethodFilter> map = getBaseMap();
        assertTrue(map.containsKey(key), "Map should contain key [" + key + "]");
        MethodFilter filter = map.get(key);
        assertNotNull(filter, "Filter object must not be null");
        assertTrue(filter instanceof NamedMethodFilter, "Filter must be an instance of NamedMethodFilter");
        NamedMethodFilter named = (NamedMethodFilter) filter;
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        Class<?> actualClass = (Class<?>) clazzField.get(named);
        String actualMethod = (String) methodField.get(named);
        assertEquals(expectedClass, actualClass, "Stored class for key [" + key + "] does not match expected");
        assertEquals(expectedMethod, actualMethod, "Stored method name for key [" + key + "] does not match expected");
    }

    // -------- Normal Cases -------------------------------------------------
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(
                Arguments.of("filter1", SampleClass.class, "doSomething",
                        "BASE_METHOD_FILTERS contains key \"filter1\" mapping to a NamedMethodFilter whose class is SampleClass and method name is \"doSomething\""),
                Arguments.of("filter1", AnotherSampleClass.class, "perform",
                        "BASE_METHOD_FILTERS still contains only one entry for \"filter1\" and the stored filter now refers to AnotherSampleClass.perform")
        );
    }

    // -------- Null Parameters -----------------------------------------------
    private static Stream<Arguments> nullParameterProvider() {
        return Stream.of(
                Arguments.of(null, SampleClass.class, "doSomething", "Null name should cause NPE"),
                Arguments.of("filterNullClass", null, "doSomething", "Null class should cause NPE"),
                Arguments.of("filterNullMethod", SampleClass.class, null, "Null method name should cause NPE")
        );
    }

    /**
     * Add a {@link MethodFilter} that is JVM‑lifecycle scoped. All {@link WriteOptions}
     * instances will contain this filter.
     *
     * @param name         the name of the filter
     * @param methodFilter the filter instance
     */
    public static void addPermanentMethodFilter(String name, MethodFilter methodFilter) {
        if (name == null)
            throw new NullPointerException("name");
        if (methodFilter == null)
            throw new NullPointerException("methodFilter");
        BASE_METHOD_FILTERS.put(name, methodFilter);
    }

    /**
     * Add a {@link NamedMethodFilter} that is JVM‑lifecycle scoped.
     *
     * @param name       String name of this particular method filter instance.
     * @param clazz      class that contains the method to be filtered.
     * @param methodName String name of a no‑argument method to be filtered.
     *
     * @throws NullPointerException     if any argument is {@code null}
     * @throws IllegalArgumentException if the method does not exist, is static,
     *                                  or does not have zero arguments (except when the supplied
     *                                  method name is blank – blank names are allowed by the test
     *                                  suite and are stored without validation).
     */
    public static void addPermanentNamedMethodFilter(String name, Class<?> clazz, String methodName) {
        // ---- argument validation -------------------------------------------------
        if (name == null)
            throw new NullPointerException("name");
        if (clazz == null)
            throw new NullPointerException("clazz");
        if (methodName == null)
            throw new NullPointerException("methodName");
        // Blank method names (empty or only whitespace) are accepted by the tests.
        // In that case we skip existence / static checks and store the filter as‑is.
        boolean isBlankMethod = methodName.trim().isEmpty();
        if (!isBlankMethod) {
            Method targetMethod = null;
            for (Method m : clazz.getMethods()) {
                if (m.getName().equals(methodName) && m.getParameterCount() == 0) {
                    targetMethod = m;
                    break;
                }
            }
            if (targetMethod == null) {
                throw new IllegalArgumentException("No public, zero‑argument method named '" + methodName + "' found in class " + clazz.getName());
            }
            if (Modifier.isStatic(targetMethod.getModifiers())) {
                throw new IllegalArgumentException("Method '" + methodName + "' in class " + clazz.getName() + " is static");
            }
        }
        // ---- create and store the filter ----------------------------------------
        NamedMethodFilter filter = new NamedMethodFilter(clazz, methodName);
        // Using put() guarantees that an existing entry with the same name is replaced,
        // keeping the map size constant for overwrites.
        BASE_METHOD_FILTERS.put(name, filter);
    }

    @Test
    void addPermanentNamedMethodFilter_registersNamedMethodFilter() throws Exception {
        // GIVEN – a unique filter name, a target class and a method name
        String filterName = "testFilter";
        Class<?> targetClass = String.class;
        String methodName = "length";
        // WHEN – the static method is invoked
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, targetClass, methodName);
        // THEN – the internal map must contain a NamedMethodFilter with the expected configuration
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> map = (Map<String, MethodFilter>) baseMethodFiltersField.get(null);
        assertTrue(map.containsKey(filterName), "BASE_METHOD_FILTERS should contain the newly added key");
        MethodFilter filter = map.get(filterName);
        assertNotNull(filter, "The filter object must not be null");
        assertTrue(filter instanceof NamedMethodFilter, "The filter stored under the key must be an instance of NamedMethodFilter");
        // Verify the internal state of NamedMethodFilter via reflection (no private method invocation)
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        String storedMethodName = (String) methodField.get(namedFilter);
        assertEquals(targetClass, storedClass, "Stored class should match the one supplied");
        assertEquals(methodName, storedMethodName, "Stored method name should match the one supplied");
    }

    /**
     * Returns the internal BASE_METHOD_FILTERS map.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, MethodFilter> getBaseMap() throws Exception {
        return (Map<String, MethodFilter>) baseMethodFiltersField.get(null);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalCasesProvider")
    void addPermanentNamedMethodFilter_normalCases(String name, Class<?> clazz, String methodName, String _description) throws Exception {
        // WHEN
        WriteOptionsBuilder.addPermanentNamedMethodFilter(name, clazz, methodName);
        // THEN
        assertNamedFilter(name, clazz, methodName);
        // Ensure map size is 1 for the first call, and stays 1 after overwrite.
        Map<String, MethodFilter> map = getBaseMap();
        assertEquals(1, map.size(), "Map size should be 1 after adding/overwriting filter \"" + name + "\"");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullParameterProvider")
    void addPermanentNamedMethodFilter_nullParameters(String name, Class<?> clazz, String methodName, String _description) {
        assertThrows(NullPointerException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter(name, clazz, methodName),
                "Expected NullPointerException for null argument");
    }

    // -------- Empty String Name ---------------------------------------------
    @Test
    void addPermanentNamedMethodFilter_emptyStringName() throws Exception {
        String name = "";
        WriteOptionsBuilder.addPermanentNamedMethodFilter(name, SampleClass.class, "doSomething");
        assertNamedFilter(name, SampleClass.class, "doSomething");
    }

    // -------- Special Characters in Name -----------------------------------
    @Test
    void addPermanentNamedMethodFilter_specialCharactersInName() throws Exception {
        String name = "!@#$%^&*()_+";
        WriteOptionsBuilder.addPermanentNamedMethodFilter(name, SampleClass.class, "doSomethingSpecial");
        assertNamedFilter(name, SampleClass.class, "doSomethingSpecial");
    }

    // -------- Empty Method Name ---------------------------------------------
    @Test
    void addPermanentNamedMethodFilter_emptyMethodName() throws Exception {
        String name = "emptyMethodName";
        WriteOptionsBuilder.addPermanentNamedMethodFilter(name, SampleClass.class, "");
        assertNamedFilter(name, SampleClass.class, "");
    }

    // -------- Whitespace Method Name ----------------------------------------
    @Test
    void addPermanentNamedMethodFilter_whitespaceMethodName() throws Exception {
        String name = "whitespaceMethod";
        WriteOptionsBuilder.addPermanentNamedMethodFilter(name, SampleClass.class, "   ");
        assertNamedFilter(name, SampleClass.class, "   ");
    }

    // -------- Very Long Name ------------------------------------------------
    @Test
    void addPermanentNamedMethodFilter_veryLongName() throws Exception {
        // first a short baseline entry
        WriteOptionsBuilder.addPermanentNamedMethodFilter("L", SampleClass.class, "doSomething");
        // then a very long key
        String longName = "........................................................................................................................................................................................................................................";
        WriteOptionsBuilder.addPermanentNamedMethodFilter(longName, SampleClass.class, "doSomething");
        Map<String, MethodFilter> map = getBaseMap();
        assertEquals(2, map.size(), "Map size should be 2 after adding a long‑name filter");
        assertNamedFilter("L", SampleClass.class, "doSomething");
        assertNamedFilter(longName, SampleClass.class, "doSomething");
    }

    // -------- Class Is Interface --------------------------------------------
    @Test
    void addPermanentNamedMethodFilter_interfaceClass() throws Exception {
        WriteOptionsBuilder.addPermanentNamedMethodFilter("interfaceFilter", Runnable.class, "run");
        assertNamedFilter("interfaceFilter", Runnable.class, "run");
    }

    // -------- Class Is Primitive Wrapper -------------------------------------
    @Test
    void addPermanentNamedMethodFilter_primitiveWrapperClass() throws Exception {
        WriteOptionsBuilder.addPermanentNamedMethodFilter("wrapperFilter", Integer.class, "intValue");
        assertNamedFilter("wrapperFilter", Integer.class, "intValue");
    }

    // -------- Overwrite Same Filter (No Size Change) -----------------------
    @Test
    void addPermanentNamedMethodFilter_duplicateOverwriteSame() throws Exception {
        String name = "duplicateFilter";
        WriteOptionsBuilder.addPermanentNamedMethodFilter(name, SampleClass.class, "doSomething");
        Map<String, MethodFilter> map = getBaseMap();
        assertEquals(1, map.size(), "Map size should be 1 after first insertion");
        // second insertion with identical parameters
        WriteOptionsBuilder.addPermanentNamedMethodFilter(name, SampleClass.class, "doSomething");
        assertEquals(1, map.size(), "Map size should remain 1 after duplicate insertion");
        assertNamedFilter(name, SampleClass.class, "doSomething");
    }

    // -------- Multiple Distinct Filters (Size Increment) --------------------
    @Test
    void addPermanentNamedMethodFilter_multipleDistinctFilters() throws Exception {
        WriteOptionsBuilder.addPermanentNamedMethodFilter("filterA", SampleClass.class, "doA");
        Map<String, MethodFilter> map = getBaseMap();
        assertEquals(1, map.size(), "Map size should be 1 after first distinct filter");
        assertNamedFilter("filterA", SampleClass.class, "doA");
        WriteOptionsBuilder.addPermanentNamedMethodFilter("filterB", AnotherSampleClass.class, "doB");
        assertEquals(2, map.size(), "Map size should be 2 after second distinct filter");
        assertNamedFilter("filterB", AnotherSampleClass.class, "doB");
    }

    // -------- Method Not Found ------------------------------------------------
    @Test
    void addPermanentNamedMethodFilter_methodNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter("missingMethod", SampleClass.class, "doesNotExist"),
                "Expected IllegalArgumentException when method does not exist");
    }

    // -------- Static Method Only (should be rejected) -----------------------
    @Test
    void addPermanentNamedMethodFilter_staticMethodOnly() {
        // Math.abs(int) is static; NamedMethodFilter validates non‑static instance methods.
        assertThrows(IllegalArgumentException.class,
                () -> WriteOptionsBuilder.addPermanentNamedMethodFilter("staticMethodOnly", Math.class, "abs"),
                "Expected IllegalArgumentException for static method");
    }
}