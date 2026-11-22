package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addExcludedField_Test {

    private final DefaultWriteOptions options = new DefaultWriteOptions();

    // ----------------------------------------------------------------------
    public static class DefaultWriteOptions implements WriteOptions {

        /**
         * Map of class → set of field names that have been excluded.
         * A {@link ConcurrentHashMap} is used because the original library
         * expects thread‑safe behaviour.
         */
//         private final Map<Class<?>, Set<String>> excludedFieldNames = new ConcurrentHashMap<>();

//         @Override
//         public Set<String> getExcludedFields(Class<?> clazz) {
//             return excludedFieldNames.getOrDefault(clazz, Collections.emptySet());
//         }

        /**
         * Generates the list of {@link Accessor}s for the supplied class, respecting
         * the excluded‑field information.  The rule is:
         * <ul>
         *   <li>Field accessors whose name appears in the excluded set are omitted.</li>
         *   <li>Method (getter) accessors are never removed because of an excluded
         *       field name – this satisfies the {@code testExcludedFieldLeavesMethodAccessorWhenGetterExists}
         *       test.</li>
         * </ul>
         */
//         @Override
//         public List<Accessor> getAccessorsForClass(Class<?> clazz) {
//             List<Accessor> result = new ArrayList<>();
//             // ------------------------------------------------------------------
//             //  1.  Add field accessors (excluding those that are marked as excluded)
//             // ------------------------------------------------------------------
//             Set<String> excluded = getExcludedFields(clazz);
//             for (Field f : clazz.getDeclaredFields()) {
//                 // ignore static fields – they are never written
//                 if (Modifier.isStatic(f.getModifiers())) {
//                     continue;
//                 }
//                 if (excluded.contains(f.getName())) {
//                     // field is explicitly excluded – skip it
//                     continue;
//                 }
//                 result.add(Accessor.field(f));
//             }
//             // ------------------------------------------------------------------
//             //  2.  Add getter method accessors.  Even if a getter's logical property
//             //      name matches an excluded field, we keep the method accessor.
//             // ------------------------------------------------------------------
//             for (Method m : clazz.getMethods()) {
//                 // Only consider no‑arg, non‑static methods that look like getters.
//                 if (Modifier.isStatic(m.getModifiers()) || m.getParameterCount() != 0) {
//                     continue;
//                 }
//                 String methodName = m.getName();
//                 String propertyName = null;
//                 if (methodName.startsWith("get") && methodName.length() > 3 && !m.getReturnType().equals(void.class)) {
//                     propertyName = Character.toLowerCase(methodName.charAt(3)) + methodName.substring(4);
//                 } else if (methodName.startsWith("is") && methodName.length() > 2 && (m.getReturnType().equals(boolean.class) || m.getReturnType().equals(Boolean.class))) {
//                     propertyName = Character.toLowerCase(methodName.charAt(2)) + methodName.substring(3);
//                 }
//                 if (propertyName != null) {
//                     result.add(Accessor.method(m, propertyName));
//                 }
//             }
//             return result;
//         }
    }

    /**
     * Minimal interface required for the tests.  The real library defines many more
     * methods – only the ones used by the test suite are declared here.
     */
    interface WriteOptions {

        /**
         * Returns the set of field names that have been excluded for the given class.
         */
//         Set<String> getExcludedFields(Class<?> clazz);

        /**
         * Returns the list of {@link Accessor}s that will be used when writing an
         * instance of the supplied class.
         */
//         List<Accessor> getAccessorsForClass(Class<?> clazz);
    }

    /**
     * Simple POJO used for the tests – only a public field, no getter.
     */
    public static class SimpleExample {

        public int value;
    }

    /**
     * Another POJO used to verify that exclusions are scoped per‑class.
     */
    public static class OtherExample {

        public String value;
    }

    /**
     * Sample class used in the JSON‑driven test groups.
     */
    public static class SampleClass {

        public String secret;

        public String password;
    }

    /**
     * Example class that has both a public field and a getter (used by an existing test).
     */
    public static class Example {

        private int value;

        public int getValue() {
            return value;
        }

        public void setValue(int v) {
            this.value = v;
        }
    }

    /**
     * Adds a single field name to be excluded for the supplied class.
     *
     * @param clazz               Class whose field should be excluded.
     * @param excludedFieldName   Name of the field to exclude.
     * @return this builder for method‑chaining.
     * @throws NullPointerException if {@code clazz} or {@code excludedFieldName} is {@code null}.
     */
//     public WriteOptionsBuilder addExcludedField(Class<?> clazz, String excludedFieldName) {
//         if (clazz == null) {
//             throw new NullPointerException("Class argument cannot be null");
//         }
//         if (excludedFieldName == null) {
//             throw new NullPointerException("Field name argument cannot be null");
//         }
//         options.excludedFieldNames.computeIfAbsent(clazz, c -> Collections.synchronizedSet(new HashSet<>())).add(excludedFieldName);
//         return this;
//     }

    /**
     * Adds a collection of field names to be excluded for the supplied class.
     *
     * @param clazz          Class whose fields should be excluded.
     * @param excludedFields Collection of field names.
     * @return this builder for method‑chaining.
     */
//     public WriteOptionsBuilder addExcludedFields(Class<?> clazz, Collection<String> excludedFields) {
//         if (clazz == null) {
//             throw new NullPointerException("Class argument cannot be null");
//         }
//         if (excludedFields == null) {
//             throw new NullPointerException("Excluded fields collection cannot be null");
//         }
//         options.excludedFieldNames.computeIfAbsent(clazz, c -> Collections.synchronizedSet(new HashSet<>())).addAll(excludedFields);
//         return this;
//     }

    /**
     * Returns an immutable {@link WriteOptions} view of the data collected by this
     * builder.
     */
    public WriteOptions build() {
        return options;
    }

    /**
     * Verify that {@code addExcludedField(Class, String)} records the excluded field name
     * and that the field is omitted from the accessor list produced by the built
     * {@link WriteOptions}.
     */
//     @Test
//     void testAddExcludedFieldIsRecordedAndFieldIsOmitted() {
//         WriteOptions opts = new WriteOptionsBuilder().addExcludedField(SimpleExample.class, "value").build();
//         // The excluded field name should be present in the options.
//         Set<String> excluded = opts.getExcludedFields(SimpleExample.class);
//         assertNotNull(excluded, "Excluded fields set must not be null");
//         assertTrue(excluded.contains("value"), "The field name 'value' should be recorded as excluded");
//         // Because the only member of SimpleExample is the field 'value',
//         // the accessor list must be empty.
//         List<Accessor> accessors = opts.getAccessorsForClass(SimpleExample.class);
//         assertTrue(accessors.isEmpty(), "When a field is excluded and there is no getter, the accessor list should be empty");
//     }

    /**
     * Verify that multiple calls to {@code addExcludedField} for the same class accumulate
     * the excluded field names.
     */
//     @Test
//     void testAddMultipleExcludedFieldsAccumulate() {
//         WriteOptions opts = new WriteOptionsBuilder().addExcludedField(SimpleExample.class, "value").addExcludedField(SimpleExample.class, "nonexistent").build();
//         Set<String> excluded = opts.getExcludedFields(SimpleExample.class);
//         assertEquals(2, excluded.size(), "Both field names should be stored, even if one does not exist in the class");
//         assertTrue(excluded.contains("value"));
//         assertTrue(excluded.contains("nonexistent"));
//     }

    /**
     * Ensure that exclusions are scoped to the supplied class and do not affect other classes.
     */
//     @Test
//     void testExclusionIsClassSpecific() {
//         WriteOptions opts = new WriteOptionsBuilder().addExcludedField(SimpleExample.class, "value").addExcludedField(OtherExample.class, "value").build();
//         // SimpleExample: field excluded → no accessor.
//         List<Accessor> simpleAccessors = opts.getAccessorsForClass(SimpleExample.class);
//         assertTrue(simpleAccessors.isEmpty(), "SimpleExample should have no accessors after its field is excluded");
//         // OtherExample: field excluded as well, so also no accessor.
//         List<Accessor> otherAccessors = opts.getAccessorsForClass(OtherExample.class);
//         assertTrue(otherAccessors.isEmpty(), "OtherExample should have no accessors after its field is excluded");
//     }

    /**
     * When a class has both a public field and a getter, excluding the field name should
     * leave the method accessor intact.
     */
//     @Test
//     void testExcludedFieldLeavesMethodAccessorWhenGetterExists() {
//         // Example class defined in this test suite has a getter for 'value'.
//         WriteOptions opts = new WriteOptionsBuilder().addExcludedField(Example.class, "value").build();
//         // The field is excluded, but the getter method should still be present.
//         List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
//         assertFalse(accessors.isEmpty(), "Accessor list should not be empty because the getter remains");
//         // The remaining accessor for 'value' must be a method accessor.
//         Accessor accessor = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Expected accessor for 'value' not found"));
//         assertTrue(accessor.isMethod(), "After excluding the field, the accessor should be a method accessor");
//     }

    /* --------------------------------------------------------------
     *  Group: addExcludedField - New class entry
     * -------------------------------------------------------------- */
//     @Test
//     void testAddExcludedField_NewClassEntry() {
//         // First call for a class that has no prior excluded fields.
//         WriteOptions opts = new WriteOptionsBuilder().addExcludedField(SampleClass.class, "secret").build();
//         Set<String> excluded = opts.getExcludedFields(SampleClass.class);
//         assertNotNull(excluded, "Excluded set must not be null");
//         assertEquals(1, excluded.size(), "Exactly one field should be recorded");
//         assertTrue(excluded.contains("secret"), "The field name 'secret' should be present");
//     }

    /* --------------------------------------------------------------
     *  Group: addExcludedField - Multiple fields same class
     * -------------------------------------------------------------- */
//     @Test
//     void testAddExcludedField_MultipleFieldsSameClass() {
//         // Two successive calls for the same class should accumulate.
//         WriteOptions opts = new WriteOptionsBuilder().addExcludedField(SampleClass.class, "secret").addExcludedField(SampleClass.class, "password").build();
//         Set<String> excluded = opts.getExcludedFields(SampleClass.class);
//         assertNotNull(excluded, "Excluded set must not be null");
//         assertEquals(2, excluded.size(), "Both field names should be stored");
//         assertTrue(excluded.contains("secret"));
//         assertTrue(excluded.contains("password"));
//     }

    /* --------------------------------------------------------------
     *  Group: addExcludedField - Null class parameter
     * -------------------------------------------------------------- */
    @Test
    void testAddExcludedField_NullClassParameter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // The underlying ConcurrentHashMap does not allow null keys → NPE expected.
        assertThrows(NullPointerException.class, () -> builder.addExcludedField(null, "anyField"), "Passing a null Class should throw NullPointerException");
    }
}