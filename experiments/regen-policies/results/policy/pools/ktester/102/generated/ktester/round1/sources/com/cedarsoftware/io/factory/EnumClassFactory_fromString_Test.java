package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.Enum;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnumClassFactory_fromString_Test {

    private TestableEnumClassFactory factory;

    /**
     * Testable subclass that makes the protected {@code fromString} method public.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {

        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            // Not required for these tests
            return null;
        }

        /**
         * Exposes the protected {@code fromString} method for testing.
         */
        public Enum<?> callFromString(Class<?> enumClass, String name) {
            return super.fromString(enumClass, name);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new TestableEnumClassFactory();
    }

//     private static Stream<Arguments> successCases() {
//         return Stream.of(Arguments.of(MyEnum.class, "A", MyEnum.A), Arguments.of(MyEnum.class, "B", MyEnum.B), Arguments.of(AnotherEnum.class, "Z", AnotherEnum.Z), Arguments.of(SpecialCharEnum.class, "VALUE_1", SpecialCharEnum.VALUE_1), Arguments.of(CaseSensitiveEnum.class, "MixedCase", CaseSensitiveEnum.MixedCase));
//     }

//     private static Stream<Arguments> failureCases() {
//         return Stream.of(// name does not exist in enum
//         Arguments.of(MyEnum.class, "C", IllegalArgumentException.class, "Invalid enum name: 'C' does not exist in MyEnum"), // null string argument
//         Arguments.of(MyEnum.class, null, NullPointerException.class, "Null string argument should cause NullPointerException"), // null class argument
//         Arguments.of(null, "A", NullPointerException.class, "Null class argument should cause NullPointerException"), // non‑enum class supplied
//         Arguments.of(String.class, "ANY", IllegalArgumentException.class, "Non‑enum class (String) should result in IllegalArgumentException"), // case‑sensitive mismatch
//         Arguments.of(MyEnum.class, "a", IllegalArgumentException.class, "Lower‑case name does not match any constant (case‑sensitive)"), // whitespace‑padded name
//         Arguments.of(MyEnum.class, " A ", IllegalArgumentException.class, "Whitespace padded name should not be trimmed"), // empty string name
//         Arguments.of(MyEnum.class, "", IllegalArgumentException.class, "Empty string name should cause IllegalArgumentException"), // enum with no constants
//         Arguments.of(EmptyEnum.class, "ANY", IllegalArgumentException.class, "EmptyEnum has no constants; any name should fail"));
//     }

//     @Test
//     void fromString_returnsCorrectEnumConstant_whenNameMatches() {
//         // given
//         Class<TestEnum> enumClass = TestEnum.class;
//         String name = "TWO";
//         // when
//         Enum<?> result = factory.callFromString(enumClass, name);
//         // then
//         assertNotNull(result);
//         assertEquals(TestEnum.TWO, result);
//     }

//     @Test
//     void fromString_throwsIllegalArgumentException_whenNameDoesNotMatchAnyConstant() {
//         // given
//         Class<TestEnum> enumClass = TestEnum.class;
//         String invalidName = "FOUR";
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> factory.callFromString(enumClass, invalidName));
//     }

    @Test
    void fromString_throwsNullPointerException_whenEnumClassIsNull() {
        // given
        String name = "ONE";
        // when / then
        assertThrows(NullPointerException.class, () -> factory.callFromString(null, name));
    }

//     @Test
//     void fromString_throwsNullPointerException_whenNameIsNull() {
//         // given
//         Class<TestEnum> enumClass = TestEnum.class;
//         // when / then
//         assertThrows(NullPointerException.class, () -> factory.callFromString(enumClass, null));
//     }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successCases")
    void fromString_success(Class<?> enumClass, String name, Enum<?> expected) {
        // when
        Enum<?> result = factory.callFromString(enumClass, name);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(expected, result, "Enum constant should match expected value");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("failureCases")
    void fromString_failure(Class<?> enumClass, String name, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> factory.callFromString(enumClass, name), description);
    }
}