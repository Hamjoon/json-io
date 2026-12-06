package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class MetaUtils_getClassIfEnum_Test {

    /**
     * Manual (non‑enum) subclass of {@link java.lang.Enum}.
     */
//     private static final class ManualEnumSubclass extends Enum<ManualEnumSubclass> {

        private static final long serialVersionUID = 1L;

        private ManualEnumSubclass(String name, int ordinal) {
//             super(name, ordinal);
        }

        static final ManualEnumSubclass INSTANCE = new ManualEnumSubclass("INSTANCE", 0);
    }

    /**
     * Abstract manual subclass of {@link java.lang.Enum}.
     */
//     private static abstract class AbstractEnumSubclass extends Enum<AbstractEnumSubclass> {

        private static final long serialVersionUID = 1L;

        protected AbstractEnumSubclass(String name, int ordinal) {
//             super(name, ordinal);
        }
    }

    /**
     * Outer class containing a nested enum.
     */
    private static class OuterClass {

        enum InnerEnum {

            X, Y
        }
    }

    /**
     * Provides the normal (non‑exception) test cases.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the {@code Class<?>} input</li>
     *   <li>the expected {@link Optional} result (empty or containing a class)</li>
     * </ul>
     */
//     private static Stream<Arguments> classIfEnumNormalCases() {
//         return Stream.of(// Direct enum type
//         arguments(SimpleEnum.class, Optional.of(SimpleEnum.class)), // Regular non‑enum class
//         arguments(String.class, Optional.empty()), // Enum constant subclass (synthetic subclass of EnumWithConstantBody)
//         arguments(EnumWithConstantBody.RED.getClass(), Optional.of(EnumWithConstantBody.class)), // Primitive type
//         arguments(int.class, Optional.empty()), // Array type
//         arguments(String[].class, Optional.empty()), // Base Enum class itself
//         arguments(Enum.class, Optional.empty()), // Nested enum inside a regular class
//         arguments(OuterClass.InnerEnum.class, Optional.of(OuterClass.InnerEnum.class)));
//     }

    /**
     * Provides the exceptional test case (null argument).
     */
    private static Stream<Arguments> classIfEnumExceptionCases() {
        return Stream.of(arguments(null, NullPointerException.class));
    }

//     @Test
//     @DisplayName("When the supplied class is an enum, Optional.of(class) is returned")
//     void shouldReturnOptionalOfWhenClassIsEnum() {
//         // GIVEN
//         Class<?> enumClass = SampleEnum.class;
//         // WHEN
//         Optional<Class<?>> result = MetaUtils.getClassIfEnum(enumClass);
//         // THEN
//         assertTrue(result.isPresent(), "Result should be present for an enum class");
//         assertEquals(enumClass, result.get(), "Returned class should be the enum itself");
//     }

    @Test
    @DisplayName("When the supplied class is not an enum and not assignable from Enum, Optional.empty is returned")
    void shouldReturnEmptyWhenClassIsNotEnum() {
        // GIVEN
        Class<?> nonEnumClass = String.class;
        // WHEN
        Optional<Class<?>> result = MetaUtils.getClassIfEnum(nonEnumClass);
        // THEN
        assertFalse(result.isPresent(), "Result should be empty for a non‑enum class");
    }

//     @Test
//     @DisplayName("When the supplied class is a synthetic subclass of an enum constant, the enclosing enum is returned")
//     void shouldReturnEnclosingEnumForEnumConstantSubclass() {
//         // GIVEN
//         // synthetic subclass of SampleEnum
//         Class<?> constantClass = SampleEnum.ONE.getClass();
//         assertFalse(constantClass.isEnum(), "Enum constant class should not be an enum");
//         // WHEN
//         Optional<Class<?>> result = MetaUtils.getClassIfEnum(constantClass);
//         // THEN
//         assertTrue(result.isPresent(), "Result should be present for an enum constant subclass");
//         assertEquals(SampleEnum.class, result.get(), "Returned class should be the enclosing enum type");
//     }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("classIfEnumNormalCases")
    @DisplayName("MetaUtils.getClassIfEnum – normal scenarios")
    void shouldReturnExpectedOptionalForVariousClasses(Class<?> input, Optional<Class<?>> expected) {
        // WHEN
        Optional<Class<?>> result = MetaUtils.getClassIfEnum(input);
        // THEN
        assertEquals(expected, result, () -> "Unexpected result for input class: " + (input == null ? "null" : input.getName()));
    }

    @ParameterizedTest(name = "[{index}] null input throws {1}")
    @MethodSource("classIfEnumExceptionCases")
    @DisplayName("MetaUtils.getClassIfEnum – null argument handling")
    void shouldThrowWhenClassIsNull(Class<?> input, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> MetaUtils.getClassIfEnum(input), "Expected a " + expectedException.getSimpleName() + " when input is null");
    }
}