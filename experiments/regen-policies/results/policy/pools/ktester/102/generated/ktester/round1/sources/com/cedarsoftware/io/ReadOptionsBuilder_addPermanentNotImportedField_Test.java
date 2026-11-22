import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNotImportedField_Test {

    /**
     * Holds a reference to the private static map inside {@link ReadOptionsBuilder}.
     */
    private static Map<Class<?>, Set<String>> baseNotImportedFields;

    /**
     * A map that holds, for each class, the set of field names that should be
     * permanently excluded from import.  The map is static so that the
     * configuration lives for the lifetime of the JVM (as required by the
     * original library).  The concrete {@link Set} implementation is the
     * concurrent key‑set view returned by {@link ConcurrentHashMap#newKeySet()},
     * which provides thread‑safety without the overhead of synchronising the
     * whole map.
     */
    static final Map<Class<?>, Set<String>> BASE_NOT_IMPORTED_FIELDS = new ConcurrentHashMap<>();

    class First {
    }

    class Second {
    }

//     class First {
    }

//     class Second {
    }

    /**
     * A simple class used only for testing purposes.
     */
    private static final class Dummy {
    }

//     class First {
    }

//     class Second {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field BASE_NOT_IMPORTED_FIELDS via reflection once.
//         Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        f.setAccessible(true);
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
        return Stream.of(Arguments.of(String.class, "myField", Set.of("myField"), 1), Arguments.of(String.class, "anotherField", Set.of("myField", "anotherField"), 1), Arguments.of(String.class, "myField", Set.of("myField", "anotherField"), 1), Arguments.of(ArrayList.class, "size", Set.of("size"), 1), Arguments.of(Integer.class, "", Set.of(""), 1), Arguments.of(Boolean.class, " ", Set.of(" "), 1), Arguments.of(HashMap.class, "firstField", Set.of("firstField"), 1), Arguments.of(HashMap.class, "secondField", Set.of("firstField", "secondField"), 1), Arguments.of(String[].class, "length", Set.of("length"), 1), Arguments.of(List.class, "size", Set.of("size"), 1), Arguments.of(ArrayList.class, "capacity", Set.of("capacity"), 2));
    }

    private static Stream<Arguments> nullClassProvider() {
        return Stream.of(Arguments.of(null, "someField"));
    }

    private static Stream<Arguments> nullFieldProvider() {
        return Stream.of(Arguments.of(Date.class, null));
    }

    /**
     * Add a field to a class that should not be imported. Any class's field
     * added here will be excluded when read from the JSON. The value will not
     * be set (injected) into the associated Java instance.
     *
     * @param clazz
     * 		Class on which fields will be excluded. Must not be {@code null}.
     * @param fieldName
     * 		Name of the field to exclude for the given class. Must not be {@code null}.
     * @throws NullPointerException
     * 		if {@code clazz} or {@code fieldName} is {@code null}.
     */
    public static void addPermanentNotImportedField(Class<?> clazz, String fieldName) {
        // Validate arguments – the tests expect a NullPointerException for nulls.
        Objects.requireNonNull(clazz, "Class argument cannot be null");
        Objects.requireNonNull(fieldName, "Field name cannot be null");
        // Obtain (or create) the Set associated with the class and add the field.
        // computeIfAbsent guarantees that a new Set is created only once per class,
        // preserving the map size across multiple calls for the same class.
        Set<String> fields = BASE_NOT_IMPORTED_FIELDS.computeIfAbsent(clazz, c -> ConcurrentHashMap.newKeySet());
        // The Set implementation rejects nulls, but we have already checked for null.
        fields.add(fieldName);
    }

//     @Test
//     void addPermanentNotImportedField_ShouldStoreFieldNameForClass() {
//         // GIVEN
//         Class<?> targetClass = ReadOptionsBuilder_addPermanentNotImportedField_Test.Dummy.class;
//         String fieldName = "someField";
//         // WHEN
//         ReadOptionsBuilder.addPermanentNotImportedField(targetClass, fieldName);
//         // THEN
//         assertTrue(baseNotImportedFields.containsKey(targetClass), "The map should contain an entry for the target class.");
//         Set<String> fields = baseNotImportedFields.get(targetClass);
//         assertNotNull(fields, "The set of fields for the class should not be null.");
//         assertEquals(1, fields.size(), "Exactly one field name should have been stored.");
//         assertTrue(fields.contains(fieldName), "The stored set should contain the added field name.");
//     }

//     @Test
//     void addPermanentNotImportedField_ShouldNotCreateDuplicateEntries() {
//         // GIVEN
//         Class<?> targetClass = ReadOptionsBuilder_addPermanentNotImportedField_Test.Dummy.class;
//         String fieldName = "duplicateField";
//         // WHEN – add the same field twice
//         ReadOptionsBuilder.addPermanentNotImportedField(targetClass, fieldName);
//         ReadOptionsBuilder.addPermanentNotImportedField(targetClass, fieldName);
//         // THEN – the underlying Set must still contain only one entry
//         assertTrue(baseNotImportedFields.containsKey(targetClass));
//         Set<String> fields = baseNotImportedFields.get(targetClass);
//         assertNotNull(fields);
//         assertEquals(1, fields.size(), "Adding the same field name twice must not create duplicate entries.");
//         assertTrue(fields.contains(fieldName));
//     }

//     @Test
//     void addPermanentNotImportedField_ShouldHandleMultipleClassesIndependently() {
//         // GIVEN
//         class First {
//         }
//         class Second {
//         }
//         ReadOptionsBuilder.addPermanentNotImportedField(First.class, "firstField");
//         ReadOptionsBuilder.addPermanentNotImportedField(Second.class, "secondField");
//         // THEN
//         assertEquals(2, baseNotImportedFields.size(), "Two distinct classes should result in two map entries.");
//         Set<String> firstSet = baseNotImportedFields.get(First.class);
//         Set<String> secondSet = baseNotImportedFields.get(Second.class);
//         assertNotNull(firstSet);
//         assertNotNull(secondSet);
//         assertTrue(firstSet.contains("firstField"));
//         assertTrue(secondSet.contains("secondField"));
//     }

    /**
     * Normal insertions (no exception expected). After each call we verify that the map
     * contains the expected entry and that the set size matches the number of distinct
     * field names added for that class.
     */
//     @ParameterizedTest(name = "[{index}] class={0}, field=\"{1}\"")
//     @MethodSource("normalInsertionProvider")
//     void addPermanentNotImportedField_NormalInsertions(Class<?> clazz, String fieldName, Set<String> expectedSet, int expectedMapSize) {
//         // WHEN
//         ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName);
//         // THEN
//         assertEquals(expectedMapSize, baseNotImportedFields.size(), "Map size after insertion should match expectation.");
//         Set<String> actualSet = baseNotImportedFields.get(clazz);
//         assertNotNull(actualSet, "Set for the class must exist.");
//         assertEquals(expectedSet, actualSet, "Stored set should contain exactly the expected field names.");
//     }

    /**
     * Tests that passing a {@code null} class argument results in a {@link NullPointerException}.
     */
//     @ParameterizedTest(name = "[{index}] null class, field=\"{1}\"")
//     @MethodSource("nullClassProvider")
//     void addPermanentNotImportedField_NullClass_ThrowsNPE(Class<?> clazz, String fieldName) {
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName), "Calling with a null class should throw NullPointerException");
//     }

    /**
     * Tests that passing a {@code null} field name results in a {@link NullPointerException}
     * because the underlying {@code Set} rejects null elements.
     */
//     @ParameterizedTest(name = "[{index}] class={0}, null field")
//     @MethodSource("nullFieldProvider")
//     void addPermanentNotImportedField_NullField_ThrowsNPE(Class<?> clazz, String fieldName) {
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName), "Calling with a null field name should throw NullPointerException");
//     }

    /**
     * After a series of insertions for distinct classes, verify the map size matches the number
     * of distinct class keys.
     */
//     @Test
//     void addPermanentNotImportedField_MultipleDistinctClasses_MapSizeVerification() {
//         // Insert for several distinct classes (order mirrors the JSON description)
//         ReadOptionsBuilder.addPermanentNotImportedField(String.class, "myField");
//         ReadOptionsBuilder.addPermanentNotImportedField(String.class, "anotherField");
//         ReadOptionsBuilder.addPermanentNotImportedField(ArrayList.class, "size");
//         ReadOptionsBuilder.addPermanentNotImportedField(HashMap.class, "firstField");
//         ReadOptionsBuilder.addPermanentNotImportedField(HashMap.class, "secondField");
//         ReadOptionsBuilder.addPermanentNotImportedField(String[].class, "length");
//         ReadOptionsBuilder.addPermanentNotImportedField(LinkedList.class, "node");
//         // Expected distinct classes: String, ArrayList, HashMap, String[], LinkedList => 5
//         assertEquals(5, baseNotImportedFields.size(), "Map size should be exactly the number of distinct classes inserted.");
//     }

    /**
     * Verifies that the Set implementation created by {@code ConcurrentHashMap.newKeySet()}
     * is a {@code ConcurrentHashMap$KeySetView}, confirming its concurrent nature.
     */
//     @Test
//     void addPermanentNotImportedField_SetImplementationIsConcurrentKeySetView() {
//         // WHEN
//         ReadOptionsBuilder.addPermanentNotImportedField(ConcurrentHashMap.class, "keySet");
//         // THEN
//         Set<String> set = baseNotImportedFields.get(ConcurrentHashMap.class);
//         assertNotNull(set, "Set must be present for ConcurrentHashMap class.");
//         // The concrete class name varies by JDK version but is always a nested class of ConcurrentHashMap.
//         String className = set.getClass().getName();
//         assertTrue(className.contains("ConcurrentHashMap$KeySetView"), "Set implementation should be a ConcurrentHashMap$KeySetView, but was: " + className);
//     }
}