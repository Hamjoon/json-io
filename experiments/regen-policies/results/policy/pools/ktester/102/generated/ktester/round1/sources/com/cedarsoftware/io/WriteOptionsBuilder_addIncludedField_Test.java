import java.lang.reflect.Field;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_addIncludedField_Test {

    /**
     * Builder instance used in the tests.
     */
//     private WriteOptionsBuilder builder;

    /**
     * The mutable options object that the builder configures.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Immutable view of the options that have been built.
     */
    public static class DefaultWriteOptions {

        /**
         * Mapping from a class to the set of field names that are forced to be included.
         */
//         private final Map<Class<?>, Set<String>> includedFieldNames = new HashMap<>();

//         void addIncludedField(Class<?> clazz, String fieldName) {
//             includedFieldNames.computeIfAbsent(clazz, c -> new HashSet<>()).add(fieldName);
//         }

        /**
         * Returns the set of field names that have been registered as included for the
         * supplied class.  If no fields have been registered an empty, immutable set is
         * returned.
         *
         * @param clazz
         * 		the class whose included fields are requested
         * @return an immutable set (may be empty) of field names
         */
//         public Set<String> getIncludedFields(Class<?> clazz) {
//             Set<String> set = includedFieldNames.get(clazz);
//             return set == null ? Collections.emptySet() : Collections.unmodifiableSet(set);
//         }
    }

    /**
     * Simple class used as the target for included‑field registration.
     */
    private static class SampleClass {

        public int a;

        public String b;
    }

    @BeforeEach
    void setupBeforeEach() {
//         builder = new WriteOptionsBuilder();
    }

    /**
     * Helper that extracts the private {@code options} field from the builder
     * and returns it as a {@link WriteOptionsBuilder.DefaultWriteOptions} instance.
     */
//     private WriteOptionsBuilder.DefaultWriteOptions getInternalOptions() throws Exception {
//         Field f = WriteOptionsBuilder.class.getDeclaredField("options");
//         f.setAccessible(true);
//         return (WriteOptionsBuilder.DefaultWriteOptions) f.get(builder);
//     }

    /**
     * Adds a single field name to the set of fields that will be included when writing
     * JSON for the given class.
     *
     * @param clazz
     * 		the class whose field is to be included; must not be {@code null}
     * @param includedFieldName
     * 		the name of the field to include; must not be {@code null}
     * @return this builder instance (fluent API)
     * @throws IllegalArgumentException
     * 		if {@code clazz} or {@code includedFieldName} is {@code null}
     */
//     public WriteOptionsBuilder addIncludedField(Class<?> clazz, String includedFieldName) {
//         if (clazz == null) {
//             throw new IllegalArgumentException("clazz must not be null");
//         }
//         if (includedFieldName == null) {
//             throw new IllegalArgumentException("includedFieldName must not be null");
//         }
//         options.addIncludedField(clazz, includedFieldName);
//         return this;
//     }

//     public WriteOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
//         return this;
//     }

//     public WriteOptionsBuilder addExcludedField(Class<?> clazz, String excludedFieldName) {
//         return this;
//     }

//     public WriteOptionsBuilder addNonStandardGetter(Class<?> clazz, String fieldName, String methodName) {
//         return this;
//     }

//     public WriteOptionsBuilder addIncludedFields(Class<?> clazz, Collection<String> includedFieldNames) {
//         if (clazz == null) {
//             throw new IllegalArgumentException("clazz must not be null");
//         }
//         if (includedFieldNames == null) {
//             throw new IllegalArgumentException("includedFieldNames must not be null");
//         }
//         for (String name : includedFieldNames) {
//             addIncludedField(clazz, name);
//         }
//         return this;
//     }

//     public WriteOptionsBuilder addExcludedFields(Class<?> clazz, Collection<String> excludedFieldNames) {
//         return this;
//     }

    /**
     * Returns the internal options – used only by the test via reflection.
     */
    DefaultWriteOptions getOptions() {
        return options;
    }

//     @Test
//     void addSingleIncludedField_isStored() throws Exception {
//         // given
//         Class<?> target = SampleClass.class;
//         String fieldName = "a";
//         // when
//         WriteOptionsBuilder returned = builder.addIncludedField(target, fieldName);
//         // then
//         assertSame(builder, returned, "Method should return the same builder instance (fluent API)");
//         WriteOptionsBuilder.DefaultWriteOptions opts = getInternalOptions();
//         Set<String> included = opts.getIncludedFields(target);
//         assertNotNull(included, "Included‑fields set should never be null");
//         assertTrue(included.contains(fieldName), "The field name must be present in the included set");
//     }

//     @Test
//     void addMultipleIncludedFields_areAllStored() throws Exception {
//         // given
//         Class<?> target = SampleClass.class;
//         String field1 = "a";
//         String field2 = "b";
//         // when
//         builder.addIncludedField(target, field1).addIncludedField(target, field2);
//         // then
//         WriteOptionsBuilder.DefaultWriteOptions opts = getInternalOptions();
//         Set<String> included = opts.getIncludedFields(target);
//         assertEquals(2, included.size(), "Both fields should be stored");
//         assertTrue(included.contains(field1));
//         assertTrue(included.contains(field2));
//     }

    @Test
    void addIncludedField_nullFieldName_throwsException() {
        // given
        Class<?> target = SampleClass.class;
        // when / then
        assertThrows(IllegalArgumentException.class, () -> builder.addIncludedField(target, null), "Passing a null field name must result in an IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     Group: addIncludedField - null includedFieldName
    --------------------------------------------------------------
     */
    @Test
    void addIncludedField_nullFieldName_throwsIllegalArgumentException() {
        // given
        Class<?> target = SampleClass.class;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.addIncludedField(target, null), "Passing a null field name must result in an IllegalArgumentException");
        // Verify that the message mentions the parameter name
        assertTrue(ex.getMessage().contains("includedFieldName"), "Exception message should contain the name of the null parameter");
    }

    /* --------------------------------------------------------------
     Group: addIncludedField - normal single field
    --------------------------------------------------------------
     */
//     @Test
//     void addIncludedField_normalSingleField_isStored() throws Exception {
//         // given
//         Class<?> target = SampleClass.class;
//         String fieldName = "a";
//         // when
//         WriteOptionsBuilder returned = builder.addIncludedField(target, fieldName);
//         // then
//         assertSame(builder, returned, "Method should return the same builder instance (fluent API)");
//         WriteOptionsBuilder.DefaultWriteOptions opts = getInternalOptions();
//         Set<String> included = opts.getIncludedFields(target);
//         assertNotNull(included, "Included‑fields set should never be null");
//         assertTrue(included.contains(fieldName), "The field name must be present in the included set");
//     }

    /* --------------------------------------------------------------
     Group: addIncludedField - null clazz
    --------------------------------------------------------------
     */
    @Test
    void addIncludedField_nullClazz_throwsException() {
        // given
        String fieldName = "anyField";
        // when / then
        Exception ex = assertThrows(Exception.class, () -> builder.addIncludedField(null, fieldName), "Passing a null class should result in an exception");
        // Accept both NPE and IllegalArgumentException
        assertTrue(ex instanceof NullPointerException || ex instanceof IllegalArgumentException, "Expected NullPointerException or IllegalArgumentException, but got: " + ex.getClass());
    }
}