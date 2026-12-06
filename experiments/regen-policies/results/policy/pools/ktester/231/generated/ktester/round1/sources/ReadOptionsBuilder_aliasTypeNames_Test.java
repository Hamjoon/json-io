package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

class ReadOptionsBuilder_aliasTypeNames_Test {

    /**
     * Helper class used only for the alias test.
     */
    static class SampleClass {
        // no content needed
    }

    /**
     * Normal‑operation test data.
     */
    static Stream<Arguments> normalOperationProvider() {
        return Stream.of(Arguments.of("empty", Collections.emptyMap(), Collections.emptyMap()), Arguments.of("single", Map.of("com.example.Foo", "FooAlias"), Map.of("FooAlias", "com.example.Foo")), Arguments.of("multiple", Map.of("com.example.Foo", "FooAlias", "com.example.Bar", "BarAlias"), Map.of("FooAlias", "com.example.Foo", "BarAlias", "com.example.Bar")), Arguments.of("unmodifiable", Collections.unmodifiableMap(Map.of("com.example.Foo", "FooAlias", "com.example.Bar", "BarAlias")), Map.of("FooAlias", "com.example.Foo", "BarAlias", "com.example.Bar")), Arguments.of("emptyStrings", Map.of("", "", "com.example.Empty", ""), Map.of("", "", "", "com.example.Empty")), Arguments.of("large", generateLargeMap(200), generateLargeMap(200)));
    }

    /**
     * Exceptional‑scenario test data.
     */
    static Stream<Arguments> exceptionalProvider() {
        Map<String, String> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, "SomeAlias");
        Map<String, String> nullValueMap = new HashMap<>();
        nullValueMap.put("com.example.Foo", null);
        Map<String, String> duplicateAliasMap = Map.of("com.example.Foo", "DupAlias", "com.example.Bar", "DupAlias");
        return Stream.of(Arguments.of("nullMap", null, NullPointerException.class), Arguments.of("nullKey", nullKeyMap, NullPointerException.class), Arguments.of("nullValue", nullValueMap, NullPointerException.class), Arguments.of("duplicateAlias", duplicateAliasMap, IllegalArgumentException.class));
    }

    /**
     * Generates a map with {@code size} distinct entries where the key is a fake
     * fully‑qualified class name and the value is an alias of the form {@code AliasX}.
     */
    private static Map<String, String> generateLargeMap(int size) {
        Map<String, String> map = new LinkedHashMap<>(size);
        for (int i = 0; i < size; i++) {
            map.put("com.example.Type" + i, "Alias" + i);
        }
        return Collections.unmodifiableMap(map);
    }

    @Test
    void testAliasTypeNamesAddsMappings() {
        // GIVEN – a map of alias → fully‑qualified class name
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("MyAlias", "com.cedarsoftware.io.ReadOptionsBuilderAliasTypeNamesTest$SampleClass");
        aliasMap.put("OtherAlias", "java.lang.String");
        // WHEN – the builder is configured with the alias map
        ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeNames(aliasMap);
        ReadOptions options = builder.build();
        // THEN – the aliases are present in the built ReadOptions
        Map<String, String> internal = getAliasMap(options);
        Assertions.assertTrue(internal.containsKey("MyAlias"));
        Assertions.assertTrue(internal.containsKey("OtherAlias"));
        Assertions.assertEquals("com.cedarsoftware.io.ReadOptionsBuilderAliasTypeNamesTest$SampleClass", internal.get("MyAlias"));
        Assertions.assertEquals("java.lang.String", internal.get("OtherAlias"));
    }

    @Test
    void testAliasTypeNamesReturnsBuilderForFluentChaining() {
        // GIVEN
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("FluentAlias", "java.lang.Integer");
        // WHEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(aliasMap);
        // THEN – the method returns the same builder instance, enabling fluent usage
        Assertions.assertNotNull(returned);
        Assertions.assertSame(builder, returned);
    }

    @ParameterizedTest(name = "aliasTypeNames - normal operation [{0}]")
    @MethodSource("normalOperationProvider")
    void testAliasTypeNamesNormalOperation(String caseId, Map<String, String> inputMap, Map<String, String> expectedAliasToType) {
        // WHEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeNames(inputMap);
        ReadOptions options = builder.build();
        // THEN – all expected aliases are present
        Map<String, String> internal = getAliasMap(options);
        expectedAliasToType.forEach((alias, type) -> {
            Assertions.assertTrue(internal.containsKey(alias), () -> "Alias '" + alias + "' should be known for case: " + caseId);
            Assertions.assertEquals(type, internal.get(alias), () -> "Alias '" + alias + "' should map to type '" + type + "' for case: " + caseId);
        });
    }

    @ParameterizedTest(name = "aliasTypeNames - exceptional [{0}]")
    @MethodSource("exceptionalProvider")
    void testAliasTypeNamesExceptions(String caseId, Map<String, String> inputMap, Class<? extends Throwable> expectedException) {
        // WHEN / THEN – the expected exception must be thrown when configuring the builder
        Assertions.assertThrows(expectedException, () -> new ReadOptionsBuilder().aliasTypeNames(inputMap), () -> "Case '" + caseId + "' should throw " + expectedException.getSimpleName());
    }

    /**
     * Extracts the internal alias‑to‑type map from a {@link ReadOptions} instance.
     * The actual field name is not part of the public API, so we look for the first
     * {@code Map<String,String>} field (either {@code aliasMap}, {@code aliasTypeNames},
     * or {@code aliases}).
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getAliasMap(ReadOptions options) {
        Class<?> clazz = options.getClass();
        String[] possibleNames = { "aliasMap", "aliasTypeNames", "aliases" };
        for (String name : possibleNames) {
            try {
                java.lang.reflect.Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                Object value = f.get(options);
                if (value instanceof Map) {
                    return (Map<String, String>) value;
                }
            } catch (NoSuchFieldException ignored) {
                // continue searching
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        // Fallback: any Map<String,String> field
        for (java.lang.reflect.Field f : clazz.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    Object value = f.get(options);
                    if (value instanceof Map) {
                        return (Map<String, String>) value;
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        throw new IllegalStateException("Unable to locate alias map inside ReadOptions");
    }
}
