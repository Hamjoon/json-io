package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNonReferenceableClass_Test {

    /**
     * Holds a reference to the private static field {@code BASE_NON_REFS} of {@link ReadOptionsBuilder}.
     */
    private static Field baseNonRefsField;

    /**
     * The actual Set instance used by {@code ReadOptionsBuilder.BASE_NON_REFS}.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> baseNonRefs;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field via reflection once for the whole test class.
        baseNonRefsField = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseNonRefs.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        baseNonRefs.clear();
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        // Reset accessibility (good practice, not strictly required).
        baseNonRefsField.setAccessible(false);
    }

    /**
     * Supplies a stream of class objects for the parameterized test above.
     *
     * @return stream of classes: String, int (primitive), String[] (array), List (interface)
     */
    private static Stream<Class<?>> provideVariousClasses() {
        return Stream.of(String.class, int.class, String[].class, List.class);
    }

    @Test
    void addPermanentNonReferenceableClass_ShouldAddClassToBaseSet() {
        // Given
        // any concrete class works
        Class<?> testClass = String.class;
        // When
        ReadOptionsBuilder.addPermanentNonReferenceableClass(testClass);
        // Then
        assertTrue(baseNonRefs.contains(testClass), "BASE_NON_REFS should contain the class that was added via addPermanentNonReferenceableClass");
    }

    @Test
    void addPermanentNonReferenceableClass_NullArgument_ShouldThrowNullPointerException() {
        // When / Then
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNonReferenceableClass(null), "Calling addPermanentNonReferenceableClass with null should throw NullPointerException");
    }

    /**
     * Parameterized test covering normal, primitive, array and interface class inputs.
     *
     * @param clazz class to be added
     */
    @ParameterizedTest(name = "addPermanentNonReferenceableClass adds {0}")
    @MethodSource("provideVariousClasses")
    void addPermanentNonReferenceableClass_AddsVariousClassTypes(Class<?> clazz) {
        // When
        ReadOptionsBuilder.addPermanentNonReferenceableClass(clazz);
        // Then
        assertTrue(baseNonRefs.contains(clazz), () -> "BASE_NON_REFS should contain the class " + clazz.getName() + " after invocation");
    }

    /**
     * Verifies that adding the same class twice does not increase the set size,
     * demonstrating proper Set semantics.
     */
    @Test
    void addPermanentNonReferenceableClass_DuplicateAddition_SizeUnchanged() {
        // Given
        Class<?> clazz = Integer.class;
        // First addition
        ReadOptionsBuilder.addPermanentNonReferenceableClass(clazz);
        int sizeAfterFirst = baseNonRefs.size();
        // Second addition (duplicate)
        ReadOptionsBuilder.addPermanentNonReferenceableClass(clazz);
        int sizeAfterSecond = baseNonRefs.size();
        // Then
        assertEquals(1, sizeAfterFirst, "After first addition the set should contain exactly one element");
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Adding the same class again should not change the set size");
        assertTrue(baseNonRefs.contains(clazz), "Set must still contain the class after duplicate addition");
    }

    /**
     * Adds three distinct classes sequentially and checks that all are present.
     */
    @Test
    void addPermanentNonReferenceableClass_MultipleDistinctClasses_AllStored() {
        // Given
        Class<?>[] classes = new Class<?>[] { Date.class, ZoneId.class, ConcurrentHashMap.class };
        // When: invoke the method for each class
        for (Class<?> c : classes) {
            ReadOptionsBuilder.addPermanentNonReferenceableClass(c);
        }
        // Then
        assertEquals(classes.length, baseNonRefs.size(), "BASE_NON_REFS size should match the number of distinct classes added");
        for (Class<?> c : classes) {
            assertTrue(baseNonRefs.contains(c), () -> "BASE_NON_REFS should contain " + c.getName());
        }
    }

    /**
     * Explicit test for primitive type class (int.class) – ensures that primitive
     * {@code Class} objects are accepted and stored.
     */
    @Test
    void addPermanentNonReferenceableClass_PrimitiveTypeClass_Stored() {
        // When
        ReadOptionsBuilder.addPermanentNonReferenceableClass(int.class);
        // Then
        assertTrue(baseNonRefs.contains(int.class), "BASE_NON_REFS should contain int.class after invocation");
    }

    /**
     * Explicit test for an array class (String[].class) – ensures that array
     * {@code Class} objects are accepted and stored.
     */
    @Test
    void addPermanentNonReferenceableClass_ArrayClass_Stored() {
        // When
        ReadOptionsBuilder.addPermanentNonReferenceableClass(String[].class);
        // Then
        assertTrue(baseNonRefs.contains(String[].class), "BASE_NON_REFS should contain java.lang.String[].class after invocation");
    }

    /**
     * Explicit test for an interface class (List.class) – ensures that interface
     * {@code Class} objects are accepted and stored.
     */
    @Test
    void addPermanentNonReferenceableClass_InterfaceClass_Stored() {
        // When
        ReadOptionsBuilder.addPermanentNonReferenceableClass(List.class);
        // Then
        assertTrue(baseNonRefs.contains(List.class), "BASE_NON_REFS should contain java.util.List.class after invocation");
    }
}