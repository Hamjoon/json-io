package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
class MetaUtils_createCacheKey_Test {

    /**
     * Dummy class used to verify that the fully‑qualified name of the
     * provided {@code Class} is used in the cache key.
     */
    static class Foo {
    }

    /**
     * Another dummy class to ensure that the simple name of a non‑null
     * custom argument is correctly appended.
     */
    static class Bar {
    }

    /**
     * Provides the test data for the basic functionality group.
     *
     * Each {@link Arguments} instance contains:
     * <ol>
     *   <li>The class to be used as the first parameter.</li>
     *   <li>The collection of arguments (may contain {@code null}, arrays, etc.).</li>
     *   <li>The expected cache‑key string.</li>
     *   <li>A short description (used only for readability in the test name).</li>
     * </ol>
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// empty argument collection
        Arguments.of(String.class, Collections.emptyList(), "java.lang.String", "empty args"), // single null argument
        Arguments.of(ArrayList.class, Collections.singletonList(null), "java.util.ArrayList:null", "single null"), // multiple non‑null arguments of different types
        Arguments.of(HashMap.class, Arrays.asList("test", 123, true), "java.util.HashMap:String:Integer:Boolean", "mixed primitive wrappers"), // mixed null and non‑null, including a custom class
        Arguments.of(Foo.class, Arrays.asList(null, new Bar(), "xyz"), "com.cedarsoftware.io.MetaUtils_createCacheKey_Test$Foo:null:Bar:String", "custom class with nulls"), // array argument and internal JDK collection implementation
        Arguments.of(Integer.class, Arrays.asList(new int[] { 1, 2 }, Collections.emptyList()), "java.lang.Integer:int[]:Collections$EmptyList", "array and empty list"), // modern JDK type (LocalDate)
        Arguments.of(Object.class, Collections.singletonList(LocalDate.now()), "java.lang.Object:LocalDate", "java.time type"));
    }

    @Test
    void createsKeyWithClassNameOnlyWhenNoArgs() {
        // given
        Class<?> clazz = String.class;
        Collection<?> args = Collections.emptyList();
        // when
        String key = MetaUtils.createCacheKey(clazz, args);
        // then
        assertEquals("java.lang.String", key);
    }

    @Test
    void createsKeyWithNullArgument() {
        // given
        Class<?> clazz = Integer.class;
        Collection<?> args = Collections.singletonList(null);
        // when
        String key = MetaUtils.createCacheKey(clazz, args);
        // then
        assertEquals("java.lang.Integer:null", key);
    }

    @Test
    void createsKeyWithMultipleArguments() {
        // given
        Class<?> clazz = HashMap.class;
        Collection<?> args = Arrays.asList("text", 123, true, new ArrayList<>());
        // when
        String key = MetaUtils.createCacheKey(clazz, args);
        // then
        // Expected format: className:SimpleNameOfArg1:SimpleNameOfArg2:...
        assertEquals("java.util.HashMap:String:Integer:Boolean:ArrayList", key);
    }

    @Test
    void createsKeyHandlesMixedNullAndNonNull() {
        // given
        Class<?> clazz = LinkedHashSet.class;
        Collection<?> args = Arrays.asList(null, "abc", null, 5L);
        // when
        String key = MetaUtils.createCacheKey(clazz, args);
        // then
        assertEquals("java.util.LinkedHashSet:null:String:null:Long", key);
    }

    @Test
    void throwsNullPointerExceptionWhenArgsIsNull() {
        // given
        Class<?> clazz = Date.class;
        Collection<?> args = null;
        // when / then
        assertThrows(NullPointerException.class, () -> MetaUtils.createCacheKey(clazz, args));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("basicFunctionalityProvider")
    void createCacheKey_basicFunctionality(Class<?> clazz, Collection<?> args, String expectedKey, String _description) {
        // when
        String key = MetaUtils.createCacheKey(clazz, args);
        // then
        assertEquals(expectedKey, key);
    }

    @Test
    void throwsNullPointerExceptionWhenClassIsNull() {
        // given
        Class<?> clazz = null;
        Collection<?> args = Collections.emptyList();
        // when / then
        assertThrows(NullPointerException.class, () -> MetaUtils.createCacheKey(clazz, args));
    }
}
