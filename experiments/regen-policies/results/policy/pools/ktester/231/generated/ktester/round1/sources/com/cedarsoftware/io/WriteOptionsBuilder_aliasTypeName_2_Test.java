package com.cedarsoftware.io;

class WriteOptionsBuilder_aliasTypeName_2_Test {

    private WriteOptionsBuilder builder;

    /**
     * Map of fully‑qualified type name → alias
     */
//     private final Map<String, String> aliasMap = new HashMap<>();

    /**
     * Reverse map alias → type name (used for duplicate‑alias detection)
     */
//     private final Map<String, String> aliasToTypeMap = new HashMap<>();

    /**
     * Example of another builder option – not required for the tests
     */
    private boolean prettyPrint = false;

    /**
     * Simple immutable holder for the options created by {@link WriteOptionsBuilder}.
     * Only the alias map is needed for the current test‑suite, but the class also
     * stores the {@code prettyPrint} flag for completeness.
     */
    class WriteOptions {

//         private final Map<String, String> aliasMap;

        private final boolean prettyPrint;

//         WriteOptions(Map<String, String> aliasMap, boolean prettyPrint) {
            this.aliasMap = aliasMap;
            this.prettyPrint = prettyPrint;
        }

//         public Map<String, String> getAliasMap() {
//             return aliasMap;
//         }

        public boolean isPrettyPrint() {
            return prettyPrint;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
        builder = new WriteOptionsBuilder();
    }

//     private static Stream<Arguments> normalBehaviourProvider() {
//         return Stream.of(Arguments.of("com.example.Foo", "FooAlias"), Arguments.of("com.example.Bar", "Bar-Alias_123"));
//     }

//     private static Stream<Arguments> nullArgumentProvider() {
//         return Stream.of(Arguments.of(null, "SomeAlias", "typeName"), Arguments.of("com.example.Baz", null, "alias"));
//     }

//     private static Stream<Arguments> emptyStringProvider() {
//         return Stream.of(Arguments.of("", "NonEmptyAlias", "typeName"), Arguments.of("com.example.Qux", "", "alias"));
//     }

//     private static Stream<Arguments> whitespaceProvider() {
//         return Stream.of(Arguments.of("   ", "ValidAlias", "typeName"), Arguments.of("com.example.Whitespace", "   ", "alias"));
//     }

    /**
     * Register an alias for a fully‑qualified class name.
     *
     * @param typeName the class name (must be non‑null, non‑empty and not blank)
     * @param alias    the alias to use (must be non‑null, non‑empty and not blank)
     * @return this builder to allow method chaining
     * @throws NullPointerException     if either argument is {@code null}
     * @throws IllegalArgumentException if either argument is empty/blank or if the
     *                                  alias/type combination conflicts with a previous
     *                                  registration
     */
//     public WriteOptionsBuilder aliasTypeName(String typeName, String alias) {
//         // ----- null checks -----
//         Objects.requireNonNull(typeName, "typeName is null");
//         Objects.requireNonNull(alias, "alias is null");
//         // ----- empty / blank checks -----
//         if (typeName.isEmpty())
//             throw new IllegalArgumentException("typeName must not be empty");
//         if (alias.isEmpty())
//             throw new IllegalArgumentException("alias must not be empty");
//         if (typeName.isBlank())
//             throw new IllegalArgumentException("typeName must not be blank");
//         if (alias.isBlank())
//             throw new IllegalArgumentException("alias must not be blank");
//         // ----- duplicate‑alias detection -----
//         String existingTypeForAlias = aliasToTypeMap.get(alias);
//         if (existingTypeForAlias != null && !existingTypeForAlias.equals(typeName)) {
//             throw new IllegalArgumentException("Duplicate alias '" + alias + "' for type '" + typeName + "'. Alias already used for type '" + existingTypeForAlias + "'.");
//         }
//         // ----- duplicate‑type detection -----
//         String existingAliasForType = aliasMap.get(typeName);
//         if (existingAliasForType != null && !existingAliasForType.equals(alias)) {
//             throw new IllegalArgumentException("Type '" + typeName + "' already has alias '" + existingAliasForType + "'. Cannot re‑assign to '" + alias + "'.");
//         }
//         // ----- store the mapping -----
//         aliasMap.put(typeName, alias);
//         aliasToTypeMap.put(alias, typeName);
//         return this;
//     }

    /**
     * Example of another builder option – kept for completeness.
     *
     * @param prettyPrint true to enable pretty‑printing
     * @return this builder
     */
//     public WriteOptionsBuilder prettyPrint(boolean prettyPrint) {
//         this.prettyPrint = prettyPrint;
//         return this;
//     }

    /**
     * Build an immutable {@link WriteOptions} instance.
     *
     * @return a new {@code WriteOptions}
     */
//     public WriteOptions build() {
//         // Defensive copy – the resulting WriteOptions must be immutable.
//         return new WriteOptions(Collections.unmodifiableMap(new HashMap<>(aliasMap)), prettyPrint);
//     }

//     @ParameterizedTest(name = "aliasTypeName with null {2} throws exception")
//     @MethodSource("nullArgumentProvider")
//     void testNullArguments(String typeName, String alias, String nullParam) {
//         // The implementation is expected to fail fast – either NPE or IllegalArgumentException
//         Exception exception = assertThrows(RuntimeException.class, () -> builder.aliasTypeName(typeName, alias), "A null " + nullParam + " must cause an exception");
//         assertTrue(exception instanceof NullPointerException || exception instanceof IllegalArgumentException, "Exception should be NPE or IAE, but was: " + exception.getClass());
//     }

//     @ParameterizedTest(name = "aliasTypeName with empty {2} throws IllegalArgumentException")
//     @MethodSource("emptyStringProvider")
//     void testEmptyStringArguments(String typeName, String alias, String emptyParam) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(typeName, alias), "Empty " + emptyParam + " must cause IllegalArgumentException");
//         assertTrue(ex.getMessage().toLowerCase().contains(emptyParam), "Exception message should mention the problematic parameter");
//     }

//     @ParameterizedTest(name = "aliasTypeName with blank {2} throws IllegalArgumentException")
//     @MethodSource("whitespaceProvider")
//     void testBlankStringArguments(String typeName, String alias, String blankParam) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName(typeName, alias), "Blank " + blankParam + " must cause IllegalArgumentException");
//         assertTrue(ex.getMessage().toLowerCase().contains(blankParam), "Exception message should reference the blank parameter");
//     }

//     @Test
//     void testDuplicateAliasDifferentTypeThrows() {
//         builder.aliasTypeName("com.example.Dup2", "DupAlias");
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.Other", "DupAlias"), "Re‑using an existing alias for a different type must be rejected");
//         assertTrue(ex.getMessage().toLowerCase().contains("duplicate") || ex.getMessage().toLowerCase().contains("alias"), "Exception message should mention duplicate alias");
//     }

//     @Test
//     void testDuplicateTypeNameDifferentAliasThrows() {
//         builder.aliasTypeName("com.example.Same", "FirstAlias");
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.aliasTypeName("com.example.Same", "SecondAlias"), "Changing the alias for an already‑aliased type must be rejected");
//         assertTrue(ex.getMessage().toLowerCase().contains("type") || ex.getMessage().toLowerCase().contains("alias"), "Exception message should reference type name or alias conflict");
//     }

//     @Test
//     void testMethodChainingAllowsFurtherCalls() {
//         WriteOptionsBuilder returned = builder.aliasTypeName("com.example.Chain", "ChainAlias").prettyPrint(true);
//         assertSame(builder, returned, "Chained calls must continue to return the original builder");
//     }

    // how one could inspect the private alias storage if needed.
//     @SuppressWarnings("unchecked")
//     private Map<String, String> getInternalAliasMap(WriteOptionsBuilder b) throws Exception {
//         // The actual field name in WriteOptionsBuilder is assumed to be "aliasMap"
//         Field f = WriteOptionsBuilder.class.getDeclaredField("aliasMap");
//         f.setAccessible(true);
//         return (Map<String, String>) f.get(b);
//     }

    /* --------------------------------------------------------------------- */
//     @SuppressWarnings("unused")
//     private Map<String, String> getAliasMap() {
//         return aliasMap;
//     }
}