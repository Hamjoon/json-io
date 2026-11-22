package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import java.util.List;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.util.LinkedHashMap;
import java.util.Collections;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addNamedMethodFilter_Test {

    /**
     * The options instance that will be returned from {@link #build()}.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Default implementation of {@link WriteOptions}.  It only stores the
     * method‑filter map required by the tests and delegates accessor lookup
     * to the library's {@code AccessorFactory}.
     */
//     public static class DefaultWriteOptions implements WriteOptions {

        /**
         * Map of filter name → {@link MethodFilter}.
         */
        private final Map<String, MethodFilter> methodFilters = new LinkedHashMap<>();

        /**
         * Returns an **unmodifiable** view of the filter map (used by tests).
         */
        public Map<String, MethodFilter> getMethodFilters() {
            return Collections.unmodifiableMap(methodFilters);
        }

//         @Override
//         public List<Accessor> getAccessorsForClass(Class<?> clazz) {
//             // Delegate to the library's accessor discovery mechanism.
//             // The library already provides a static helper for this.
//             return AccessorFactory.getAccessorsForClass(clazz);
//         }

        /**
         * The library expects a method that returns the map of filters.
         */
//         @Override
//         public Map<String, MethodFilter> getMethodFiltersMap() {
//             return methodFilters;
//         }
    }

    /**
     * Simple POJO used for accessor testing
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    static class SampleClass {

        public void doSomething() {
        }
    }

    static class OtherClass {

        public void doSomething() {
        }
    }

    static class FirstClass {

        public void firstMethod() {
        }
    }

    static class SecondClass {

        public void secondMethod() {
        }
    }

    static class CaseClass {

        public void DoSomething() {
        }
    }

    static class BaseClass {

        public void baseMethod() {
        }
    }

    static class SubClass extends BaseClass {
    }

    /**
     * Helper to locate the accessor that represents the logical property {@code value}
     * (the underlying field name is {@code value} regardless of whether it was created
     * from a method or a field).
     */
    private Accessor findValueAccessor(List<Accessor> accessors) {
        return accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElse(null);
    }

    /**
     * Adds a {@link NamedMethodFilter} identified by {@code filterName}.
     *
     * @param filterName name of the filter – must not be {@code null}
     * @param clazz      class that contains the method to be filtered – must not be {@code null}
     * @param methodName name of the method to be filtered – must not be {@code null}
     * @return this builder for chaining
     *
     * @throws NullPointerException if any argument is {@code null}
     */
//     public WriteOptionsBuilder addNamedMethodFilter(String filterName, Class<?> clazz, String methodName) {
//         if (filterName == null)
//             throw new NullPointerException("filterName is null");
//         if (clazz == null)
//             throw new NullPointerException("clazz is null");
//         if (methodName == null)
//             throw new NullPointerException("methodName is null");
//         // Create the filter and store it, overwriting any previous entry with the same name.
//         NamedMethodFilter filter = new NamedMethodFilter(clazz, methodName);
//         options.methodFilters.put(filterName, filter);
//         return this;
//     }

    /**
     * Adds a generic {@link MethodFilter} under the supplied name.
     *
     * @param filterName   name of the filter – must not be {@code null}
     * @param methodFilter filter implementation – must not be {@code null}
     * @return this builder for chaining
     *
     * @throws NullPointerException if any argument is {@code null}
     */
//     public WriteOptionsBuilder addMethodFilter(String filterName, MethodFilter methodFilter) {
//         if (filterName == null)
//             throw new NullPointerException("filterName is null");
//         if (methodFilter == null)
//             throw new NullPointerException("methodFilter is null");
//         options.methodFilters.put(filterName, methodFilter);
//         return this;
//     }

    /**
     * Removes a previously‑registered filter.
     *
     * @param filterName name of the filter to remove – must not be {@code null}
     * @return this builder for chaining
     *
     * @throws NullPointerException if {@code filterName} is {@code null}
     */
//     public WriteOptionsBuilder removeMethodFilter(String filterName) {
//         if (filterName == null)
//             throw new NullPointerException("filterName is null");
//         options.methodFilters.remove(filterName);
//         return this;
//     }

    /**
     * Alias handling – not needed for the current tests, but kept for API compatibility.
     */
//     public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias) {
//         // No‑op for the purposes of the tests.
//         return this;
//     }

    /**
     * Custom writer registration – no‑op placeholder.
     */
//     public WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter writer) {
//         // No‑op for the purposes of the tests.
//         return this;
//     }

    /**
     * Returns the built {@link WriteOptions} instance.
     */
    public WriteOptions build() {
        return options;
    }

    /**
     * Verify that {@link WriteOptionsBuilder#addNamedMethodFilter(String, Class, String)}
     * registers a {@code NamedMethodFilter} that prevents the specified method from being
     * used as an accessor.  By default the getter {@code getValue} is used (method accessor);
     * after adding the filter the field accessor should be used instead.
     */
    @Test
    void testAddNamedMethodFilterFiltersMethod() {
        // Pre‑condition: without any filter the accessor for "value" is a method accessor
        WriteOptions defaultOpts = new WriteOptionsBuilder().build();
        List<Accessor> defaultAccessors = defaultOpts.getAccessorsForClass(Example.class);
        Accessor defaultAccessor = findValueAccessor(defaultAccessors);
        assertNotNull(defaultAccessor, "Accessor for 'value' should exist");
        assertTrue(defaultAccessor.isMethod(), "Without a filter the accessor for 'value' should be a method accessor");
        // Apply the named method filter
        WriteOptions filteredOpts = new WriteOptionsBuilder().addNamedMethodFilter("filterGetValue", Example.class, "getValue").build();
        List<Accessor> filteredAccessors = filteredOpts.getAccessorsForClass(Example.class);
        Accessor filteredAccessor = findValueAccessor(filteredAccessors);
        assertNotNull(filteredAccessor, "Accessor for 'value' should still exist after filtering");
        assertFalse(filteredAccessor.isMethod(), "After adding NamedMethodFilter the accessor for 'value' should be a field accessor");
    }

    /**
     * Retrieves the internal {@code methodFilters} map from a {@link WriteOptions}
     * instance (which is actually {@code WriteOptionsBuilder.DefaultWriteOptions}).
     */
    @SuppressWarnings("unchecked")
    private static Map<String, MethodFilter> getMethodFilters(WriteOptions options) throws Exception {
        Field f = options.getClass().getDeclaredField("methodFilters");
        f.setAccessible(true);
        return (Map<String, MethodFilter>) f.get(options);
    }

    @Test
    @DisplayName("Basic functionality – filter is registered, builder is returned, and filter matches only the given class/method")
    void testBasicFunctionality() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // verify chaining
        WriteOptionsBuilder returned = builder.addNamedMethodFilter("testFilter", SampleClass.class, "doSomething");
        assertSame(builder, returned, "addNamedMethodFilter should return the same builder for chaining");
        WriteOptions opts = builder.build();
        Map<String, MethodFilter> map = getMethodFilters(opts);
        assertEquals(1, map.size(), "Exactly one filter should be registered");
        assertTrue(map.containsKey("testFilter"), "Filter name should be present in the map");
        MethodFilter filter = map.get("testFilter");
        assertTrue(filter.filter(SampleClass.class, "doSomething"), "Filter must match the specified class and method");
        assertFalse(filter.filter(SampleClass.class, "other"), "Filter must not match a different method name");
        assertFalse(filter.filter(OtherClass.class, "doSomething"), "Filter must not match a different class");
    }

    @Test
    @DisplayName("Duplicate filter name – second call overwrites the first")
    void testDuplicateFilterNameOverwrites() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNamedMethodFilter("dupFilter", FirstClass.class, "firstMethod").addNamedMethodFilter("dupFilter", SecondClass.class, "secondMethod");
        WriteOptions opts = builder.build();
        Map<String, MethodFilter> map = getMethodFilters(opts);
        assertEquals(1, map.size(), "Map should contain only one entry after overwrite");
        MethodFilter filter = map.get("dupFilter");
        // old combination must no longer match
        assertFalse(filter.filter(FirstClass.class, "firstMethod"), "Old filter definition should be overwritten");
        // new combination must match
        assertTrue(filter.filter(SecondClass.class, "secondMethod"), "New filter definition should be active");
    }

    @Test
    @DisplayName("Null filter name – should throw NullPointerException")
    void testNullFilterName() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addNamedMethodFilter(null, SampleClass.class, "doSomething"), "Null filter name must cause NPE");
    }

    @Test
    @DisplayName("Null class argument – should throw NullPointerException")
    void testNullClassArgument() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addNamedMethodFilter("nullClassFilter", null, "doSomething"), "NamedMethodFilter constructor validates non‑null class argument");
    }

    @Test
    @DisplayName("Null method name – should throw NullPointerException")
    void testNullMethodName() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addNamedMethodFilter("nullMethodFilter", SampleClass.class, null), "NamedMethodFilter constructor validates non‑null method name");
    }

    @Test
    @DisplayName("Empty strings as filter name and method name – accepted and behave correctly")
    void testEmptyStrings() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNamedMethodFilter("", String.class, "");
        WriteOptions opts = builder.build();
        Map<String, MethodFilter> map = getMethodFilters(opts);
        assertTrue(map.containsKey(""), "Empty string should be a valid key");
        MethodFilter filter = map.get("");
        assertTrue(filter.filter(String.class, ""), "Filter must match empty method name on the specified class");
        assertFalse(filter.filter(String.class, "nonEmpty"), "Filter must not match non‑empty method name");
        assertFalse(filter.filter(Integer.class, ""), "Filter must not match a different class");
    }

    @Test
    @DisplayName("Primitive class as target – filter matches only the primitive class")
    void testPrimitiveClassFilter() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNamedMethodFilter("primitiveFilter", int.class, "intMethod");
        WriteOptions opts = builder.build();
        Map<String, MethodFilter> map = getMethodFilters(opts);
        MethodFilter filter = map.get("primitiveFilter");
        assertTrue(filter.filter(int.class, "intMethod"), "Filter must match the primitive class and method name");
        assertFalse(filter.filter(Integer.class, "intMethod"), "Filter must not match wrapper class");
        assertFalse(filter.filter(int.class, "other"), "Filter must not match a different method name");
    }

    @Test
    @DisplayName("Case‑sensitive method name matching")
    void testCaseSensitiveMethodName() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNamedMethodFilter("caseSensitiveFilter", CaseClass.class, "DoSomething");
        WriteOptions opts = builder.build();
        Map<String, MethodFilter> map = getMethodFilters(opts);
        MethodFilter filter = map.get("caseSensitiveFilter");
        assertTrue(filter.filter(CaseClass.class, "DoSomething"), "Exact case must match");
        assertFalse(filter.filter(CaseClass.class, "dosomething"), "Different case must not match");
    }

    @Test
    @DisplayName("Exact‑class matching – subclasses do not trigger the filter")
    void testExactClassMatching() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNamedMethodFilter("subclassFilter", BaseClass.class, "baseMethod");
        WriteOptions opts = builder.build();
        Map<String, MethodFilter> map = getMethodFilters(opts);
        MethodFilter filter = map.get("subclassFilter");
        assertTrue(filter.filter(BaseClass.class, "baseMethod"), "Filter must match the exact class");
        assertFalse(filter.filter(SubClass.class, "baseMethod"), "Filter must NOT match a subclass");
    }
}