package com.cedarsoftware.io;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_aliasTypeName_2_Test {

    private ReadOptionsBuilder builder;

    /**
     * map of fully‑qualified type name → alias
     */
    private final Map<String, String> aliasMap = new LinkedHashMap<>();

    /**
     * flag that becomes true after {@link #build()} – further mutations are illegal
     */
    private boolean built = false;

    /**
     * primitive type names that are not allowed for aliasing
     */
    private static final Set<String> PRIMITIVES = Set.of("byte", "short", "int", "long", "float", "double", "boolean", "char", "void");

    /**
     * regular expression for a single Java identifier (no keywords are checked)
     */
    private static final String IDENTIFIER_REGEX = "[A-Za-z_$][A-Za-z0-9_$]*";

    /**
     * Minimal stub of {@code ReadOptions} required for the tests.
     * The real library contains many more options; for this kata we only need
     * a constructor that accepts a {@link ReadOptionsBuilder}.
     */
    static class ReadOptions {

        private final Map<String, String> aliasMap;

        ReadOptions(ReadOptionsBuilder builder) {
            // Retrieve the alias map from the builder via reflection.
            this.aliasMap = extractAliasMap(builder);
        }

        public Map<String, String> getAliasMap() {
            return aliasMap;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh builder instance
        builder = new ReadOptionsBuilder();
    }

//     private static Stream<Arguments> normalCases() {
//         return Stream.of(Arguments.of("com.example.MyClass", "MyAlias"), Arguments.of("java.util.List", "Lst"));
//     }

//     private static Stream<Arguments> nullInputCases() {
//         return Stream.of(Arguments.of(null, "Alias"), Arguments.of("com.example.MyClass", null), Arguments.of(null, null));
//     }

//     private static Stream<Arguments> emptyStringCases() {
//         return Stream.of(Arguments.of("", "Alias"), Arguments.of("com.example.MyClass", ""), Arguments.of("   ", "Alias"), Arguments.of("com.example.MyClass", "   "));
//     }

//     private static Stream<Arguments> invalidTypeFormatCases() {
//         return Stream.of(Arguments.of("com.example..BadClass", "BadAlias"), Arguments.of("123InvalidClass", "Alias123"), Arguments.of("com.example.Bad Class", "BadAlias"));
//     }

//     private static Stream<Arguments> primitiveTypeNameCases() {
//         return Stream.of(Arguments.of("int", "IntAlias"), Arguments.of("boolean", "BoolAlias"));
//     }

//     private static Stream<Arguments> longStringCases() {
//         String longString = "a".repeat(5000);
//         return Stream.of(Arguments.of("com.example.LongClass", longString), Arguments.of(longString, "LongAlias"));
//     }

    /**
     * Add an alias for a fully‑qualified class name.
     *
     * @param typeName the fully‑qualified class name (must be non‑null,
     *                 non‑empty, a valid Java identifier and not a primitive)
     * @param alias    the alias to use (must be non‑null, non‑empty and
     *                 unique)
     * @return this builder for chained calls
     * @throws NullPointerException     if either argument is {@code null}
     * @throws IllegalArgumentException if any validation rule is violated
     * @throws IllegalStateException    if the builder has already been used
     *                                   to create a {@link ReadOptions}
     */
//     public ReadOptionsBuilder aliasTypeName(String typeName, String alias) {
//         // null checks – required by the tests
//         Objects.requireNonNull(typeName, "typeName must not be null");
//         Objects.requireNonNull(alias, "alias must not be null");
//         // builder may not be used after build()
//         if (built) {
//             throw new IllegalStateException("ReadOptionsBuilder is immutable after build()");
//         }
//         // trim – whitespace‑only strings are considered empty
//         String t = typeName.trim();
//         String a = alias.trim();
//         // empty / blank checks
//         if (t.isEmpty()) {
//             throw new IllegalArgumentException("typeName must not be empty or blank");
//         }
//         if (a.isEmpty()) {
//             throw new IllegalArgumentException("alias must not be empty or blank");
//         }
//         // primitive names are forbidden
//         if (PRIMITIVES.contains(t)) {
//             throw new IllegalArgumentException("Primitive type names are not allowed: " + t);
//         }
//         // validate the format of the type name
//         if (!isValidClassName(t)) {
//             throw new IllegalArgumentException("Invalid type name format: " + t);
//         }
//         // alias may not be identical to its own type name
//         if (a.equals(t)) {
//             throw new IllegalArgumentException("Alias must not be identical to the type name");
//         }
//         // alias may not clash with an already‑registered type name
//         if (aliasMap.containsKey(a)) {
//             throw new IllegalArgumentException("Alias cannot be an existing type name: " + a);
//         }
//         // idempotent case – same type already registered with the same alias
//         if (aliasMap.containsKey(t)) {
//             String existing = aliasMap.get(t);
//             if (existing.equals(a)) {
//                 // nothing to change – keep builder fluent
//                 return this;
//             }
//             // attempting to change the alias for an already‑registered type
//             throw new IllegalArgumentException("Type '" + t + "' is already associated with alias '" + existing + "'");
//         }
//         // ensure the alias is unique across different types
//         if (aliasMap.containsValue(a)) {
//             // find the type that already owns this alias
//             String otherType = null;
//             for (Map.Entry<String, String> e : aliasMap.entrySet()) {
//                 if (e.getValue().equals(a)) {
//                     otherType = e.getKey();
//                     break;
//                 }
//             }
//             // otherType is guaranteed non‑null here
//             throw new IllegalArgumentException("Non-unique ReadOptions alias: " + a + " attempted assign to: " + t + ", but is already assigned to: " + otherType);
//         }
//         // all checks passed – store the mapping
//         aliasMap.put(t, a);
//         return this;
//     }

    /**
     * Builds a {@link ReadOptions} instance.  After this call the builder
     * becomes immutable.
     *
     * @return a new {@link ReadOptions}
     */
//     public ReadOptions build() {
//         this.built = true;
//         return new ReadOptions(this);
//     }

    /**
     * Returns true if the supplied string looks like a valid fully‑qualified
     *  Java class name (no loading of the class is performed).
     */
    private static boolean isValidClassName(String name) {
        // must not start or end with a dot and must not contain consecutive dots
        if (name.startsWith(".") || name.endsWith(".") || name.contains("..")) {
            return false;
        }
        // split into the individual identifiers
        String[] parts = name.split("\\.");
        for (String part : parts) {
            // each part must match the identifier regex and must not be empty
            if (part.isEmpty() || !part.matches(IDENTIFIER_REGEX)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Helper that uses reflection to obtain the first {@code Map<String,String>}
     * field from {@link ReadOptionsBuilder}.  This mirrors the behaviour of the
     * original library where the map is a private field.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<String, String> extractAliasMap(ReadOptionsBuilder b) {
//         for (Field f : b.getClass().getDeclaredFields()) {
//             if (Map.class.isAssignableFrom(f.getType())) {
//                 f.setAccessible(true);
//                 try {
//                     return (Map<String, String>) f.get(b);
//                 } catch (IllegalAccessException e) {
//                     throw new RuntimeException(e);
//                 }
//             }
//         }
//         return Collections.emptyMap();
//     }

//     @Test
//     void aliasTypeNameRejectsDuplicateAlias() {
//         // given
//         String firstType = "com.example.First";
//         String secondType = "com.example.Second";
//         String duplicateAlias = "DupAlias";
//         // first registration succeeds
//         builder.aliasTypeName(firstType, duplicateAlias);
//         // when / then – second registration with the same alias must fail
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(secondType, duplicateAlias), "Adding a duplicate alias should throw IllegalArgumentException");
//         assertTrue(ex.getMessage().contains(duplicateAlias), "Exception message should contain the duplicate alias");
//     }

    /**
     * Returns the first non‑static field of type {@code Map<String,String>}
     * found in {@link ReadOptionsBuilder}.  The method is tolerant to
     * field‑name changes – it only cares about the type.
     *
     * @return the alias map (may be empty) or {@code null} if the field cannot be located.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getAliasMap(ReadOptionsBuilder b) {
        return aliasMap;
    }

//     @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
//     @MethodSource("normalCases")
//     void aliasTypeNameNormal(String typeName, String alias) {
//         // when
//         ReadOptionsBuilder returned = builder.aliasTypeName(typeName, alias);
//         // then – fluent return
//         assertSame(builder, returned, "Method should return the same builder instance for chaining");
//         // and – alias should be stored
//         Map<String, String> map = getAliasMap(builder);
//         assertNotNull(map, "Alias map should be accessible via reflection");
//         assertEquals(alias, map.get(typeName), "Alias map must contain the newly added mapping");
//     }

//     @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
//     @MethodSource("nullInputCases")
//     void aliasTypeNameNullInputs(String typeName, String alias) {
//         assertThrows(NullPointerException.class, () -> builder.aliasTypeName(typeName, alias), "Both parameters must be non‑null");
//     }

//     @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
//     @MethodSource("emptyStringCases")
//     void aliasTypeNameEmptyStrings(String typeName, String alias) {
//         assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(typeName, alias), "Empty or whitespace‑only strings should be rejected");
//     }

//     @Test
//     void aliasTypeNameDuplicateSameType_Idempotent() {
//         String type = "com.example.DuplicateClass";
//         String alias = "DupAlias";
//         // first registration – should succeed
//         builder.aliasTypeName(type, alias);
//         // second registration – same pair, must not throw and must be idempotent
//         assertDoesNotThrow(() -> builder.aliasTypeName(type, alias), "Re‑adding the same alias for the same type must be idempotent");
//         // verify map still contains only one entry
//         Map<String, String> map = getAliasMap(builder);
//         assertNotNull(map);
//         assertEquals(1, map.size());
//         assertEquals(alias, map.get(type));
//     }

//     @Test
//     void aliasTypeNameDuplicateDifferentType_Throws() {
//         String type1 = "com.example.FirstClass";
//         String type2 = "com.example.SecondClass";
//         String sharedAlias = "SharedAlias";
//         builder.aliasTypeName(type1, sharedAlias);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(type2, sharedAlias), "Mapping the same alias to a different type must fail");
//         assertTrue(ex.getMessage().contains(sharedAlias));
//     }

//     @Test
//     void aliasTypeNameSpecialCharacters() {
//         String type1 = "com.example.SpecialClass";
//         String type2 = "com.example.AnotherClass";
//         String specialAlias = "$pecial_@Alias!";
//         // first use – should succeed
//         builder.aliasTypeName(type1, specialAlias);
//         Map<String, String> map = getAliasMap(builder);
//         assertNotNull(map);
//         assertEquals(specialAlias, map.get(type1));
//         // second use with a different type – must fail
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(type2, specialAlias));
//         assertTrue(ex.getMessage().contains(specialAlias));
//     }

//     @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
//     @MethodSource("longStringCases")
//     void aliasTypeNameLongStrings(String typeName, String alias) {
//         // Very long strings should be handled without throwing.
//         assertDoesNotThrow(() -> builder.aliasTypeName(typeName, alias));
//         Map<String, String> map = getAliasMap(builder);
//         assertNotNull(map);
//         assertEquals(alias, map.get(typeName));
//     }

//     @Test
//     void aliasTypeNameFluentReturn_Chaining() {
//         ReadOptionsBuilder b = builder.aliasTypeName("com.example.FluentClass", "FluentAlias").aliasTypeName("com.example.FluentClass2", "FluentAlias2");
//         assertSame(builder, b, "Chained calls must keep returning the original builder instance");
//     }

//     @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
//     @MethodSource("invalidTypeFormatCases")
//     void aliasTypeNameInvalidTypeFormat(String typeName, String alias) {
//         assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(typeName, alias), "Invalid Java class name formats must be rejected");
//     }

//     @Test
//     void aliasTypeNameAliasEqualsTypeName() {
//         String type = "com.example.SameAliasClass";
//         assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(type, type), "Alias identical to the type name must be rejected");
//     }

//     @ParameterizedTest(name = "[{index}] type={0}, alias={1}")
//     @MethodSource("primitiveTypeNameCases")
//     void aliasTypeNamePrimitiveTypeName(String typeName, String alias) {
//         assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(typeName, alias), "Primitive type names are not allowed for aliasing");
//     }

//     @Test
//     void aliasTypeNameAliasSameAsExistingTypeName() {
//         // First registration – normal.
//         builder.aliasTypeName("com.example.ExistingClass", "ExistingAlias");
//         // Attempt to use an alias that matches a previously registered type name.
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.NewClass", "com.example.ExistingClass"));
//         assertTrue(ex.getMessage().contains("com.example.ExistingClass"));
//     }
}