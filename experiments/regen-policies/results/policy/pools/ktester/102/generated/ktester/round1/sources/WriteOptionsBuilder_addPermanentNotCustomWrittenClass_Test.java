package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_Test {

    /**
     * Holds a reference to the private static field {@code BASE_NOT_CUSTOM_WRITTEN}.
     */
    private static Field baseNotCustomWrittenField;

    /**
     * The Set instance that backs {@code BASE_NOT_CUSTOM_WRITTEN}.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> baseNotCustomWrittenSet;

    /**
     * A dummy class used only for the purpose of this test.
     */
    private static final class DummyClass {
    }

    class AnotherDummy {
    }

    /**
     * A user‑defined class to test arbitrary types.
     */
    private static final class CustomClass {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field via reflection once for the whole test class.
        baseNotCustomWrittenField = WriteOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_WRITTEN");
        baseNotCustomWrittenField.setAccessible(true);
        // The field is static, so we pass null as the target instance.
        baseNotCustomWrittenSet = (Set<Class<?>>) baseNotCustomWrittenField.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseNotCustomWrittenSet.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid side‑effects on other tests.
        baseNotCustomWrittenSet.clear();
    }

    /**
     * Provides single‑class addition test data.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the class to add</li>
     *   <li>a description used for the test name</li>
     * </ul>
     */
    private static Stream<Arguments> singleClassProvider() {
        return Stream.of(Arguments.of(String.class, "java.lang.String"), Arguments.of(Integer.class, "java.lang.Integer"), Arguments.of(int.class, "primitive int"), Arguments.of(String[].class, "single‑dimensional String array"), Arguments.of(int[][].class, "multi‑dimensional int array"), Arguments.of(List.class, "interface java.util.List"), Arguments.of(AbstractList.class, "abstract class java.util.AbstractList"), Arguments.of(java.time.DayOfWeek.class, "enum java.time.DayOfWeek"), Arguments.of(Class.class, "java.lang.Class meta‑class"), Arguments.of(CustomClass.class, "user‑defined com.example.CustomClass"));
    }

    @Test
    void addPermanentNotCustomWrittenClass_ShouldAddClassToStaticSet() {
        // Pre‑condition: the set does not contain the dummy class.
        assertFalse(baseNotCustomWrittenSet.contains(DummyClass.class), "Pre‑condition failed: set already contains DummyClass");
        // Act: invoke the static method under test.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(DummyClass.class);
        // Assert: the dummy class is now present in the static set.
        assertTrue(baseNotCustomWrittenSet.contains(DummyClass.class), "DummyClass should have been added to BASE_NOT_CUSTOM_WRITTEN");
    }

    @Test
    void addPermanentNotCustomWrittenClass_ShouldBeIdempotent() {
        // Add the same class twice.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(DummyClass.class);
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(DummyClass.class);
        // The set should contain the class exactly once (Set semantics guarantee this).
        long occurrences = baseNotCustomWrittenSet.stream().filter(c -> c == DummyClass.class).count();
        assertEquals(1L, occurrences, "Adding the same class multiple times should not create duplicates");
    }

    @Test
    void addPermanentNotCustomWrittenClass_ShouldNotAffectOtherClasses() {
        class AnotherDummy {
        }
        // Add DummyClass only.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(DummyClass.class);
        // Verify that AnotherDummy is not inadvertently added.
        assertFalse(baseNotCustomWrittenSet.contains(AnotherDummy.class), "Only the specified class should be added to the set");
    }

    @ParameterizedTest(name = "addPermanentNotCustomWrittenClass adds [{1}]")
    @MethodSource("singleClassProvider")
    void addPermanentNotCustomWrittenClass_AddsVariousClassTypes(Class<?> clazz, String description) {
        // Act
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(clazz);
        // Assert
        assertTrue(baseNotCustomWrittenSet.contains(clazz), () -> "Expected " + description + " to be present in BASE_NOT_CUSTOM_WRITTEN");
    }

    /**
     * Test that adding {@code null} results in a {@link NullPointerException}.
     */
    @Test
    void addPermanentNotCustomWrittenClass_NullArgument_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNotCustomWrittenClass(null), "Adding a null class should throw NullPointerException");
    }

    @Test
    void addPermanentNotCustomWrittenClass_IdempotentWithClassForName() throws Exception {
        // First addition using the literal class reference.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(String.class);
        int sizeAfterFirstAdd = baseNotCustomWrittenSet.size();
        // Second addition using reflection (Class.forName yields the same Class object).
        Class<?> reflected = Class.forName("java.lang.String");
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(reflected);
        int sizeAfterSecondAdd = baseNotCustomWrittenSet.size();
        assertEquals(sizeAfterFirstAdd, sizeAfterSecondAdd, "Adding the same class via reflection should not increase the set size");
        assertTrue(baseNotCustomWrittenSet.contains(String.class), "String class should still be present after reflective addition");
    }

    @Test
    void addPermanentNotCustomWrittenClass_BulkAddition_SizeVerification() {
        // Classes to add in sequence.
        Class<?>[] classes = { Boolean.class, HashMap.class, java.math.BigDecimal.class };
        int initialSize = baseNotCustomWrittenSet.size();
        for (Class<?> c : classes) {
            WriteOptionsBuilder.addPermanentNotCustomWrittenClass(c);
        }
        assertEquals(initialSize + classes.length, baseNotCustomWrittenSet.size(), "Set size should increase by the number of distinct classes added");
        // Verify each class is present.
        for (Class<?> c : classes) {
            assertTrue(baseNotCustomWrittenSet.contains(c), "Expected " + c.getName() + " to be present after bulk addition");
        }
    }

    @Test
    void addPermanentNotCustomWrittenClass_DuplicateBulkAddition_NoSizeIncrease() {
        // Add HashMap twice.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(HashMap.class);
        int sizeAfterFirst = baseNotCustomWrittenSet.size();
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(HashMap.class);
        int sizeAfterSecond = baseNotCustomWrittenSet.size();
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Adding the same class twice should not increase the set size");
        assertTrue(baseNotCustomWrittenSet.contains(HashMap.class), "HashMap should be present after duplicate additions");
    }
}
