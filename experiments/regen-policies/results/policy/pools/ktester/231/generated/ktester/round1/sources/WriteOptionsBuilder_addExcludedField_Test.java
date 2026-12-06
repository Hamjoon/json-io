package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.*;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addExcludedField_Test {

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
     * Verify that {@code addExcludedField(Class, String)} records the excluded field name
     * and that the field is omitted from the accessor list produced by the built
     * {@link WriteOptions}.
     */
    @Test
    void testAddExcludedFieldIsRecordedAndFieldIsOmitted() {
        WriteOptions opts = new WriteOptionsBuilder().addExcludedField(SimpleExample.class, "value").build();
        // The excluded field name should be present in the options.
        Set<String> excluded = opts.getExcludedFields(SimpleExample.class);
        assertNotNull(excluded, "Excluded fields set must not be null");
        assertTrue(excluded.contains("value"), "The field name 'value' should be recorded as excluded");
        // Because the only member of SimpleExample is the field 'value', the accessor list must be empty.
        List<Accessor> accessors = opts.getAccessorsForClass(SimpleExample.class);
        assertTrue(accessors.isEmpty(), "When a field is excluded and there is no getter, the accessor list should be empty");
    }

    /**
     * Verify that multiple calls to {@code addExcludedField} for the same class accumulate
     * the excluded field names.
     */
    @Test
    void testAddMultipleExcludedFieldsAccumulate() {
        WriteOptions opts = new WriteOptionsBuilder().addExcludedField(SimpleExample.class, "value").// a name that does not exist
        addExcludedField(// a name that does not exist
        SimpleExample.class, "nonexistent").build();
        Set<String> excluded = opts.getExcludedFields(SimpleExample.class);
        assertEquals(2, excluded.size(), "Both field names should be stored, even if one does not exist in the class");
        assertTrue(excluded.contains("value"));
        assertTrue(excluded.contains("nonexistent"));
    }

    /**
     * Ensure that exclusions are scoped to the supplied class and do not affect other classes.
     */
    @Test
    void testExclusionIsClassSpecific() {
        WriteOptions opts = new WriteOptionsBuilder().addExcludedField(SimpleExample.class, "value").addExcludedField(OtherExample.class, "value").build();
        // SimpleExample: field excluded → no accessor.
        List<Accessor> simpleAccessors = opts.getAccessorsForClass(SimpleExample.class);
        assertTrue(simpleAccessors.isEmpty(), "SimpleExample should have no accessors after its field is excluded");
        // OtherExample: field excluded as well, so also no accessor.
        List<Accessor> otherAccessors = opts.getAccessorsForClass(OtherExample.class);
        assertTrue(otherAccessors.isEmpty(), "OtherExample should have no accessors after its field is excluded");
    }

    /**
     * When a class has both a public field and a getter, excluding the field name should
     * leave the method accessor intact.
     */
    @Test
    void testExcludedFieldLeavesMethodAccessorWhenGetterExists() {
        // Example class defined in this test suite has a getter for 'value'.
        WriteOptions opts = new WriteOptionsBuilder().addExcludedField(Example.class, "value").build();
        // The field is excluded, but the getter method should still be present.
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        assertFalse(accessors.isEmpty(), "Accessor list should not be empty because the getter remains");
        // The remaining accessor for 'value' must be a method accessor.
        Accessor accessor = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Expected accessor for 'value' not found"));
        assertTrue(accessor.isMethod(), "After excluding the field, the accessor should be a method accessor");
    }

    /* --------------------------------------------------------------
     *  Group: addExcludedField - New class entry
     * -------------------------------------------------------------- */
    @Test
    void testAddExcludedField_NewClassEntry() {
        // First call for a class that has no prior excluded fields.
        WriteOptions opts = new WriteOptionsBuilder().addExcludedField(SampleClass.class, "secret").build();
        Set<String> excluded = opts.getExcludedFields(SampleClass.class);
        assertNotNull(excluded, "Excluded set must not be null");
        assertEquals(1, excluded.size(), "Exactly one field should be recorded");
        assertTrue(excluded.contains("secret"), "The field name 'secret' should be present");
    }

    /* --------------------------------------------------------------
     *  Group: addExcludedField - Multiple fields same class
     * -------------------------------------------------------------- */
    @Test
    void testAddExcludedField_MultipleFieldsSameClass() {
        // Two successive calls for the same class should accumulate.
        WriteOptions opts = new WriteOptionsBuilder().addExcludedField(SampleClass.class, "secret").addExcludedField(SampleClass.class, "password").build();
        Set<String> excluded = opts.getExcludedFields(SampleClass.class);
        assertNotNull(excluded, "Excluded set must not be null");
        assertEquals(2, excluded.size(), "Both field names should be stored");
        assertTrue(excluded.contains("secret"));
        assertTrue(excluded.contains("password"));
    }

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
