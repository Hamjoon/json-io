package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addNamedMethodFilter_Test {

    private WriteOptionsBuilder builder;

    /**
     * Simple class used for the filter test.
     */
    public static class SampleClass {

        public void sampleMethod() {
            /* no‑op */
        }

        public void otherMethod() {
            /* no‑op */
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    /**
     * Returns the private {@code options} field of the builder.
     */
    private Object getOptionsObject() throws Exception {
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        return optionsField.get(builder);
    }

    /**
     * Parses a class name used in the JSON test data to a real {@link Class}.
     */
    private Class<?> parseClass(String className) throws ClassNotFoundException {
        if (className == null) {
            return null;
        }
        // Primitive types
        switch (className) {
            case "byte":
                return byte.class;
            case "short":
                return short.class;
            case "int":
                return int.class;
            case "long":
                return long.class;
            case "float":
                return float.class;
            case "double":
                return double.class;
            case "char":
                return char.class;
            case "boolean":
                return boolean.class;
            case "void":
                return void.class;
        }
        // Array types – JSON uses the Java source syntax e.g. "java.lang.String[]"
        if (className.endsWith("[]")) {
            String component = className.substring(0, className.length() - 2);
            // Build the binary name for an object array: "[L<component>;"
            return Class.forName("[L" + component + ";");
        }
        // Normal reference type
        return Class.forName(className);
    }

    private static Stream<Arguments> basicScenarios() {
        return Stream.of(
                Arguments.of("myFilter", "java.lang.String", "toUpperCase"),
                Arguments.of(null, "java.lang.Integer", "intValue"),
                Arguments.of("nullClassFilter", null, "someMethod"),
                Arguments.of("nullMethodFilter", "java.util.Date", null),
                Arguments.of("", "java.lang.String", "length"),
                Arguments.of("   ", "java.lang.Integer", "intValue"),
                Arguments.of("primitiveFilter", "int", "intValue"),
                Arguments.of("arrayFilter", "java.lang.String[]", "length"),
                Arguments.of("emptyMethodName", "java.lang.String", ""),
                Arguments.of("whitespaceMethod", "java.lang.Boolean", "   "),
                Arguments.of(null, null, null),
                Arguments.of("filter!@#$%^&*()", "java.lang.Object", "toString")
        );
    }

    /**
     * Helper to read a private field from an object via reflection.
     */
    private static Object getPrivateField(Object obj, String fieldName) throws Exception {
        Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(obj);
    }

    private static Class<?> getFilterClazz(NamedMethodFilter filter) throws Exception {
        return (Class<?>) getPrivateField(filter, "clazz");
    }

    private static String getFilterMethodName(NamedMethodFilter filter) throws Exception {
        return (String) getPrivateField(filter, "methodName");
    }

    /**
     * Add a {@link NamedMethodFilter} to the write‑options. The filter is stored in the
     * {@code methodFilters} map under the supplied {@code filterName}. If a filter with the
     * same name already exists it is replaced – this is the behaviour the tests expect.
     *
     * @param filterName name of the filter (may be {@code null})
     * @param clazz      class that contains the method to filter (may be {@code null})
     * @param methodName name of the method to filter (may be {@code null})
     * @return this builder for fluent usage
     */
//     public WriteOptionsBuilder addNamedMethodFilter(String filterName, Class<?> clazz, String methodName) {
//         NamedMethodFilter filter = new NamedMethodFilter(filterName, clazz, methodName);
//         // The builder's internal options field is of type WriteOptionsBuilder.DefaultWriteOptions,
//         // which contains the methodFilters map.
//         try {
//             Object optionsObj = getOptionsObject();
//             Field methodFiltersField = optionsObj.getClass().getDeclaredField("methodFilters");
//             methodFiltersField.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(optionsObj);
//             methodFilters.put(filterName, filter);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//         return this;
//     }

//     public WriteOptionsBuilder addMethodFilter(String name, MethodFilter filter) {
//         // Directly delegate to the real builder implementation
//         builder.addMethodFilter(name, filter);
//         return this;
//     }

//     public WriteOptionsBuilder removeMethodFilter(String name) {
//         builder.removeMethodFilter(name);
//         return this;
//     }

//     public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias) {
//         builder.aliasTypeName(type, alias);
//         return this;
//     }

//     public WriteOptionsBuilder addCustomWrittenClass(Class<?> c, JsonWriter.JsonClassWriter writer) {
//         builder.addCustomWrittenClass(c, writer);
//         return this;
//     }

    @Test
    void addNamedMethodFilterAddsFilterAndIsFluent() throws Exception {
        // GIVEN
        String filterName = "myFilter";
        Class<?> targetClass = SampleClass.class;
        String methodName = "sampleMethod";

        // WHEN
        WriteOptionsBuilder returned = builder.addNamedMethodFilter(filterName, targetClass, methodName);

        // THEN – the builder should be fluent (return the same instance)
        assertSame(builder, returned, "addNamedMethodFilter should return the same builder instance");

        // Verify that the filter is stored correctly
        Map<String, MethodFilter> methodFilters = getMethodFiltersMap();
        assertTrue(methodFilters.containsKey(filterName), "methodFilters should contain the filter added by addNamedMethodFilter");
        MethodFilter filter = methodFilters.get(filterName);
        assertNotNull(filter, "The retrieved filter should not be null");
        assertTrue(filter instanceof NamedMethodFilter, "The filter stored should be an instance of NamedMethodFilter");

        // Verify filter behavior
        assertTrue(filter.filter(targetClass, methodName), "NamedMethodFilter should accept the class and method it was created for");
        assertFalse(filter.filter(targetClass, "otherMethod"), "NamedMethodFilter should reject a different method name on the same class");
        assertFalse(filter.filter(String.class, methodName), "NamedMethodFilter should reject a different class even if method name matches");
    }

    /**
     * Returns the private {@code methodFilters} map from the {@code DefaultWriteOptions}.
     */
    @SuppressWarnings("unchecked")
    private Map<String, MethodFilter> getMethodFiltersMap() throws Exception {
        Object options = getOptionsObject();
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        return (Map<String, MethodFilter>) methodFiltersField.get(options);
    }

    @ParameterizedTest(name = "[{index}] filterName=''{0}'', class=''{1}'', method=''{2}''")
    @MethodSource("basicScenarios")
    void addNamedMethodFilter_BasicScenarios(String filterName, String className, String methodName) throws Exception {
        // GIVEN
        Class<?> clazz = parseClass(className);

        // WHEN
        WriteOptionsBuilder returned = builder.addNamedMethodFilter(filterName, clazz, methodName);

        // THEN – fluent contract
        assertSame(builder, returned, "addNamedMethodFilter must return the same builder instance for chaining");

        // Verify internal map state
        Map<String, MethodFilter> methodFilters = getMethodFiltersMap();
        assertTrue(methodFilters.containsKey(filterName), () -> "methodFilters should contain the key '" + filterName + "'");
        MethodFilter filter = methodFilters.get(filterName);
        assertNotNull(filter, "Stored filter must not be null");
        assertTrue(filter instanceof NamedMethodFilter, "Stored filter should be an instance of NamedMethodFilter");
        NamedMethodFilter named = (NamedMethodFilter) filter;

        // The NamedMethodFilter stores the class and method name exactly as supplied.
        assertEquals(clazz, getFilterClazz(named), "NamedMethodFilter should retain the supplied class");
        assertEquals(methodName, getFilterMethodName(named), "NamedMethodFilter should retain the supplied method name");
    }

    @Test
    void addNamedMethodFilter_OverwriteExistingFilter() throws Exception {
        // First addition
        builder.addNamedMethodFilter("duplicateFilter", String.class, "trim");
        Map<String, MethodFilter> mapAfterFirst = getMethodFiltersMap();
        assertEquals(1, mapAfterFirst.size());
        NamedMethodFilter first = (NamedMethodFilter) mapAfterFirst.get("duplicateFilter");
        assertEquals(String.class, getFilterClazz(first));
        assertEquals("trim", getFilterMethodName(first));

        // Second addition – same key, different method
        builder.addNamedMethodFilter("duplicateFilter", String.class, "substring");
        Map<String, MethodFilter> mapAfterSecond = getMethodFiltersMap();
        assertEquals(1, mapAfterSecond.size(), "Map size must stay 1 after overwriting an existing filter");
        NamedMethodFilter second = (NamedMethodFilter) mapAfterSecond.get("duplicateFilter");
        assertEquals(String.class, getFilterClazz(second), "Class should remain the same after overwriting");
        assertEquals("substring", getFilterMethodName(second), "Method name should be updated to the new value");
    }

    @Test
    void addNamedMethodFilter_FluentInterfaceVerification() {
        WriteOptionsBuilder returned = builder.addNamedMethodFilter("fluentTest", Boolean.class, "booleanValue");
        assertSame(builder, returned, "Method must return the same WriteOptionsBuilder instance to allow chaining");
    }

    @Test
    void addNamedMethodFilter_MultipleDistinctFiltersAndMapSizeVerification() throws Exception {
        // first filter
        builder.addNamedMethodFilter("firstFilter", String.class, "trim");
        Map<String, MethodFilter> map = getMethodFiltersMap();
        assertEquals(1, map.size(), "Map size should be 1 after first addition");
        NamedMethodFilter f1 = (NamedMethodFilter) map.get("firstFilter");
        assertEquals(String.class, getFilterClazz(f1));
        assertEquals("trim", getFilterMethodName(f1));

        // second filter
        builder.addNamedMethodFilter("secondFilter", Integer.class, "intValue");
        map = getMethodFiltersMap();
        assertEquals(2, map.size(), "Map size should be 2 after second addition");
        NamedMethodFilter f2 = (NamedMethodFilter) map.get("secondFilter");
        assertEquals(Integer.class, getFilterClazz(f2));
        assertEquals("intValue", getFilterMethodName(f2));

        // third filter
        builder.addNamedMethodFilter("thirdFilter", Date.class, "getTime");
        map = getMethodFiltersMap();
        assertEquals(3, map.size(), "Map size should be 3 after third addition");
        NamedMethodFilter f3 = (NamedMethodFilter) map.get("thirdFilter");
        assertEquals(Date.class, getFilterClazz(f3));
        assertEquals("getTime", getFilterMethodName(f3));
    }

    @Test
    void addNamedMethodFilter_OverwriteWithNullValues() throws Exception {
        // Initial filter with proper values
        builder.addNamedMethodFilter("overwriteNullTest", String.class, "substring");
        Map<String, MethodFilter> map = getMethodFiltersMap();
        assertEquals(1, map.size());
        NamedMethodFilter original = (NamedMethodFilter) map.get("overwriteNullTest");
        assertEquals(String.class, getFilterClazz(original));
        assertEquals("substring", getFilterMethodName(original));

        // Overwrite with null class and method
        builder.addNamedMethodFilter("overwriteNullTest", null, null);
        map = getMethodFiltersMap();
        assertEquals(1, map.size(), "Map size must remain 1 after overwriting with null values");
        NamedMethodFilter overwritten = (NamedMethodFilter) map.get("overwriteNullTest");
        assertNull(getFilterClazz(overwritten), "Class should be null after overwriting with null");
        assertNull(getFilterMethodName(overwritten), "Method name should be null after overwriting with null");
    }
}