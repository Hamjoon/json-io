package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.jupiter.api.*;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addNamedMethodFilter_Test {

    // Simple POJO used for accessor testing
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
        assertThrows(NullPointerException.class, () -> builder.addNamedMethodFilter(null, SampleClass.class, "doSomething"), "Null filter name must cause NPE (ConcurrentHashMap does not allow null keys)");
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
