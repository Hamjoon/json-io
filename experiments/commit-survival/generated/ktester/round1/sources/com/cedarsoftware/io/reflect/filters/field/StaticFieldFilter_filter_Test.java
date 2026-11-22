package com.cedarsoftware.io.reflect.filters.field;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class StaticFieldFilter_filter_Test {

    private StaticFieldFilter filter;

    /**
     * A simple class that contains both static and instance fields for testing.
     */
    private static class Sample {

        static int staticInt;

        static String staticString;

        int instanceInt;

        String instanceString;
    }

    /**
     * Class that contains fields with many different modifier combinations.
     */
    private static class TestClass {

        public static int STATIC_FIELD;

        private static int PRIVATE_STATIC_FIELD;

        static final int FINAL_STATIC_FIELD = 0;

        protected static int PROTECTED_STATIC_FIELD;

        // package‑private
        static int PACKAGE_STATIC_FIELD;

        static volatile int STATIC_VOLATILE_FIELD;

        static transient int STATIC_TRANSIENT_FIELD;

        // “final volatile” is illegal – keep it final (static) for the test purpose
        static final int STATIC_FINAL_VOLATILE_FIELD = 0;

        static final int STATIC_FINAL_TRANSIENT_FIELD = 0;

        int instanceField;
    }

    /**
     * Additional class to verify protected/package/static visibility handling.
     */
    private static class AdditionalTestClass {

        protected static int PROTECTED_STATIC_FIELD;

        // package‑private
        static int PACKAGE_STATIC_FIELD;

        static volatile int STATIC_VOLATILE_FIELD;

        static transient int STATIC_TRANSIENT_FIELD;

        // “final volatile” is illegal – keep it final (static) for the test purpose
        static final int STATIC_FINAL_VOLATILE_FIELD = 0;

        static final int STATIC_FINAL_TRANSIENT_FIELD = 0;

        final int FINAL_INSTANCE_FIELD = 0;

        volatile int VOLATILE_INSTANCE_FIELD;

        transient int TRANSIENT_INSTANCE_FIELD;
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new StaticFieldFilter();
    }

    /**
     * Provides a stream of arguments where each argument consists of:
     *   - a {@link Field} instance
     *   - the expected boolean result of {@link StaticFieldFilter#filter(Field)}
     *
     * The list mirrors the JSON test cases supplied in the task description.
     */
//     private static Stream<Arguments> staticAndInstanceFieldProvider() throws NoSuchFieldException {
//         return Stream.of(// public static field
//         arguments(TestClass.class.getDeclaredField("STATIC_FIELD"), true), // non‑static instance field
//         arguments(TestClass.class.getDeclaredField("instanceField"), false), // private static field
//         arguments(TestClass.class.getDeclaredField("PRIVATE_STATIC_FIELD"), true), // static final field
//         arguments(TestClass.class.getDeclaredField("FINAL_STATIC_FIELD"), true), // protected static field (from AdditionalTestClass)
//         arguments(AdditionalTestClass.class.getDeclaredField("PROTECTED_STATIC_FIELD"), true), // package‑private static field (default visibility)
//         arguments(AdditionalTestClass.class.getDeclaredField("PACKAGE_STATIC_FIELD"), true), // static volatile field
//         arguments(AdditionalTestClass.class.getDeclaredField("STATIC_VOLATILE_FIELD"), true), // static transient field
//         arguments(AdditionalTestClass.class.getDeclaredField("STATIC_TRANSIENT_FIELD"), true), // static final (formerly volatile) field
//         arguments(AdditionalTestClass.class.getDeclaredField("STATIC_FINAL_VOLATILE_FIELD"), true), // static final transient field
//         arguments(AdditionalTestClass.class.getDeclaredField("STATIC_FINAL_TRANSIENT_FIELD"), true), // synthetic enum $VALUES field (static)
//         arguments(SampleEnum.class.getDeclaredField("$VALUES"), true), // final instance field (non‑static)
//         arguments(AdditionalTestClass.class.getDeclaredField("FINAL_INSTANCE_FIELD"), false), // volatile instance field (non‑static)
//         arguments(AdditionalTestClass.class.getDeclaredField("VOLATILE_INSTANCE_FIELD"), false), // transient instance field (non‑static)
//         arguments(AdditionalTestClass.class.getDeclaredField("TRANSIENT_INSTANCE_FIELD"), false));
//     }

    @Test
    void filter_returnsTrue_forStaticIntField() throws NoSuchFieldException {
        // given
        Field staticField = Sample.class.getDeclaredField("staticInt");
        // when
        boolean result = filter.filter(staticField);
        // then
        assertTrue(result, "Static int field should be accepted by the filter");
    }

    @Test
    void filter_returnsTrue_forStaticStringField() throws NoSuchFieldException {
        // given
        Field staticField = Sample.class.getDeclaredField("staticString");
        // when
        boolean result = filter.filter(staticField);
        // then
        assertTrue(result, "Static String field should be accepted by the filter");
    }

    @Test
    void filter_returnsFalse_forInstanceIntField() throws NoSuchFieldException {
        // given
        Field instanceField = Sample.class.getDeclaredField("instanceInt");
        // when
        boolean result = filter.filter(instanceField);
        // then
        assertFalse(result, "Instance int field should be rejected by the filter");
    }

    @Test
    void filter_returnsFalse_forInstanceStringField() throws NoSuchFieldException {
        // given
        Field instanceField = Sample.class.getDeclaredField("instanceString");
        // when
        boolean result = filter.filter(instanceField);
        // then
        assertFalse(result, "Instance String field should be rejected by the filter");
    }

    @Test
    void filter_throwsNullPointerException_whenFieldIsNull() {
        // given
        Field nullField = null;
        // when / then
        assertThrows(NullPointerException.class, () -> filter.filter(nullField), "Passing null should result in a NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] Field {0} expected static={1}")
    @MethodSource("staticAndInstanceFieldProvider")
    void filter_behaviour_matchesExpectation(Field field, boolean expected) {
        // The filter only inspects the field's modifiers; no need to make it accessible.
        boolean actual = filter.filter(field);
        assertEquals(expected, actual, () -> String.format("Field %s should be %s", field.getName(), expected ? "static (true)" : "non‑static (false)"));
    }

    /**
     * Explicit test for the null‑argument case, kept separate from the
     * parameterised suite for clearer failure diagnostics.
     */
    @Test
    void filter_throwsNullPointerException_forNullArgument() {
        assertThrows(NullPointerException.class, () -> filter.filter(null), "Passing null should result in a NullPointerException");
    }
}