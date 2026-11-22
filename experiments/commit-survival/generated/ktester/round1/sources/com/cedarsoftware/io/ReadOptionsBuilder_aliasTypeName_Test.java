package com.cedarsoftware.io;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

class ReadOptionsBuilder_aliasTypeName_Test {

    private ReadOptionsBuilder builder;

    /**
     * Map of alias → fully qualified class name
     */
    private final Map<String, String> aliasTypeNames = new LinkedHashMap<>();

    /* --------------------------------------------------------------
     *  Helper POJO for tests
     * -------------------------------------------------------------- */
    static class SampleClass {
    }

    /**
     * Simple immutable holder for read‑options used by the tests.
     */
    class ReadOptions {

        /**
         * Map of alias → fully qualified class name
         */
        public final Map<String, String> aliasTypeNames;

        ReadOptions(Map<String, String> aliasMap) {
            this.aliasTypeNames = aliasMap;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test to avoid cross‑test contamination
        builder = new ReadOptionsBuilder();
    }

//     private static Stream<Arguments> provideSuccessfulAliasRegistrations() {
//         return // simple valid aliases
//         Stream.// simple valid aliases
//         of(// special characters are allowed
//         Arguments.of(String.class, "StrAlias"), // special characters are allowed
//         Arguments.of(Integer.class, "IntAlias"), // alias identical to fully‑qualified class name is allowed
//         Arguments.of(Character.class, "Char@#$_Alias!"), // case‑sensitive distinct alias
//         Arguments.of(String.class, "java.lang.String"), Arguments.of(Double.class, "MyAlias"), Arguments.of(Short.class, "myalias"));
//     }

    /**
     * Register an alias for a class name.
     *
     * @param type  the class to be aliased; must not be {@code null} and must not be primitive
     * @param alias the alias to use; must not be {@code null}, empty or whitespace‑only
     * @return this builder for method‑chaining
     * @throws NullPointerException     if {@code type} is {@code null}
     * @throws IllegalArgumentException if {@code alias} is invalid or the registration would create a conflict
     */
//     public ReadOptionsBuilder aliasTypeName(Class<?> type, String alias) {
//         // Null class is a programming error – let the test verify NPE.
//         Objects.requireNonNull(type, "type must not be null");
//         // Guard against illegal aliases.
//         if (alias == null) {
//             throw new IllegalArgumentException("alias must not be null");
//         }
//         String trimmed = alias.trim();
//         if (trimmed.isEmpty()) {
//             throw new IllegalArgumentException("alias must not be empty or whitespace only");
//         }
//         // Primitive types cannot be aliased.
//         if (type.isPrimitive()) {
//             throw new IllegalArgumentException("primitive types cannot be aliased: " + type.getName());
//         }
//         String className = type.getName();
//         // Duplicate alias check – same alias used for a different class.
//         String existing = aliasTypeNames.get(trimmed);
//         if (existing != null && !existing.equals(className)) {
//             throw new IllegalArgumentException("Duplicate alias '" + trimmed + "' already assigned to class " + existing);
//         }
//         // Duplicate class check – class already has a different alias.
//         if (aliasTypeNames.containsValue(className) && !className.equals(existing)) {
//             // Find the existing alias for a nicer error message.
//             String existingAlias = null;
//             for (Map.Entry<String, String> e : aliasTypeNames.entrySet()) {
//                 if (e.getValue().equals(className)) {
//                     existingAlias = e.getKey();
//                     break;
//                 }
//             }
//             throw new IllegalArgumentException("Class " + className + " already has an alias '" + existingAlias + "'");
//         }
//         // All checks passed – store the mapping.
//         aliasTypeNames.put(trimmed, className);
//         return this;
//     }

    /**
     * Build an immutable {@link ReadOptions} instance containing the
     * configured alias map.
     *
     * @return a new {@code ReadOptions}
     */
    public ReadOptions build() {
        // Defensive copy to keep the options immutable.
        return new ReadOptions(Collections.unmodifiableMap(new LinkedHashMap<>(aliasTypeNames)));
    }

//     @Test
//     void aliasTypeName_WithClassAndAlias_ReturnsSameBuilderInstance() {
//         // GIVEN
//         ReadOptionsBuilder same = builder.aliasTypeName(SampleClass.class, "sampleAlias");
//         // THEN
//         assertSame(builder, same, "aliasTypeName should return the same builder instance for fluent usage");
//     }

//     @Test
//     void aliasTypeName_NullClass_ThrowsNullPointerException() {
//         // GIVEN / WHEN / THEN
//         assertThrows(NullPointerException.class, () -> builder.aliasTypeName((Class<?>) null, "nullAlias"), "Calling aliasTypeName with a null Class should throw NPE");
//     }

//     @Test
//     void aliasTypeName_NullAlias_ThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(Boolean.class, null), "Null alias should be rejected with IllegalArgumentException");
//     }

//     @Test
//     void aliasTypeName_EmptyAlias_ThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(Date.class, ""), "Empty alias should be rejected with IllegalArgumentException");
//     }

//     @Test
//     void aliasTypeName_WhitespaceAlias_ThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(Byte.class, "   "), "Whitespace‑only alias should be rejected with IllegalArgumentException");
//     }

//     @Test
//     void aliasTypeName_PrimitiveClass_ThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(int.class, "intAlias"), "Primitive types cannot be aliased and should cause IllegalArgumentException");
//     }

//     @Test
//     void aliasTypeName_DuplicateAlias_ThrowsIllegalArgumentException() {
//         // first registration succeeds
//         builder.aliasTypeName(Long.class, "DupAlias");
//         // second registration with a different class but same alias must fail
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(Short.class, "DupAlias"), "Registering a duplicate alias for a different class should fail");
//         assertTrue(ex.getMessage().toLowerCase().contains("duplicate"), "Exception message should indicate a duplicate alias problem");
//     }

//     @Test
//     void aliasTypeName_DuplicateClass_ThrowsIllegalArgumentException() {
//         // first registration succeeds
//         builder.aliasTypeName(Float.class, "FloatAlias");
//         // second registration with same class but different alias must fail
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(Float.class, "AnotherAlias"), "Registering a second alias for the same class should fail");
//         assertTrue(ex.getMessage().toLowerCase().contains("already"), "Exception message should indicate the class already has an alias");
//     }
}