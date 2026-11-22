package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNotCustomReadClass_Test {

    /**
     * Holds a reference to the private static {@code BASE_NOT_CUSTOM_READ} set so we can clean it up.
     */
    private static Set<Class<?>> baseNotCustomReadSet;

    /**
     * Save the original content of the static set before any test runs.
     */
    private static Set<Class<?>> originalContent;

    /**
     * Holds the classes that a test added so that {@link #teardownAfterEach()} can remove them.
     */
    private final Set<Class<?>> classesAddedDuringTest = new HashSet<>();

    /**
     * Helper class used only for the tests – it does not have any special meaning to the library.
     */
    private static final class Dummy {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field `BASE_NOT_CUSTOM_READ` from ReadOptionsBuilder.
        Field staticField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_READ");
        staticField.setAccessible(true);
        // The field is static, so the instance argument is null.
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) staticField.get(null);
        baseNotCustomReadSet = set;
        // Keep a shallow copy of the original content so we can restore it after all tests.
        originalContent = Set.copyOf(set);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state for each test – remove any leftovers from previous test runs.
        baseNotCustomReadSet.remove(Dummy.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any class we may have added during a test (except those that were already present before the suite).
        baseNotCustomReadSet.removeAll(getClassesAddedDuringTest());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the static set to the state it had before the test suite started.
        baseNotCustomReadSet.clear();
        baseNotCustomReadSet.addAll(originalContent);
    }

    private Set<Class<?>> getClassesAddedDuringTest() {
        return classesAddedDuringTest;
    }

    private void recordAdded(Class<?> clazz) {
        if (clazz != null) {
            classesAddedDuringTest.add(clazz);
        }
    }

    /**
     * Provides a stream of test arguments for the normal/edge‑case scenarios.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the class to add</li>
     *   <li>a description (used only for readability)</li>
     *   <li>a lambda that asserts the expected state after the call</li>
     * </ul>
     */
    private static Stream<Arguments> classProvider() {
        return Stream.of(// Normal non‑null class
        Arguments.of(String.class, "add java.lang.String", (Runnable) () -> {
            int before = baseNotCustomReadSet.size();
            ReadOptionsBuilder.addPermanentNotCustomReadClass(String.class);
            assertTrue(baseNotCustomReadSet.contains(String.class));
            assertEquals(before + 1, baseNotCustomReadSet.size(), "Set size should increase by 1 for a new class");
        }), // Second distinct class
        Arguments.of(Integer.class, "add java.lang.Integer", (Runnable) () -> {
            int before = baseNotCustomReadSet.size();
            ReadOptionsBuilder.addPermanentNotCustomReadClass(Integer.class);
            assertTrue(baseNotCustomReadSet.contains(Integer.class));
            assertEquals(before + 1, baseNotCustomReadSet.size(), "Set size should increase by 1 for another distinct class");
        }), // Duplicate entry (String again)
        Arguments.of(String.class, "add duplicate java.lang.String", (Runnable) () -> {
            // Ensure String is already present
            ReadOptionsBuilder.addPermanentNotCustomReadClass(String.class);
            int sizeBefore = baseNotCustomReadSet.size();
            ReadOptionsBuilder.addPermanentNotCustomReadClass(String.class);
            assertTrue(baseNotCustomReadSet.contains(String.class));
            assertEquals(sizeBefore, baseNotCustomReadSet.size(), "Duplicate addition must not change the set size");
        }), // Primitive type
        Arguments.of(int.class, "add int primitive", (Runnable) () -> {
            int before = baseNotCustomReadSet.size();
            ReadOptionsBuilder.addPermanentNotCustomReadClass(int.class);
            assertTrue(baseNotCustomReadSet.contains(int.class));
            assertEquals(before + 1, baseNotCustomReadSet.size(), "Primitive class should be added and increase size");
        }), // Array class
        Arguments.of(String[].class, "add java.lang.String[]", (Runnable) () -> {
            int before = baseNotCustomReadSet.size();
            ReadOptionsBuilder.addPermanentNotCustomReadClass(String[].class);
            assertTrue(baseNotCustomReadSet.contains(String[].class));
            assertEquals(before + 1, baseNotCustomReadSet.size(), "Array class should be added and increase size");
        }), // Interface class
        Arguments.of(List.class, "add java.util.List (interface)", (Runnable) () -> {
            int before = baseNotCustomReadSet.size();
            ReadOptionsBuilder.addPermanentNotCustomReadClass(List.class);
            assertTrue(baseNotCustomReadSet.contains(List.class));
            assertEquals(before + 1, baseNotCustomReadSet.size(), "Interface class should be added and increase size");
        }), // Abstract class
        Arguments.of(AbstractList.class, "add java.util.AbstractList (abstract)", (Runnable) () -> {
            int before = baseNotCustomReadSet.size();
            ReadOptionsBuilder.addPermanentNotCustomReadClass(AbstractList.class);
            assertTrue(baseNotCustomReadSet.contains(AbstractList.class));
            assertEquals(before + 1, baseNotCustomReadSet.size(), "Abstract class should be added and increase size");
        }), // Regular class after several additions
        Arguments.of(LocalDate.class, "add java.time.LocalDate", (Runnable) () -> {
            int before = baseNotCustomReadSet.size();
            ReadOptionsBuilder.addPermanentNotCustomReadClass(LocalDate.class);
            assertTrue(baseNotCustomReadSet.contains(LocalDate.class));
            assertEquals(before + 1, baseNotCustomReadSet.size(), "Regular class should increase set size by 1");
        }));
    }

    @Test
    void addPermanentNotCustomReadClass_shouldAddClassToStaticSet() throws Exception {
        // Pre‑condition: the dummy class must not already be present.
        assertFalse(baseNotCustomReadSet.contains(Dummy.class), "Dummy should not be present before the test");
        // Act – invoke the method under test.
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);
        // Verify that the static set now contains the class.
        assertTrue(baseNotCustomReadSet.contains(Dummy.class), "Dummy should have been added to BASE_NOT_CUSTOM_READ");
        // Additionally verify that a newly created builder inherits the entry.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Use reflection to reach the private `options` field inside the builder.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        // The concrete type of `options` is DefaultReadOptions; it contains the `notCustomReadClasses` set.
        Field notCustomSetField = optionsObj.getClass().getDeclaredField("notCustomReadClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(optionsObj);
        assertTrue(notCustomSet.contains(Dummy.class), "Builder's options.notCustomReadClasses must contain Dummy after it was added permanently");
    }

    @Test
    void addPermanentNotCustomReadClass_isIdempotent() throws Exception {
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);
        recordAdded(Dummy.class);
        int sizeAfterFirstAdd = baseNotCustomReadSet.size();
        // Add the same class again.
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);
        int sizeAfterSecondAdd = baseNotCustomReadSet.size();
        // The size must not increase because the underlying collection is a Set.
        assertEquals(sizeAfterFirstAdd, sizeAfterSecondAdd, "Adding the same class twice must not change the size of BASE_NOT_CUSTOM_READ");
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("classProvider")
    void addPermanentNotCustomReadClass_variousScenarios(Class<?> clazz, String description, Runnable assertions) {
        // Record the class so that @AfterEach can clean it up.
        if (clazz != null) {
            recordAdded(clazz);
        }
        // Execute the supplied assertion block – it performs the actual call and checks.
        assertions.run();
    }

    @Test
    void addPermanentNotCustomReadClass_nullParameter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNotCustomReadClass(null), "Passing null should result in NullPointerException");
    }

    @Test
    void addPermanentNotCustomReadClass_multipleDistinctClasses_sizeEqualsSix() {
        // Define six distinct classes to add.
        List<Class<?>> classes = List.of(String.class, Integer.class, int.class, String[].class, List.class, HashMap.class);
        // Record them for cleanup.
        classes.forEach(this::recordAdded);
        int originalSize = baseNotCustomReadSet.size();
        // Add each class.
        classes.forEach(ReadOptionsBuilder::addPermanentNotCustomReadClass);
        // Verify all are present.
        classes.forEach(c -> assertTrue(baseNotCustomReadSet.contains(c), "Set must contain " + c.getName()));
        // Expected final size = original + number of distinct classes added.
        assertEquals(originalSize + 6, baseNotCustomReadSet.size(), "After adding six distinct classes the set size should be original + 6");
    }

    @Test
    void addPermanentNotCustomReadClass_arrayListRetainsPreviouslyAddedClasses() {
        // First add a known class.
        ReadOptionsBuilder.addPermanentNotCustomReadClass(String.class);
        recordAdded(String.class);
        // Capture size after first addition.
        int sizeAfterFirst = baseNotCustomReadSet.size();
        // Now add ArrayList.
        ReadOptionsBuilder.addPermanentNotCustomReadClass(ArrayList.class);
        recordAdded(ArrayList.class);
        // Verify both classes are present.
        assertTrue(baseNotCustomReadSet.contains(String.class), "String should still be present");
        assertTrue(baseNotCustomReadSet.contains(ArrayList.class), "ArrayList should have been added");
        // Size must have increased by exactly one (ArrayList) because String was already there.
        assertEquals(sizeAfterFirst + 1, baseNotCustomReadSet.size(), "Set size should increase by 1 when adding a new distinct class");
    }
}