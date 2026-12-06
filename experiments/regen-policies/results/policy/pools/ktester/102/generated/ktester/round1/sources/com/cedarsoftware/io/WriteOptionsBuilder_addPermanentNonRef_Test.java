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
import java.time.DayOfWeek;
import java.util.AbstractList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNonRef_Test {

    /**
     * Holds a reference to the private static field {@code BASE_NON_REFS}.
     */
    private static Set<Class<?>> baseNonRefs;

    class LocalInnerClass {
    }

//     class LocalInnerClass {
    }

    /* --------------------------------------------------------------------- */
    static class StaticNested {
    }

//     class LocalInnerClass {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test suite.
//         Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) (f.get(null));
        baseNonRefs = set;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseNonRefs.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any modifications made by a test.
        baseNonRefs.clear();
    }

    /**
     * Supplies a stream of class objects covering concrete, primitive, array,
     * interface, enum, annotation, abstract and nested types.
     */
    private static Stream<Arguments> provideVariousClassTypes() {
        return Stream.of(Arguments.of(String.class), Arguments.of(int.class), Arguments.of(String[].class), Arguments.of(List.class), Arguments.of(DayOfWeek.class), Arguments.of(Override.class), Arguments.of(AbstractList.class), Arguments.of(WriteOptionsBuilder_addPermanentNonRef_Test.StaticNested.class));
    }

    @Test
    void addPermanentNonRef_registersClassInBaseSet() {
        // GIVEN – the base set is empty (guaranteed by @BeforeEach)
        // WHEN – we register a class permanently
//         WriteOptionsBuilder.addPermanentNonRef(String.class);
        // THEN – the class must be present in the internal static set
        assertTrue(baseNonRefs.contains(String.class), "BASE_NON_REFS should contain the class that was added via addPermanentNonRef");
    }

//     @Test
//     void addPermanentNonRef_isIdempotent() {
//         // GIVEN – a class already registered
//         WriteOptionsBuilder.addPermanentNonRef(Integer.class);
//         assertTrue(baseNonRefs.contains(Integer.class));
//         // WHEN – we register the same class again
//         WriteOptionsBuilder.addPermanentNonRef(Integer.class);
//         // THEN – the set still contains the class and its size has not increased
//         assertTrue(baseNonRefs.contains(Integer.class));
//         assertEquals(1, baseNonRefs.size(), "Adding the same class twice should not create duplicate entries");
//     }

//     @Test
//     void addPermanentNonRef_allowsNullWithoutAdding() {
//         // GIVEN – a clean set
//         assertTrue(baseNonRefs.isEmpty());
//         // WHEN – null is passed (ConcurrentSet permits null, but we treat it as a no‑op for safety)
//         // The method does not explicitly guard against null, so we simply invoke it.
//         // If the implementation throws, the test will fail, which is acceptable.
//         WriteOptionsBuilder.addPermanentNonRef(null);
//         // THEN – the set should still be empty (null is not a valid class entry)
//         assertTrue(baseNonRefs.isEmpty(), "BASE_NON_REFS should remain empty when null is supplied");
//     }

    /**
     * Verify that a {@code null} argument results in a {@link NullPointerException}.
     * The underlying {@code ConcurrentSet} does not accept {@code null} elements.
     */
//     @Test
//     void addPermanentNonRef_nullThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNonRef(null), "Passing null should throw NullPointerException");
//     }

    /**
     * Parameterized test that checks a variety of class kinds are accepted
     * and stored in {@code BASE_NON_REFS}.
     */
//     @ParameterizedTest(name = "{index} => clazz={0}")
//     @MethodSource("provideVariousClassTypes")
//     void addPermanentNonRef_acceptsVariousClassTypes(Class<?> clazz) {
//         // WHEN
//         WriteOptionsBuilder.addPermanentNonRef(clazz);
//         // THEN
//         assertTrue(baseNonRefs.contains(clazz), () -> ("BASE_NON_REFS should contain " + clazz.getName()) + " after registration");
//     }

    /**
     * Tests that a local inner class (defined inside the test method) can be
     * added to the permanent non‑reference set.
     */
//     @Test
//     void addPermanentNonRef_acceptsLocalInnerClass() {
//         // local inner class definition
//         class LocalInnerClass {
//         }
//         WriteOptionsBuilder.addPermanentNonRef(LocalInnerClass.class);
//         // THEN
//         assertTrue(baseNonRefs.contains(LocalInnerClass.class), "BASE_NON_REFS should contain the local inner class after registration");
//     }

    /**
     * Adds several distinct classes sequentially and verifies that the set
     * size grows accordingly and that all classes are present.
     */
//     @Test
//     void addPermanentNonRef_multipleDistinctClasses() {
//         Class<?>[] classes = new Class<?>[] { Integer.class, Double.class, Boolean.class };
//         int expectedSize = 0;
//         for (Class<?> clazz : classes) {
//             // WHEN
//             WriteOptionsBuilder.addPermanentNonRef(clazz);
//             expectedSize++;
//             // THEN – after each addition
//             assertTrue(baseNonRefs.contains(clazz), () -> ("BASE_NON_REFS should contain " + clazz.getName()) + " after addition");
//             assertEquals(expectedSize, baseNonRefs.size(), "BASE_NON_REFS size should increase by 1 after adding a new distinct class");
//         }
//     }

    /**
     * Confirms that adding the same class twice does not change the size of the set.
     */
//     @Test
//     void addPermanentNonRef_idempotentSizeVerification() {
//         // GIVEN – first addition
//         WriteOptionsBuilder.addPermanentNonRef(String.class);
//         int sizeAfterFirstAdd = baseNonRefs.size();
//         assertTrue(baseNonRefs.contains(String.class));
//         // WHEN – second addition of the same class
//         WriteOptionsBuilder.addPermanentNonRef(String.class);
//         // THEN – size unchanged
//         assertEquals(sizeAfterFirstAdd, baseNonRefs.size(), "Adding the same class again must not change the set size");
//         assertTrue(baseNonRefs.contains(String.class), "BASE_NON_REFS should still contain the class after the second add");
//     }
}