package com.cedarsoftware.io.reflect.filters.field;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StaticFieldFilter_filter_Test {

    private StaticFieldFilter filter;

    /* -----------------------------------------------------------
     *  Test fixtures
     * ----------------------------------------------------------- */
    static class SampleClass {

        static int staticInt;

        int instanceInt;

        static final String STATIC_FINAL = "CONST";

        final String instanceFinal = "CONST";
    }

    /**
     * Additional class that contains the fields required by the JSON test cases.
     */
    static class TestClass {

        public static int STATIC_VALUE;

        public static final int STATIC_FINAL_VALUE = 42;

        private static int PRIVATE_STATIC_VALUE;

        protected static int PROTECTED_STATIC_VALUE;

        static volatile int STATIC_VOLATILE_VALUE;

        static transient int STATIC_TRANSIENT_VALUE;

        public int instanceValue;

        protected int PROTECTED_INSTANCE_VALUE;

        final int FINAL_INSTANCE_VALUE = 1;
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new StaticFieldFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance for safety.
        filter = null;
    }

    /**
     * Provides a stream of arguments: the {@link Field} to test,
     * the expected boolean result, and a description for readability.
     */
//     private static Stream<Arguments> fieldProvider() throws NoSuchFieldException {
//         return Stream.of(// static fields
//         Arguments.of(TestClass.class.getDeclaredField("STATIC_VALUE"), true, "The field is declared static; filter should return true."), Arguments.of(TestClass.class.getDeclaredField("STATIC_FINAL_VALUE"), true, "Field is declared static and final; filter should return true."), Arguments.of(TestClass.class.getDeclaredField("PRIVATE_STATIC_VALUE"), true, "Field is private static; filter should return true regardless of visibility."), Arguments.of(TestClass.class.getDeclaredField("PROTECTED_STATIC_VALUE"), true, "Field is protected static; filter should return true."), Arguments.of(TestClass.class.getDeclaredField("STATIC_VOLATILE_VALUE"), true, "Field is static volatile; filter should return true."), Arguments.of(TestClass.class.getDeclaredField("STATIC_TRANSIENT_VALUE"), true, "Field is static transient; filter should return true."), // instance fields
//         Arguments.of(TestClass.class.getDeclaredField("instanceValue"), false, "The field is an instance (non‑static) field; filter should return false."), Arguments.of(TestClass.class.getDeclaredField("FINAL_INSTANCE_VALUE"), false, "Field is final but not static (instance field); filter should return false."), Arguments.of(TestClass.class.getDeclaredField("PROTECTED_INSTANCE_VALUE"), false, "Protected instance field; filter should return false."), // enum constant (implicitly static)
//         Arguments.of(TestEnum.class.getField("ONE"), true, "Enum constant fields are implicitly static; filter should return true."));
//     }

    @Test
    void filter_staticField_returnsTrue() throws NoSuchFieldException {
        // given
        Field staticField = SampleClass.class.getDeclaredField("staticInt");
        // when
        boolean result = filter.filter(staticField);
        // then
        assertTrue(result, "Static fields should be accepted by the filter");
        // also verify that the modifier is indeed static (sanity check)
        assertTrue(Modifier.isStatic(staticField.getModifiers()));
    }

    @Test
    void filter_staticFinalField_returnsTrue() throws NoSuchFieldException {
        // given
        Field staticFinalField = SampleClass.class.getDeclaredField("STATIC_FINAL");
        // when
        boolean result = filter.filter(staticFinalField);
        // then
        assertTrue(result, "Static final fields should also be accepted by the filter");
    }

    @Test
    void filter_instanceField_returnsFalse() throws NoSuchFieldException {
        // given
        Field instanceField = SampleClass.class.getDeclaredField("instanceInt");
        // when
        boolean result = filter.filter(instanceField);
        // then
        assertFalse(result, "Instance fields should be rejected by the filter");
        assertFalse(Modifier.isStatic(instanceField.getModifiers()));
    }

    @Test
    void filter_instanceFinalField_returnsFalse() throws NoSuchFieldException {
        // given
        Field instanceFinalField = SampleClass.class.getDeclaredField("instanceFinal");
        // when
        boolean result = filter.filter(instanceFinalField);
        // then
        assertFalse(result, "Instance final fields should be rejected by the filter");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("fieldProvider")
    void filter_variousFields_returnsExpected(Field field, boolean expected, String description) {
        // The test description is already part of the display name via the @ParameterizedTest name attribute.
        boolean result = filter.filter(field);
        assertEquals(expected, result, () -> "Unexpected filter result for field '" + field.getName() + "'. " + description);
    }

    /**
     * Verifies that passing {@code null} to {@link StaticFieldFilter#filter(Field)}
     * results in a {@link NullPointerException}. The method dereferences the argument
     * without a null‑check, so the exception is expected.
     */
    @Test
    void filter_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> filter.filter(null), "Passing a null Field should cause a NullPointerException because the method dereferences the argument.");
    }
}