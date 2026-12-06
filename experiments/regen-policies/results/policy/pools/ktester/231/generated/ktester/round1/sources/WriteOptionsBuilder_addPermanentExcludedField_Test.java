package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentExcludedField_Test {

    /**
     * Keep track of classes that were added during a test so they can be cleaned up.
     */
    private final Set<Class<?>> classesToCleanup = new HashSet<>();

    /**
     * Simple POJO used for the tests.
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    class Other {

        public String name;
    }

    /* --------------------------------------------------------------------- */
    static class TestClassA {
    }

    static class TestClassB {
    }

    static class TestClassC {
    }

    static class EmptyFieldClass {
    }

    static class SpecialCharClass {
    }

    static class CaseClass {
    }

    static class IsolationClassA {
    }

    static class IsolationClassB {
    }

    /**
     * Ensure that any permanent exclusion added by a previous test does not leak into the next one.
     * The {@code BASE_EXCLUDED_FIELD_NAMES} map is package‑private, so we can clear the entry directly.
     */
    @AfterEach
    void cleanup() {
        // Remove the entry for Example (if present) so that other tests start with a clean state.
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.remove(Example.class);
        if (set != null) {
            set.clear();
        }
    }

    @Test
    void testAddPermanentExcludedField() {
        // 1️⃣ Verify that, by default, the field "value" is *included* (i.e., an accessor exists).
        WriteOptions before = new WriteOptionsBuilder().build();
        List<Accessor> preAccessors = before.getAccessorsForClass(Example.class);
        boolean preHasValue = preAccessors.stream().anyMatch(a -> "value".equals(a.getActualFieldName()));
        assertTrue(preHasValue, "Before adding a permanent exclusion the accessor for 'value' should exist.");
        // 2️⃣ Add a permanent exclusion for the field "value" on Example.class.
        WriteOptionsBuilder.addPermanentExcludedField(Example.class, "value");
        // 3️⃣ Build a fresh WriteOptions instance and verify that the accessor is now gone.
        WriteOptions after = new WriteOptionsBuilder().build();
        List<Accessor> postAccessors = after.getAccessorsForClass(Example.class);
        boolean postHasValue = postAccessors.stream().anyMatch(a -> "value".equals(a.getActualFieldName()));
        assertFalse(postHasValue, "After adding a permanent exclusion the accessor for 'value' should be omitted.");
    }

    @Test
    void testPermanentExclusionIsGlobalAcrossBuilders() {
        // Add exclusion for a different class to prove the global nature of the static map.
        class Other {

            public String name;
        }
        // No exclusion initially – accessor should be present.
        WriteOptions opts1 = new WriteOptionsBuilder().build();
        boolean hasName = opts1.getAccessorsForClass(Other.class).stream().anyMatch(a -> "name".equals(a.getActualFieldName()));
        assertTrue(hasName, "Accessor for Other.name should exist before exclusion.");
        // Add permanent exclusion.
        WriteOptionsBuilder.addPermanentExcludedField(Other.class, "name");
        // New builder must respect the exclusion.
        WriteOptions opts2 = new WriteOptionsBuilder().build();
        boolean hasNameAfter = opts2.getAccessorsForClass(Other.class).stream().anyMatch(a -> "name".equals(a.getActualFieldName()));
        assertFalse(hasNameAfter, "Accessor for Other.name should be omitted after permanent exclusion.");
        // Clean up the static map entry for Other to avoid side effects on other tests.
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.remove(Other.class);
        if (set != null) {
            set.clear();
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentExcludedField_NewClass_CreatesSetAndAddsField() {
        WriteOptionsBuilder.addPermanentExcludedField(TestClassA.class, "secretField");
        classesToCleanup.add(TestClassA.class);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(TestClassA.class);
        assertNotNull(set, "Map should contain an entry for TestClassA");
        assertTrue(set.contains("secretField"), "Set should contain the added field name");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentExcludedField_ExistingClass_FirstInsertion() {
        WriteOptionsBuilder.addPermanentExcludedField(TestClassB.class, "firstField");
        classesToCleanup.add(TestClassB.class);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(TestClassB.class);
        assertNotNull(set);
        assertEquals(1, set.size());
        assertTrue(set.contains("firstField"));
    }

    @Test
    void addPermanentExcludedField_ExistingClass_SecondInsertionAddsNewField() {
        // first insertion (setup)
        WriteOptionsBuilder.addPermanentExcludedField(TestClassB.class, "firstField");
        // second insertion
        WriteOptionsBuilder.addPermanentExcludedField(TestClassB.class, "secondField");
        classesToCleanup.add(TestClassB.class);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(TestClassB.class);
        assertNotNull(set);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("firstField", "secondField")));
    }

    @Test
    void addPermanentExcludedField_ExistingClass_DuplicateInsertionIgnored() {
        // populate with two distinct fields
        WriteOptionsBuilder.addPermanentExcludedField(TestClassB.class, "firstField");
        WriteOptionsBuilder.addPermanentExcludedField(TestClassB.class, "secondField");
        // attempt to add a duplicate
        WriteOptionsBuilder.addPermanentExcludedField(TestClassB.class, "firstField");
        classesToCleanup.add(TestClassB.class);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(TestClassB.class);
        assertNotNull(set);
        assertEquals(2, set.size(), "Set size must remain unchanged when adding a duplicate");
        assertTrue(set.containsAll(Arrays.asList("firstField", "secondField")));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentExcludedField_NullClass_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentExcludedField(null, "anyField"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentExcludedField_NullFieldName_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentExcludedField(TestClassC.class, null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentExcludedField_EmptyFieldName_Stored() {
        WriteOptionsBuilder.addPermanentExcludedField(EmptyFieldClass.class, "");
        classesToCleanup.add(EmptyFieldClass.class);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(EmptyFieldClass.class);
        assertNotNull(set);
        assertTrue(set.contains(""), "Empty string should be present in the set");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentExcludedField_SpecialCharacters_Stored() {
        String special = "field_!@#$%^&*()_+";
        WriteOptionsBuilder.addPermanentExcludedField(SpecialCharClass.class, special);
        classesToCleanup.add(SpecialCharClass.class);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(SpecialCharClass.class);
        assertNotNull(set);
        assertTrue(set.contains(special), "Special character field name should be stored");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentExcludedField_CaseSensitivity_DistinctEntries() {
        WriteOptionsBuilder.addPermanentExcludedField(CaseClass.class, "myField");
        WriteOptionsBuilder.addPermanentExcludedField(CaseClass.class, "MyField");
        classesToCleanup.add(CaseClass.class);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(CaseClass.class);
        assertNotNull(set);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("myField", "MyField")));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentExcludedField_PrimitiveClassKey_Stored() {
        WriteOptionsBuilder.addPermanentExcludedField(int.class, "primitiveField");
        classesToCleanup.add(int.class);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(int.class);
        assertNotNull(set);
        assertTrue(set.contains("primitiveField"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentExcludedField_ArrayClassKey_Stored() {
        WriteOptionsBuilder.addPermanentExcludedField(String[].class, "arrayField");
        classesToCleanup.add(String[].class);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(String[].class);
        assertNotNull(set);
        assertTrue(set.contains("arrayField"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentExcludedField_IsolationBetweenClasses() {
        WriteOptionsBuilder.addPermanentExcludedField(IsolationClassA.class, "fieldA");
        WriteOptionsBuilder.addPermanentExcludedField(IsolationClassB.class, "fieldB");
        classesToCleanup.add(IsolationClassA.class);
        classesToCleanup.add(IsolationClassB.class);
        Set<String> setA = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(IsolationClassA.class);
        Set<String> setB = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(IsolationClassB.class);
        assertNotNull(setA);
        assertNotNull(setB);
        assertTrue(setA.contains("fieldA"));
        assertFalse(setA.contains("fieldB"));
        assertTrue(setB.contains("fieldB"));
        assertFalse(setB.contains("fieldA"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentExcludedField_BothParametersNull_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentExcludedField(null, null));
    }
}