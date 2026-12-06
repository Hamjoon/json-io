package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNotImportedField_Test {

    /**
     * Holds a reference to the private static map inside {@link ReadOptionsBuilder}.
     */
    private static Map<Class<?>, Set<String>> baseNotImportedFields;

    /**
     * A simple class used only for testing purposes.
     */
    private static final class Dummy {
    }

    class First {
    }

    class Second {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field BASE_NOT_IMPORTED_FIELDS via reflection once.
        Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        f.setAccessible(true);
        // The field is static, so the instance argument is null.
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) f.get(null);
        baseNotImportedFields = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseNotImportedFields.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid side‑effects on other tests.
        baseNotImportedFields.clear();
    }

    /**
     * Provider for normal insertion scenarios.
     */
    private static Stream<Arguments> normalInsertionProvider() {
        return Stream.of(// 1. First insertion for String class
        Arguments.of(String.class, "myField", Set.of("myField"), 1), // 2. Second insertion for same String class (different field)
        Arguments.of(String.class, "anotherField", Set.of("myField", "anotherField"), 1), // 3. Duplicate field for String class – set should stay unchanged
        Arguments.of(String.class, "myField", Set.of("myField", "anotherField"), 1), // 6. First insertion for ArrayList class
        Arguments.of(ArrayList.class, "size", Set.of("size"), 1), // 7. Empty string field name for Integer class
        Arguments.of(Integer.class, "", Set.of(""), 1), // 8. Whitespace field name for Boolean class
        Arguments.of(Boolean.class, " ", Set.of(" "), 1), // 9. First insertion for HashMap class
        Arguments.of(HashMap.class, "firstField", Set.of("firstField"), 1), // 10. Second insertion for same HashMap class
        Arguments.of(HashMap.class, "secondField", Set.of("firstField", "secondField"), 1), // 11. Array class (String[])
        Arguments.of(String[].class, "length", Set.of("length"), 1), // 13. Interface type List
        Arguments.of(List.class, "size", Set.of("size"), 1), // 14. Subclass ArrayList after List entry – ensure independence
        Arguments.of(ArrayList.class, "capacity", Set.of("capacity"), // map now has List and ArrayList entries
        2));
    }

    private static Stream<Arguments> nullClassProvider() {
        return Stream.of(Arguments.of(null, "someField"));
    }

    private static Stream<Arguments> nullFieldProvider() {
        return Stream.of(Arguments.of(Date.class, null));
    }

    @Test
    void addPermanentNotImportedField_ShouldStoreFieldNameForClass() {
        // GIVEN
        Class<?> targetClass = Dummy.class;
        String fieldName = "someField";
        // WHEN
        ReadOptionsBuilder.addPermanentNotImportedField(targetClass, fieldName);
        // THEN
        assertTrue(baseNotImportedFields.containsKey(targetClass), "The map should contain an entry for the target class.");
        Set<String> fields = baseNotImportedFields.get(targetClass);
        assertNotNull(fields, "The set of fields for the class should not be null.");
        assertEquals(1, fields.size(), "Exactly one field name should have been stored.");
        assertTrue(fields.contains(fieldName), "The stored set should contain the added field name.");
    }

    @Test
    void addPermanentNotImportedField_ShouldNotCreateDuplicateEntries() {
        // GIVEN
        Class<?> targetClass = Dummy.class;
        String fieldName = "duplicateField";
        // WHEN – add the same field twice
        ReadOptionsBuilder.addPermanentNotImportedField(targetClass, fieldName);
        ReadOptionsBuilder.addPermanentNotImportedField(targetClass, fieldName);
        // THEN – the underlying Set must still contain only one entry
        assertTrue(baseNotImportedFields.containsKey(targetClass));
        Set<String> fields = baseNotImportedFields.get(targetClass);
        assertNotNull(fields);
        assertEquals(1, fields.size(), "Adding the same field name twice must not create duplicate entries.");
        assertTrue(fields.contains(fieldName));
    }

    @Test
    void addPermanentNotImportedField_ShouldHandleMultipleClassesIndependently() {
        // GIVEN
        class First {
        }
        class Second {
        }
        // WHEN
        ReadOptionsBuilder.addPermanentNotImportedField(First.class, "firstField");
        ReadOptionsBuilder.addPermanentNotImportedField(Second.class, "secondField");
        // THEN
        assertEquals(2, baseNotImportedFields.size(), "Two distinct classes should result in two map entries.");
        Set<String> firstSet = baseNotImportedFields.get(First.class);
        Set<String> secondSet = baseNotImportedFields.get(Second.class);
        assertNotNull(firstSet);
        assertNotNull(secondSet);
        assertTrue(firstSet.contains("firstField"));
        assertTrue(secondSet.contains("secondField"));
    }

    /**
     * Normal insertions (no exception expected). After each call we verify that the map
     * contains the expected entry and that the set size matches the number of distinct
     * field names added for that class.
     */
    @ParameterizedTest(name = "[{index}] class={0}, field=\"{1}\"")
    @MethodSource("normalInsertionProvider")
    void addPermanentNotImportedField_NormalInsertions(Class<?> clazz, String fieldName, Set<String> expectedSet, int expectedMapSize) {
        // WHEN
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName);
        // THEN
        assertEquals(expectedMapSize, baseNotImportedFields.size(), "Map size after insertion should match expectation.");
        Set<String> actualSet = baseNotImportedFields.get(clazz);
        assertNotNull(actualSet, "Set for the class must exist.");
        assertEquals(expectedSet, actualSet, "Stored set should contain exactly the expected field names.");
    }

    /**
     * Tests that passing a {@code null} class argument results in a {@link NullPointerException}.
     */
    @ParameterizedTest(name = "[{index}] null class, field=\"{1}\"")
    @MethodSource("nullClassProvider")
    void addPermanentNotImportedField_NullClass_ThrowsNPE(Class<?> clazz, String fieldName) {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName), "Calling with a null class should throw NullPointerException");
    }

    /**
     * Tests that passing a {@code null} field name results in a {@link NullPointerException}
     * because the underlying {@code Set} rejects null elements.
     */
    @ParameterizedTest(name = "[{index}] class={0}, null field")
    @MethodSource("nullFieldProvider")
    void addPermanentNotImportedField_NullField_ThrowsNPE(Class<?> clazz, String fieldName) {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName), "Calling with a null field name should throw NullPointerException");
    }

    /**
     * After a series of insertions for distinct classes, verify the map size matches the number
     * of distinct class keys.
     */
    @Test
    void addPermanentNotImportedField_MultipleDistinctClasses_MapSizeVerification() {
        // Insert for several distinct classes (order mirrors the JSON description)
        ReadOptionsBuilder.addPermanentNotImportedField(String.class, "myField");
        ReadOptionsBuilder.addPermanentNotImportedField(String.class, "anotherField");
        ReadOptionsBuilder.addPermanentNotImportedField(ArrayList.class, "size");
        ReadOptionsBuilder.addPermanentNotImportedField(HashMap.class, "firstField");
        ReadOptionsBuilder.addPermanentNotImportedField(HashMap.class, "secondField");
        ReadOptionsBuilder.addPermanentNotImportedField(String[].class, "length");
        ReadOptionsBuilder.addPermanentNotImportedField(LinkedList.class, "node");
        // Expected distinct classes: String, ArrayList, HashMap, String[], LinkedList => 5
        assertEquals(5, baseNotImportedFields.size(), "Map size should be exactly the number of distinct classes inserted.");
    }

    /**
     * Verifies that the Set implementation created by {@code ConcurrentHashMap.newKeySet()}
     * is a {@code ConcurrentHashMap$KeySetView}, confirming its concurrent nature.
     */
    @Test
    void addPermanentNotImportedField_SetImplementationIsConcurrentKeySetView() {
        // WHEN
        ReadOptionsBuilder.addPermanentNotImportedField(ConcurrentHashMap.class, "keySet");
        // THEN
        Set<String> set = baseNotImportedFields.get(ConcurrentHashMap.class);
        assertNotNull(set, "Set must be present for ConcurrentHashMap class.");
        // The concrete class name varies by JDK version but is always a nested class of ConcurrentHashMap.
        String className = set.getClass().getName();
        assertTrue(className.contains("ConcurrentHashMap$KeySetView"), "Set implementation should be a ConcurrentHashMap$KeySetView, but was: " + className);
    }
}
