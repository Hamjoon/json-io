package com.cedarsoftware.io.reflect.filters.method;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NamedMethodFilter_filter_Test {

    /**
     * A sample class used in the tests.
     */
    private static final Class<?> SAMPLE_CLASS = String.class;

    /**
     * A sample method name used in the tests.
     */
    private static final String SAMPLE_METHOD = "toString";

    /**
     * Instance under test – created before each test method.
     */
    private NamedMethodFilter filter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh filter for every test to guarantee isolation.
        filter = new NamedMethodFilter(SAMPLE_CLASS, SAMPLE_METHOD);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required; nullify the reference for clarity.
        filter = null;
    }

    private static Stream<Arguments> filterBehaviorProvider() {
        return Stream.of(// both match → true
        Arguments.of(String.class, "toString", true, "Both the stored class and method name match the arguments; filter should return true."), // class differs → false
        Arguments.of(Integer.class, "toString", false, "Class does not match while method name matches; filter should return false."), // method name differs → false
        Arguments.of(String.class, "hashCode", false, "Class matches but method name does not; filter should return false."), // both differ → false
        Arguments.of(Integer.class, "hashCode", false, "Neither class nor method name match; filter should return false."));
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(// null clazz argument → NPE
        Arguments.of(null, "toString", NullPointerException.class, "Passing null for the class argument triggers a NullPointerException."), // null methodName argument → NPE
        Arguments.of(String.class, null, NullPointerException.class, "Stored class matches but methodName argument is null; NPE expected."), // both arguments null → false (first equality short‑circuits)
        Arguments.of(null, null, false, "Both arguments null – first equality returns false, no exception."));
    }

    /**
     * Helper that sets a private field (even if final) via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        // Remove final modifier if present (works on most JVMs for test purposes)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(target, value);
    }

    private static Stream<Arguments> storedNullProvider() {
        return Stream.of(// stored clazz null, methodName non‑null → NPE on this.clazz.equals(...)
        Arguments.of(null, "toString", NullPointerException.class, "Filter constructed with null stored class; calling filter triggers NPE."), // stored methodName null, clazz non‑null → NPE on this.methodName.equals(...)
        Arguments.of(String.class, null, NullPointerException.class, "Filter constructed with null stored method name; NPE expected on second equality."), // both stored fields null → NPE on first equality
        Arguments.of(null, null, NullPointerException.class, "Both stored fields null; first equality throws NPE."));
    }

    @Test
    void filter_returnsTrue_whenClassAndMethodMatch() {
        // given
        Class<?> clazz = SAMPLE_CLASS;
        String methodName = SAMPLE_METHOD;
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertTrue(result, "filter should return true when both class and method name match");
    }

    @Test
    void filter_returnsFalse_whenClassDoesNotMatch() {
        // given
        // different from SAMPLE_CLASS
        Class<?> differentClass = Integer.class;
        String methodName = SAMPLE_METHOD;
        // when
        boolean result = filter.filter(differentClass, methodName);
        // then
        assertFalse(result, "filter should return false when class does not match");
    }

    @Test
    void filter_returnsFalse_whenMethodNameDoesNotMatch() {
        // given
        Class<?> clazz = SAMPLE_CLASS;
        // different from SAMPLE_METHOD
        String differentMethod = "hashCode";
        // when
        boolean result = filter.filter(clazz, differentMethod);
        // then
        assertFalse(result, "filter should return false when method name does not match");
    }

    @Test
    void filter_returnsFalse_whenBothClassAndMethodDoNotMatch() {
        // given
        Class<?> differentClass = Integer.class;
        String differentMethod = "hashCode";
        // when
        boolean result = filter.filter(differentClass, differentMethod);
        // then
        assertFalse(result, "filter should return false when neither class nor method name match");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("filterBehaviorProvider")
    void filter_behaviour_normal(Class<?> clazz, String methodName, boolean expected, String _description) {
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertEquals(expected, result, () -> "Expected filter to return " + expected + " for class=" + clazz + ", methodName=" + methodName);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullArgumentProvider")
    void filter_nullArguments(Object clazzObj, String methodName, Object expected, String _description) {
        // may be null
        Class<?> clazz = (Class<?>) clazzObj;
        if (expected instanceof Class && ((Class<?>) expected).equals(NullPointerException.class)) {
            // Expect NPE
            assertThrows(NullPointerException.class, () -> filter.filter(clazz, methodName), _description);
        } else {
            // Expected boolean result
            boolean result = filter.filter(clazz, methodName);
            assertEquals(expected, result, () -> "Expected filter to return " + expected + " for clazz=" + clazz + ", methodName=" + methodName);
        }
    }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("storedNullProvider")
//     void filter_storedNulls(Object storedClazz, String storedMethodName, Class<?> expectedException, String _description) throws Exception {
//         // Re‑create a filter with valid values first
//         NamedMethodFilter customFilter = new NamedMethodFilter(String.class, "toString");
//         // Inject nulls as required
//         setPrivateField(customFilter, "clazz", storedClazz);
//         setPrivateField(customFilter, "methodName", storedMethodName);
//         // The arguments we pass to filter are arbitrary non‑null values; the outcome depends solely on stored fields.
//         Class<?> argClazz = Integer.class;
//         String argMethod = "hashCode";
//         // Expect a NullPointerException because the implementation dereferences the stored null field.
//         assertThrows(expectedException, () -> customFilter.filter(argClazz, argMethod), _description);
//     }
}