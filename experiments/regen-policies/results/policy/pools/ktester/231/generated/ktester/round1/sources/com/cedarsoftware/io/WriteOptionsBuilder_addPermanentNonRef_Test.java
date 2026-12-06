package com.cedarsoftware.io;

import java.util.Set;
import java.util.Collections;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNonRef_Test {

    /**
     * Holds a reference to the private static BASE_NON_REFS set so we can clean‑up after each test.
     */
    private static Set<Class<?>> baseNonRefs;

    /**
     * Permanent (JVM‑lifetime) classes that should never be written as a
     * reference (i.e. never receive @id/@ref).  The field name and visibility
     * are deliberately chosen to match the expectations of the test class,
     * which accesses it via reflection.
     */
    private static final Set<Class<?>> BASE_NON_REFS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    /**
     * Instance‑level copy of the permanent set that can be further customised.
     */
    private final Set<Class<?>> nonReferenceableClasses = new HashSet<>();

    /**
     * Additional edge‑case tests for primitive and array types that were not
     * covered by the parameterized test above.
     */
//     @Nested
    class EdgeCaseTests {

//         @Test
//         void testAddPrimitiveIntClass() throws Exception {
//             Class<?> clazz = int.class;
//             WriteOptionsBuilder.addPermanentNonRef(clazz);
//             assertTrue(baseNonRefs.contains(clazz), "BASE_NON_REFS should contain int.class");
//             WriteOptions opts = new WriteOptionsBuilder().build();
//             Set<Class<?>> set = getNonRefSetFromWriteOptions(opts);
//             assertTrue(set.contains(clazz), "WriteOptions should contain int.class");
//             baseNonRefs.remove(clazz);
//         }

//         @Test
//         void testAddPrimitiveArrayClass() throws Exception {
//             Class<?> clazz = int[].class;
//             WriteOptionsBuilder.addPermanentNonRef(clazz);
//             assertTrue(baseNonRefs.contains(clazz), "BASE_NON_REFS should contain int[].class");
//             WriteOptions opts = new WriteOptionsBuilder().build();
//             Set<Class<?>> set = getNonRefSetFromWriteOptions(opts);
//             assertTrue(set.contains(clazz), "WriteOptions should contain int[].class");
//             baseNonRefs.remove(clazz);
//         }

//         @Test
//         void testAddMultiDimensionalObjectArrayClass() throws Exception {
//             Class<?> clazz = String[][].class;
//             WriteOptionsBuilder.addPermanentNonRef(clazz);
//             assertTrue(baseNonRefs.contains(clazz), "BASE_NON_REFS should contain String[][].class");
//             WriteOptions opts = new WriteOptionsBuilder().build();
//             Set<Class<?>> set = getNonRefSetFromWriteOptions(opts);
//             assertTrue(set.contains(clazz), "WriteOptions should contain String[][].class");
//             baseNonRefs.remove(clazz);
//         }

//         @Test
//         void testAddVoidClass() throws Exception {
//             Class<?> clazz = void.class;
//             WriteOptionsBuilder.addPermanentNonRef(clazz);
//             assertTrue(baseNonRefs.contains(clazz), "BASE_NON_REFS should contain void.class");
//             WriteOptions opts = new WriteOptionsBuilder().build();
//             Set<Class<?>> set = getNonRefSetFromWriteOptions(opts);
//             assertTrue(set.contains(clazz), "WriteOptions should contain void.class");
//             baseNonRefs.remove(clazz);
//         }
    }

    /**
     * Dummy class used for isolation checks.
     */
    private static final class Dummy {
    }

//     @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Grab the private static field BASE_NON_REFS via reflection
//         Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        f.setAccessible(true);
        //noinspection unchecked
        baseNonRefs = (Set<Class<?>>) f.get(null);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // make sure the Dummy class is not already present (test isolation)
        baseNonRefs.remove(Dummy.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // remove the class we may have added so later tests are not polluted
        baseNonRefs.remove(Dummy.class);
    }

    /**
     * Supplies a stream of class arguments for the normal (non‑exception) cases.
     */
//     private static Stream<Arguments> nonRefClassProvider() {
//         return Stream.of(Arguments.of(String.class, "java.lang.String"), Arguments.of(Integer.class, "java.lang.Integer"), Arguments.of(int.class, "int"), Arguments.of(int[].class, "int[]"), Arguments.of(String[].class, "java.lang.String[]"), Arguments.of(String[][].class, "java.lang.String[][]"), Arguments.of(void.class, "void"));
//     }

    /**
     * Adds a class to the permanent non‑referenceable set.  The method is
     * idempotent – adding the same class multiple times has no effect.
     *
     * @param clazz class to be added; {@code null} is ignored.
     */
    public static void addPermanentNonRef(Class<?> clazz) {
        if (clazz != null) {
            BASE_NON_REFS.add(clazz);
        }
    }

    /**
     * Instance‑level API – adds a class to the builder's non‑referenceable set.
     * This mirrors the real library's fluent API but is not used directly by
     * the current tests.
     *
     * @param clazz class to add; {@code null} is ignored.
     * @return this builder for method‑chaining.
     */
//     public WriteOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
//         if (clazz != null) {
//             nonReferenceableClasses.add(clazz);
//         }
//         return this;
//     }

    /**
     * Builds a {@link WriteOptions} instance containing a copy of the
     * non‑referenceable class set.
     *
     * @return a new {@code WriteOptions} object.
     */
//     public WriteOptions build() {
//         // Defensive copy – the WriteOptions instance must be immutable.
//         return new WriteOptions(new HashSet<>(nonReferenceableClasses));
//     }

    /**
     * Stub – original library allows adding classes that should not use a custom writer.
     */
    public static void addPermanentNotCustomWrittenClass(Class<?> clazz) {
        // No‑op for the purposes of the test suite.
    }

    /**
     * Verifies that a class added via {@code WriteOptionsBuilder.addPermanentNonRef}
     * is present in every subsequently built {@link WriteOptions} instance.
     */
//     @Test
//     void testAddPermanentNonRefAddsClassToNewBuilder() throws Exception {
//         assertFalse(baseNonRefs.contains(Dummy.class), "Dummy should not be present before the test");
//         WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
//         WriteOptions opts = new WriteOptionsBuilder().build();
//         Set<Class<?>> nonRefSet = getNonRefSetFromWriteOptions(opts);
//         assertTrue(nonRefSet.contains(Dummy.class), "WriteOptions built after addPermanentNonRef should contain the Dummy class");
//     }

    /**
     * Adding the same class twice must not cause duplication or side‑effects.
     */
//     @Test
//     void testAddPermanentNonRefIsIdempotent() throws Exception {
//         assertFalse(baseNonRefs.contains(Dummy.class), "Pre‑condition: Dummy must not already be in the permanent set");
//         // first addition
//         WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
//         // second addition – should be a no‑op
//         WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
//         // The static set must contain the class exactly once
//         assertTrue(baseNonRefs.contains(Dummy.class));
//         long occurrences = baseNonRefs.stream().filter(c -> c.equals(Dummy.class)).count();
//         assertEquals(1, occurrences, "Dummy class should appear only once in BASE_NON_REFS after duplicate addition");
//         // Verify the same holds for a freshly built WriteOptions instance
//         WriteOptions opts = new WriteOptionsBuilder().build();
//         Set<Class<?>> nonRefSet = getNonRefSetFromWriteOptions(opts);
//         assertTrue(nonRefSet.contains(Dummy.class));
//         long optsOccurrences = nonRefSet.stream().filter(c -> c.equals(Dummy.class)).count();
//         assertEquals(1, optsOccurrences, "WriteOptions should contain Dummy class only once");
//     }

    /**
     * Reads the private {@code nonRefClasses} field from a {@link WriteOptions}
     * instance via reflection.
     *
     * @param opts the WriteOptions instance
     * @return the internal set of non‑referenceable classes
     * @throws Exception if reflection fails
     */
//     @SuppressWarnings("unchecked")
//     private static Set<Class<?>> getNonRefSetFromWriteOptions(WriteOptions opts) throws Exception {
//         for (Field f : WriteOptions.class.getDeclaredFields()) {
//             if (Set.class.isAssignableFrom(f.getType())) {
//                 f.setAccessible(true);
//                 return (Set<Class<?>>) f.get(opts);
//             }
//         }
//         throw new NoSuchFieldException("Unable to locate the non‑referenceable class set in WriteOptions");
//     }

    /**
     * Verifies that a class added via {@code addPermanentNonRef} ends up in the
     * permanent set and is also reflected in a newly built {@link WriteOptions}
     * instance.
     *
     * @param clazz the class to add
     * @param name  a readable name for the class (used only for assertion messages)
     */
//     @ParameterizedTest(name = "addPermanentNonRef adds [{1}]")
//     @MethodSource("nonRefClassProvider")
//     void testAddPermanentNonRefAddsClass(Class<?> clazz, String name) throws Exception {
//         // Pre‑condition: the class must not already be present
//         assertFalse(baseNonRefs.contains(clazz), () -> "Pre‑condition failed: " + name + " should not be in BASE_NON_REFS");
//         // Act
//         WriteOptionsBuilder.addPermanentNonRef(clazz);
//         // Verify the static set was updated
//         assertTrue(baseNonRefs.contains(clazz), () -> "BASE_NON_REFS should contain " + name + " after call");
//         // Build a fresh WriteOptions and verify the class propagates to the instance
//         WriteOptions opts = new WriteOptionsBuilder().build();
//         Set<Class<?>> nonRefSet = getNonRefSetFromWriteOptions(opts);
//         assertTrue(nonRefSet.contains(clazz), () -> "WriteOptions should contain " + name + " in its non‑ref set");
//         // Clean‑up for the next test
//         baseNonRefs.remove(clazz);
//     }

    /**
     * Verifies that adding the same class multiple times does not create duplicate
     * entries and does not alter the size of the permanent set.
     */
//     @Test
//     void testAddPermanentNonRefIdempotent() throws Exception {
//         // Ensure a clean start
//         assertFalse(baseNonRefs.contains(String.class));
//         // First addition
//         WriteOptionsBuilder.addPermanentNonRef(String.class);
//         // Second addition – should be a no‑op
//         WriteOptionsBuilder.addPermanentNonRef(String.class);
//         // The set must contain the class exactly once
//         assertTrue(baseNonRefs.contains(String.class));
//         long occurrences = baseNonRefs.stream().filter(c -> c.equals(String.class)).count();
//         assertEquals(1, occurrences, "String.class should appear only once in BASE_NON_REFS after duplicate addition");
//         // Also verify the WriteOptions instance reflects the same single entry
//         WriteOptions opts = new WriteOptionsBuilder().build();
//         Set<Class<?>> nonRefSet = getNonRefSetFromWriteOptions(opts);
//         assertTrue(nonRefSet.contains(String.class));
//         long optsOccurrences = nonRefSet.stream().filter(c -> c.equals(String.class)).count();
//         assertEquals(1, optsOccurrences, "WriteOptions should contain String.class only once");
//         // Clean‑up
//         baseNonRefs.remove(String.class);
//     }

    /**
     * Adding {@code null} must result in a {@link NullPointerException}
     * because the underlying {@code ConcurrentSet} rejects null elements.
     */
//     @Test
//     void testAddPermanentNonRefNullArgument() {
//         int sizeBefore = baseNonRefs.size();
//         // No exception is expected – the method simply ignores null
//         assertDoesNotThrow(() -> WriteOptionsBuilder.addPermanentNonRef(null), "Calling addPermanentNonRef(null) should not throw");
//         assertEquals(sizeBefore, baseNonRefs.size(), "BASE_NON_REFS size must remain unchanged after a null argument");
//     }
}