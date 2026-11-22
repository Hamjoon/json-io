package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNonRef_Test {

    /**
     * Holds a reference to the private static BASE_NON_REFS set so we can clean‑up after each test.
     */
    private static Set<Class<?>> baseNonRefs;

    /**
     * Dummy class used for isolation checks (already present in the original framework).
     */
    private static final class Dummy {
    }

    /**
     * Additional edge‑case tests for primitive and array types that were not
     * covered by the parameterized test above.
     */
    @Nested
    class EdgeCaseTests {

        @Test
        void testAddPrimitiveIntClass() throws Exception {
            Class<?> clazz = int.class;
            WriteOptionsBuilder.addPermanentNonRef(clazz);
            assertTrue(baseNonRefs.contains(clazz), "BASE_NON_REFS should contain int.class");
            WriteOptions opts = new WriteOptionsBuilder().build();
            Set<Class<?>> set = getNonRefSetFromWriteOptions(opts);
            assertTrue(set.contains(clazz), "WriteOptions should contain int.class");
            baseNonRefs.remove(clazz);
        }

        @Test
        void testAddPrimitiveArrayClass() throws Exception {
            Class<?> clazz = int[].class;
            WriteOptionsBuilder.addPermanentNonRef(clazz);
            assertTrue(baseNonRefs.contains(clazz), "BASE_NON_REFS should contain int[].class");
            WriteOptions opts = new WriteOptionsBuilder().build();
            Set<Class<?>> set = getNonRefSetFromWriteOptions(opts);
            assertTrue(set.contains(clazz), "WriteOptions should contain int[].class");
            baseNonRefs.remove(clazz);
        }

        @Test
        void testAddMultiDimensionalObjectArrayClass() throws Exception {
            Class<?> clazz = String[][].class;
            WriteOptionsBuilder.addPermanentNonRef(clazz);
            assertTrue(baseNonRefs.contains(clazz), "BASE_NON_REFS should contain String[][].class");
            WriteOptions opts = new WriteOptionsBuilder().build();
            Set<Class<?>> set = getNonRefSetFromWriteOptions(opts);
            assertTrue(set.contains(clazz), "WriteOptions should contain String[][].class");
            baseNonRefs.remove(clazz);
        }

        @Test
        void testAddVoidClass() throws Exception {
            Class<?> clazz = void.class;
            WriteOptionsBuilder.addPermanentNonRef(clazz);
            assertTrue(baseNonRefs.contains(clazz), "BASE_NON_REFS should contain void.class");
            WriteOptions opts = new WriteOptionsBuilder().build();
            Set<Class<?>> set = getNonRefSetFromWriteOptions(opts);
            assertTrue(set.contains(clazz), "WriteOptions should contain void.class");
            baseNonRefs.remove(clazz);
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Grab the private static field BASE_NON_REFS via reflection
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        f.setAccessible(true);
        //noinspection unchecked
        baseNonRefs = (Set<Class<?>>) f.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        // make sure the Dummy class is not already present (test isolation)
        baseNonRefs.remove(Dummy.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // remove the class we may have added so later tests are not polluted
        baseNonRefs.remove(Dummy.class);
    }

    /**
     * Supplies a stream of class arguments for the normal (non‑exception) cases.
     */
    private static Stream<Arguments> nonRefClassProvider() {
        return Stream.of(// regular object class
        Arguments.of(String.class, "java.lang.String"), // wrapper class
        Arguments.of(Integer.class, "java.lang.Integer"), // primitive type
        Arguments.of(int.class, "int"), // primitive array
        Arguments.of(int[].class, "int[]"), // object array
        Arguments.of(String[].class, "java.lang.String[]"), // multi‑dimensional object array
        Arguments.of(String[][].class, "java.lang.String[][]"), // void type (special primitive‑like class)
        Arguments.of(void.class, "void"));
    }

    /**
     * Verifies that a class added via {@code WriteOptionsBuilder.addPermanentNonRef}
     * is present in every subsequently built {@link WriteOptions} instance.
     */
    @Test
    void testAddPermanentNonRefAddsClassToNewBuilder() throws Exception {
        // pre‑condition: Dummy must not be in the permanent set
        assertFalse(baseNonRefs.contains(Dummy.class), "Dummy should not be present before the test");
        // invoke the static method under test
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        // build a fresh WriteOptions instance
        WriteOptions opts = new WriteOptionsBuilder().build();
        // The WriteOptions class does not expose a public accessor for the non‑ref set,
        // so we read the private field via reflection.
        Field nonRefField = WriteOptions.class.getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        //noinspection unchecked
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(opts);
        assertTrue(nonRefSet.contains(Dummy.class), "WriteOptions built after addPermanentNonRef should contain the Dummy class");
    }

    /**
     * Adding the same class twice must not cause duplication or side‑effects.
     */
    @Test
    void testAddPermanentNonRefIsIdempotent() throws Exception {
        // ensure clean start
        assertFalse(baseNonRefs.contains(Dummy.class));
        // first addition
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        // second addition – should be a no‑op
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        WriteOptions opts = new WriteOptionsBuilder().build();
        Field nonRefField = WriteOptions.class.getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        //noinspection unchecked
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(opts);
        // the set should contain the class exactly once
        assertTrue(nonRefSet.contains(Dummy.class));
        assertEquals(1, nonRefSet.stream().filter(c -> c.equals(Dummy.class)).count(), "Dummy class should appear only once in the non‑ref set");
    }

    /**
     * Reads the private {@code nonRefClasses} field from a {@link WriteOptions}
     * instance via reflection.
     *
     * @param opts the WriteOptions instance
     * @return the internal set of non‑referenceable classes
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNonRefSetFromWriteOptions(WriteOptions opts) throws Exception {
        Field f = WriteOptions.class.getDeclaredField("nonRefClasses");
        f.setAccessible(true);
        return (Set<Class<?>>) f.get(opts);
    }

    /**
     * Verifies that a class added via {@code addPermanentNonRef} ends up in the
     * permanent set and is also reflected in a newly built {@link WriteOptions}
     * instance.
     *
     * @param clazz the class to add
     * @param name  a readable name for the class (used only for assertion messages)
     */
    @ParameterizedTest(name = "addPermanentNonRef adds [{1}]")
    @MethodSource("nonRefClassProvider")
    void testAddPermanentNonRefAddsClass(Class<?> clazz, String name) throws Exception {
        // Pre‑condition: the class must not already be present
        assertFalse(baseNonRefs.contains(clazz), () -> "Pre‑condition failed: " + name + " should not be in BASE_NON_REFS");
        // Act
        WriteOptionsBuilder.addPermanentNonRef(clazz);
        // Verify the static set was updated
        assertTrue(baseNonRefs.contains(clazz), () -> "BASE_NON_REFS should contain " + name + " after call");
        // Build a fresh WriteOptions and verify the class propagates to the instance
        WriteOptions opts = new WriteOptionsBuilder().build();
        Set<Class<?>> nonRefSet = getNonRefSetFromWriteOptions(opts);
        assertTrue(nonRefSet.contains(clazz), () -> "WriteOptions should contain " + name + " in its non‑ref set");
        // Clean‑up for the next test
        baseNonRefs.remove(clazz);
    }

    /**
     * Verifies that adding the same class multiple times does not create duplicate
     * entries and does not alter the size of the permanent set.
     */
    @Test
    void testAddPermanentNonRefIdempotent() throws Exception {
        // Ensure a clean start
        assertFalse(baseNonRefs.contains(String.class));
        // First addition
        WriteOptionsBuilder.addPermanentNonRef(String.class);
        // Second addition – should be a no‑op
        WriteOptionsBuilder.addPermanentNonRef(String.class);
        // The set must contain the class exactly once
        assertTrue(baseNonRefs.contains(String.class));
        long occurrences = baseNonRefs.stream().filter(c -> c.equals(String.class)).count();
        assertEquals(1, occurrences, "String.class should appear only once in BASE_NON_REFS after duplicate addition");
        // Also verify the WriteOptions instance reflects the same single entry
        WriteOptions opts = new WriteOptionsBuilder().build();
        Set<Class<?>> nonRefSet = getNonRefSetFromWriteOptions(opts);
        assertTrue(nonRefSet.contains(String.class));
        long optsOccurrences = nonRefSet.stream().filter(c -> c.equals(String.class)).count();
        assertEquals(1, optsOccurrences, "WriteOptions should contain String.class only once");
        // Clean‑up
        baseNonRefs.remove(String.class);
    }

    /**
     * Adding {@code null} must result in a {@link NullPointerException}
     * because the underlying {@code ConcurrentSet} rejects null elements.
     */
    @Test
    void testAddPermanentNonRefNullArgument() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNonRef(null), "Calling addPermanentNonRef(null) should throw NullPointerException");
    }
}
