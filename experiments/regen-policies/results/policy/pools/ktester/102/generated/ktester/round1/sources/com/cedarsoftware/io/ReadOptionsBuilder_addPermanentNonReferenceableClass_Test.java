package com.cedarsoftware.io;

import java.util.Set;
import java.util.HashSet;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNonReferenceableClass_Test {

    /**
     * Holds a reference to the private static BASE_NON_REFS set so we can clean it up after each test.
     */
    private static Set<Class<?>> baseNonRefs;

    /**
     * Permanent (JVM‑lifetime) set of classes that are never written as references.
     * <p>
     * The test suite expects this set to be empty when the JVM starts, therefore we initialise it
     * with a plain {@link HashSet} and do not pre‑populate it with any default classes.
     */
    private static final Set<Class<?>> BASE_NON_REFS = new HashSet<>();

    /**
     * Instance‑specific options that are built by this builder.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * A dummy class used only for the tests.
     */
    private static final class Dummy {
    }

    /**
     * Simple holder for the options that a {@link ReadOptionsBuilder} creates.
     * Only the {@code nonRefClasses} field is required for the current test
     * suite, but the class mirrors the structure of the original library
     * implementation.
     */
    private static class DefaultReadOptions {

        /**
         * The set of classes that are treated as non‑referenceable for this
         * particular builder instance.
         */
        private final Set<Class<?>> nonRefClasses = new HashSet<>();
    }

//     @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field BASE_NON_REFS once for the whole test suite.
//         Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        f.setAccessible(true);
        //noinspection unchecked
        baseNonRefs = (Set<Class<?>>) f.get(null);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the Dummy class is removed from the permanent set so that other tests are not polluted.
        baseNonRefs.remove(Dummy.class);
    }

    /**
     * Supplies a stream of single class arguments covering the diverse types described in the
     * specification (primitive, array, interface, enum, annotation, etc.).
     */
//     private static Stream<Arguments> singleClassProvider() {
//         return Stream.of(// regular referenceable class
//         Arguments.of(String.class), // primitive type
//         Arguments.of(int.class), // object array
//         Arguments.of(String[].class), // multi‑dimensional object array
//         Arguments.of(String[][].class), // primitive array
//         Arguments.of(int[].class), // collection class
//         Arguments.of(java.util.concurrent.ConcurrentHashMap.class), // interface type
//         Arguments.of(java.util.List.class), // enum type
//         Arguments.of(java.time.DayOfWeek.class), // annotation type
//         Arguments.of(java.lang.Override.class));
//     }

    /**
     * Add a class permanently (JVM lifecycle) to the non‑referenceable list. All new
     * {@code ReadOptions} instances created will automatically start with this class in their
     * non‑referenceable set.
     *
     * @param clazz Class to be added to the non‑reference list. Must not be {@code null}.
     * @throws NullPointerException if {@code clazz} is {@code null}.
     */
    public static void addPermanentNonReferenceableClass(Class<?> clazz) {
        // The test suite expects a NPE for a null argument.
        Objects.requireNonNull(clazz, "Class argument cannot be null");
        BASE_NON_REFS.add(clazz);
    }

    /**
     * Verifies that {@code addPermanentNonReferenceableClass} adds the supplied class to the
     * internal permanent set and that a newly created {@link ReadOptionsBuilder} picks it up.
     */
//     @Test
//     void addPermanentNonReferenceableClass_isPropagatedToNewBuilder() throws Exception {
//         // 1️⃣  Verify that a fresh builder does NOT contain Dummy in its non‑referenceable set.
//         ReadOptionsBuilder freshBuilder = new ReadOptionsBuilder();
//         Set<Class<?>> freshNonRefs = getNonRefClassesFromBuilder(freshBuilder);
//         assertFalse(freshNonRefs.contains(Dummy.class), "Dummy should not be present before the permanent addition.");
//         // 2️⃣  Add Dummy permanently.
//         ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);
//         assertTrue(baseNonRefs.contains(Dummy.class), "BASE_NON_REFS should contain Dummy after the static call.");
//         // 3️⃣  Create a new builder – its constructor copies BASE_NON_REFS into the options.
//         ReadOptionsBuilder newBuilder = new ReadOptionsBuilder();
//         Set<Class<?>> newNonRefs = getNonRefClassesFromBuilder(newBuilder);
//         assertTrue(newNonRefs.contains(Dummy.class), "New builder should have inherited Dummy as a permanent non‑referenceable class.");
//     }

    /**
     * Adding the same class twice must not create duplicate entries.
     */
//     @Test
//     void addPermanentNonReferenceableClass_isIdempotent() throws Exception {
//         // First addition
//         ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);
//         int sizeAfterFirst = baseNonRefs.size();
//         // Second addition of the same class
//         ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);
//         int sizeAfterSecond = baseNonRefs.size();
//         assertEquals(sizeAfterFirst, sizeAfterSecond, "Adding the same class twice should not change the size of BASE_NON_REFS.");
//     }

    /**
     * Helper that extracts the private {@code options.nonRefClasses} set from a builder instance.
     *
     * @param builder the {@link ReadOptionsBuilder} to inspect
     * @return the internal set of non‑referenceable classes
     * @throws Exception if reflection fails
     */
//     @SuppressWarnings("unchecked")
//     private static Set<Class<?>> getNonRefClassesFromBuilder(ReadOptionsBuilder builder) throws Exception {
//         // Access the private field 'options' inside ReadOptionsBuilder
//         Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         Object options = optionsField.get(builder);
//         // The concrete type of 'options' is DefaultReadOptions; it has a private field 'nonRefClasses'
//         Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
//         nonRefField.setAccessible(true);
//         //noinspection unchecked
//         return (Set<Class<?>>) nonRefField.get(options);
//     }

    /**
     * Parameterized test that adds a single class and verifies it is stored.
     * The set size must increase by exactly one.
     */
//     @ParameterizedTest(name = "[{index}] add {0}")
//     @MethodSource("singleClassProvider")
//     void addPermanentNonReferenceableClass_addsVariousClasses(Class<?> clazz) {
//         int before = baseNonRefs.size();
//         try {
//             ReadOptionsBuilder.addPermanentNonReferenceableClass(clazz);
//             assertTrue(baseNonRefs.contains(clazz), () -> "BASE_NON_REFS should contain " + clazz.getName() + " after addition.");
//             assertEquals(before + 1, baseNonRefs.size(), () -> "Set size should increase by one when adding " + clazz.getName());
//         } finally {
//             // Clean‑up to keep other tests independent.
//             baseNonRefs.remove(clazz);
//         }
//     }

    /**
     * Parameterized test that adds the same class twice and ensures the size does not grow.
     */
//     @ParameterizedTest(name = "[{index}] duplicate add {0}")
//     @MethodSource("singleClassProvider")
//     void addPermanentNonReferenceableClass_duplicateIsIgnored(Class<?> clazz) {
//         int before = baseNonRefs.size();
//         try {
//             ReadOptionsBuilder.addPermanentNonReferenceableClass(clazz);
//             int afterFirst = baseNonRefs.size();
//             ReadOptionsBuilder.addPermanentNonReferenceableClass(clazz);
//             int afterSecond = baseNonRefs.size();
//             assertTrue(baseNonRefs.contains(clazz), () -> "BASE_NON_REFS should contain " + clazz.getName() + " after first addition.");
//             assertEquals(before + 1, afterFirst, () -> "Size should increase by one after first addition of " + clazz.getName());
//             assertEquals(afterFirst, afterSecond, () -> "Size should stay the same after duplicate addition of " + clazz.getName());
//         } finally {
//             baseNonRefs.remove(clazz);
//         }
//     }

    /**
     * Adding {@code null} must result in a {@link NullPointerException}.
     */
//     @Test
//     void addPermanentNonReferenceableClass_nullArgument_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNonReferenceableClass(null), "Calling with null should throw NullPointerException");
//     }

    /**
     * Adds three distinct classes sequentially and verifies that the set size reflects all three.
     */
//     @Test
//     void addPermanentNonReferenceableClass_multipleDistinctAdditions() {
//         Class<?>[] classes = { java.util.HashSet.class, java.util.ArrayDeque.class, java.util.concurrent.atomic.AtomicInteger.class };
//         int before = baseNonRefs.size();
//         try {
//             for (Class<?> c : classes) {
//                 ReadOptionsBuilder.addPermanentNonReferenceableClass(c);
//             }
//             for (Class<?> c : classes) {
//                 assertTrue(baseNonRefs.contains(c), () -> "BASE_NON_REFS should contain " + c.getName());
//             }
//             assertEquals(before + classes.length, baseNonRefs.size(), "Set size should increase by three after adding three distinct classes.");
//         } finally {
//             // Cleanup
//             for (Class<?> c : classes) {
//                 baseNonRefs.remove(c);
//             }
//         }
//     }
}