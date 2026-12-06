import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Collection;

class WriteOptionsBuilder_addExcludedField_Test {

//     private WriteOptionsBuilder builder;

    /**
     * Map that holds, per‑class, the set of excluded field names.
     *  LinkedHashSet is used to preserve insertion order.
     */
    private final Map<Class<?>, LinkedHashSet<String>> excluded = new LinkedHashMap<>();

    /**
     * Simple class used as a key for excluded‑field registration.
     */
    private static class SampleClass {

        public String kept;

        public String secret;
    }

    private static class SuperClass {

        public String superField;
    }

    private static class SubClass extends SuperClass {

        public String subField;
    }

    /**
     * Immutable options class returned by the builder.
     */
    public static final class WriteOptions {

        private final Map<Class<?>, Set<String>> excluded;

        private WriteOptions(Map<Class<?>, LinkedHashSet<String>> source) {
            Map<Class<?>, Set<String>> copy = new LinkedHashMap<>();
            for (Map.Entry<Class<?>, LinkedHashSet<String>> e : source.entrySet()) {
                // Preserve insertion order and make the set unmodifiable
                copy.put(e.getKey(), Collections.unmodifiableSet(new LinkedHashSet<>(e.getValue())));
            }
            this.excluded = Collections.unmodifiableMap(copy);
        }

        /**
         * Returns the (possibly empty) set of excluded field names for the given class.
         *
         * @param clazz the class whose exclusion set is requested
         * @return an unmodifiable set; never {@code null}
         */
        public Set<String> getExcludedFields(Class<?> clazz) {
            return excluded.getOrDefault(clazz, Collections.emptySet());
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
//         builder = new WriteOptionsBuilder();
//         builder = new WriteOptionsBuilder();
    }

//     private static Stream<Arguments> basicScenarios() {
//         // group: addExcludedField - basic functionality
//         return // group: addExcludedField - basic functionality
//         // group: addExcludedField - null field name handling
//         // group: addExcludedField - null field name handling
//         // group: addExcludedField - empty field name
//         Stream.of(Arguments.of(String.class, "myField", Set.of("myField"), "First call creates a set with the supplied field"), Arguments.of(String.class, "otherField", Set.of("myField", "otherField"), "Second call adds another field to the same set"), Arguments.of(Integer.class, null, Set.of(((String) (null))), "Null field name is stored as a null element"), Arguments.of(Boolean.class, "", Set.of(""), "Empty string is stored as a field name"));
//     }

    /**
     * Adds a single field name to the exclusion list for the given class.
     *
     * @param clazz
     * 		the class whose field should be excluded (must not be {@code null})
     * @param fieldName
     * 		the name of the field to exclude; may be {@code null}
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder addExcludedField(Class<?> clazz, String fieldName) {
//         Objects.requireNonNull(clazz, "Class cannot be null");
//         // a null field name is allowed – it will be stored as a null element in the set
//         excluded.computeIfAbsent(clazz, k -> new LinkedHashSet<>()).add(fieldName);
//         return this;
//     }

    /**
     * Stub – not needed for the current test suite.
     */
//     public WriteOptionsBuilder addIncludedField(Class<?> clazz, String fieldName) {
//         return this;
//     }

    /**
     * Stub – not needed for the current test suite.
     */
//     public WriteOptionsBuilder addNonStandardGetter(Class<?> c, String fieldName, String methodName) {
//         return this;
//     }

    /**
     * Adds a collection of field names to the exclusion list for the given class.
     *
     * @param clazz
     * 		the class whose fields should be excluded (must not be {@code null})
     * @param fields
     * 		collection of field names; may contain {@code null}
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder addExcludedFields(Class<?> clazz, Collection<String> fields) {
//         Objects.requireNonNull(clazz, "Class cannot be null");
//         if (fields != null && !fields.isEmpty()) {
//             excluded.computeIfAbsent(clazz, k -> new LinkedHashSet<>()).addAll(fields);
//         }
//         return this;
//     }

    /**
     * Stub – not needed for the current test suite.
     */
//     public WriteOptionsBuilder addIncludedFields(Class<?> clazz, Collection<String> fields) {
//         return this;
//     }

    /**
     * Builds an immutable {@link WriteOptions} instance that reflects the current state
     *  of the builder.
     */
    public WriteOptions build() {
        return new WriteOptions(excluded);
    }

//     @Test
//     void addExcludedField_registersFieldForClass() {
//         // Given
//         String fieldName = "secret";
//         // When
//         builder.addExcludedField(WriteOptionsBuilder_addExcludedField_Test.SampleClass.class, fieldName);
//         WriteOptions options = builder.build();
//         // Then
//         Set<String> excluded = options.getExcludedFields(WriteOptionsBuilder_addExcludedField_Test.SampleClass.class);
//         assertNotNull(excluded, "Excluded set should not be null");
//         assertTrue(excluded.contains(fieldName), "Excluded set should contain the field that was added");
//     }

//     @Test
//     void addExcludedField_multipleCalls_accumulateFields() {
//         // Given
//         String first = "secret";
//         String second = "kept";
//         // When
//         builder.addExcludedField(WriteOptionsBuilder_addExcludedField_Test.SampleClass.class, first).addExcludedField(WriteOptionsBuilder_addExcludedField_Test.SampleClass.class, second);
//         WriteOptions options = builder.build();
//         // Then
//         Set<String> excluded = options.getExcludedFields(WriteOptionsBuilder_addExcludedField_Test.SampleClass.class);
//         assertEquals(2, excluded.size(), "Both fields should be present");
//         assertTrue(excluded.contains(first));
//         assertTrue(excluded.contains(second));
//     }

//     @Test
//     void addExcludedField_nullClass_throwsNullPointerException() {
//         // When / Then
//         assertThrows(NullPointerException.class, () -> builder.addExcludedField(null, "anyField"));
//     }

//     @Test
//     void addExcludedField_nullFieldName_throwsNullPointerException() {
//         // When / Then
//         assertThrows(NullPointerException.class, () -> builder.addExcludedField(SampleClass.class, null));
//     }

//     @Test
//     void addExcludedField_firstCall_createsSetAndAddsField() {
//         builder.addExcludedField(String.class, "myField");
//         WriteOptions options = builder.build();
//         Set<String> excluded = options.getExcludedFields(String.class);
//         assertNotNull(excluded, "Excluded set must not be null");
//         assertEquals(1, excluded.size());
//         assertTrue(excluded.contains("myField"));
//     }

//     @Test
//     void addExcludedField_secondCall_sameClass_accumulates() {
//         builder.addExcludedField(String.class, "myField").addExcludedField(String.class, "otherField");
//         WriteOptions options = builder.build();
//         Set<String> excluded = options.getExcludedFields(String.class);
//         assertEquals(2, excluded.size());
//         assertTrue(excluded.containsAll(Arrays.asList("myField", "otherField")), "Both fields should be present");
//     }

//     @Test
//     void addExcludedField_differentClass_independentSets() {
//         builder.addExcludedField(String.class, "myField").addExcludedField(Date.class, "dateField");
//         WriteOptions options = builder.build();
//         Set<String> stringSet = options.getExcludedFields(String.class);
//         Set<String> dateSet = options.getExcludedFields(Date.class);
//         assertEquals(Set.of("myField"), stringSet);
//         assertEquals(Set.of("dateField"), dateSet);
//     }

//     @Test
//     void addExcludedField_nullFieldName_allowsNullElement() {
//         builder.addExcludedField(Integer.class, null);
//         WriteOptions options = builder.build();
//         Set<String> excluded = options.getExcludedFields(Integer.class);
//         assertEquals(1, excluded.size());
//         assertTrue(excluded.contains(null), "Set should contain the null field name");
//     }

//     @Test
//     void addExcludedField_emptyFieldName_isStored() {
//         builder.addExcludedField(Boolean.class, "");
//         WriteOptions options = builder.build();
//         Set<String> excluded = options.getExcludedFields(Boolean.class);
//         assertEquals(1, excluded.size());
//         assertTrue(excluded.contains(""), "Empty string should be stored as a field name");
//     }

//     @Test
//     void addExcludedField_duplicateFieldName_isIgnored() {
//         // duplicate
//         // duplicate
//         // duplicate
//         builder.addExcludedField(Long.class, "dupField").addExcludedField(Long.class, "dupField");
//         WriteOptions options = builder.build();
//         Set<String> excluded = options.getExcludedFields(Long.class);
//         assertEquals(1, excluded.size(), "Duplicate field name must not increase set size");
//         assertTrue(excluded.contains("dupField"));
//     }

//     @Test
//     void addExcludedField_preservesInsertionOrder() {
//         builder.addExcludedField(String.class, "first").addExcludedField(String.class, "second").addExcludedField(String.class, "third");
//         WriteOptions options = builder.build();
//         Set<String> excluded = options.getExcludedFields(String.class);
//         // LinkedHashSet preserves insertion order – we can verify via iterator
//         List<String> iterationOrder = new ArrayList<>(excluded);
//         assertEquals(List.of("first", "second", "third"), iterationOrder, "Insertion order must be preserved");
//     }

//     @Test
//     void addExcludedField_superClassAndSubClass_areIndependent() {
//         builder.addExcludedField(WriteOptionsBuilder_addExcludedField_Test.SuperClass.class, "superField").addExcludedField(WriteOptionsBuilder_addExcludedField_Test.SubClass.class, "subField");
//         WriteOptions options = builder.build();
//         Set<String> superSet = options.getExcludedFields(WriteOptionsBuilder_addExcludedField_Test.SuperClass.class);
//         Set<String> subSet = options.getExcludedFields(WriteOptionsBuilder_addExcludedField_Test.SubClass.class);
//         assertEquals(Set.of("superField"), superSet);
//         assertEquals(Set.of("subField"), subSet);
//         assertFalse(subSet.contains("superField"), "Subclass set must not contain superclass's excluded field");
//     }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("basicScenarios")
//     void addExcludedField_parameterized(Class<?> clazz, String fieldName, Set<String> expectedSet, String description) {
//         // The builder may already contain entries from previous arguments in this test method,
//         // so we create a fresh builder for each invocation.
//         WriteOptionsBuilder localBuilder = new WriteOptionsBuilder();
//         // Apply the field name (may be null)
//         localBuilder.addExcludedField(clazz, fieldName);
//         // For the "otherField" case we need the previous "myField" already present.
//         if (expectedSet.size() > 1) {
//             // add the first element manually to mimic the sequential calls in the JSON spec
//             localBuilder.addExcludedField(clazz, "myField");
//         }
//         WriteOptions options = localBuilder.build();
//         Set<String> actual = options.getExcludedFields(clazz);
//         assertEquals(expectedSet, actual);
//     }
}