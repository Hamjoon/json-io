package com.cedarsoftware.io.reflect.filters.field;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EnumFieldFilter_filter_Test {

    private EnumFieldFilter filter;

    /**
     * Regular (non‑enum) class used to verify that non‑enum declaring classes always return false.
     */
    private static class NonEnumClass {

        public String someField;
    }

    /**
     * Helper class that contains a static field named {@code ENUM$VALUES}
     * (used to verify that the filter works on non‑enum classes that happen
     * to have such a field).
     */
    private static class EnumValuesHolder {

        static final Object ENUM$VALUES = new Object();
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new EnumFieldFilter();
    }

    /**
     * Supplies the combinations of enum class and field name that must be filtered.
     */
//     private static Stream<Arguments> filteredFieldProvider() {
//         return Stream.of(Arguments.of(TestEnum.class, "internal"), // case‑insensitive match
//         Arguments.of(TestEnum.class, "hash"), Arguments.of(TestEnum.class, "ordinal"), Arguments.of(EnumValuesHolder.class, "ENUM$VALUES"));
//     }

    /**
     * Supplies the combinations of enum class and field name that must NOT be filtered.
     */
//     private static Stream<Arguments> nonFilteredFieldProvider() {
//         return Stream.of(// Regular enum field that is not part of the filter list
//         Arguments.of(TestEnum.class, "other"), // Synthetic‑looking field with a different name
//         Arguments.of(TestEnum.class, "$VALUES"), // Enum constant fields (the compiler‑generated static final fields)
//         Arguments.of(TestEnum.class, "ONE"), Arguments.of(TestEnum.class, "TWO"));
//     }

    @Test
    @DisplayName("filter returns false when the declaring class is not an enum")
    void testNonEnumClassReturnsFalse() throws NoSuchFieldException {
        Field field = NonEnumClass.class.getDeclaredField("someField");
        assertFalse(filter.filter(field), "Non‑enum fields must not be filtered");
    }

//     @Test
//     @DisplayName("filter returns true for enum field named \"internal\"")
//     void testEnumInternalFieldTrue() throws NoSuchFieldException {
//         Field field = SampleEnum.class.getDeclaredField("internal");
//         assertTrue(filter.filter(field), "\"internal\" field should be filtered");
//     }

//     @Test
//     @DisplayName("filter returns true for enum field named \"ENUM$VALUES\" (case‑insensitive)")
//     void testEnumValuesFieldTrue() throws NoSuchFieldException {
//         Field field = SampleEnum.class.getDeclaredField("ENUM$VALUES");
//         assertTrue(filter.filter(field), "\"ENUM$VALUES\" field should be filtered");
//     }

//     @Test
//     @DisplayName("filter returns true for enum field named \"hash\"")
//     void testEnumHashFieldTrue() throws NoSuchFieldException {
//         Field field = SampleEnum.class.getDeclaredField("hash");
//         assertTrue(filter.filter(field), "\"hash\" field should be filtered");
//     }

//     @Test
//     @DisplayName("filter returns true for enum field named \"ordinal\"")
//     void testEnumOrdinalFieldTrue() throws NoSuchFieldException {
//         Field field = SampleEnum.class.getDeclaredField("ordinal");
//         assertTrue(filter.filter(field), "\"ordinal\" field should be filtered");
//     }

//     @Test
//     @DisplayName("filter returns false for other enum fields")
//     void testEnumOtherFieldFalse() throws NoSuchFieldException {
//         Field field = SampleEnum.class.getDeclaredField("normal");
//         assertFalse(filter.filter(field), "Non‑filtered enum fields should return false");
//     }

//     @Test
//     @DisplayName("filter returns false for enum constant fields (e.g., ONE, TWO)")
//     void testEnumConstantFieldsFalse() throws NoSuchFieldException {
//         Field fieldOne = SampleEnum.class.getDeclaredField("ONE");
//         Field fieldTwo = SampleEnum.class.getDeclaredField("TWO");
//         assertFalse(filter.filter(fieldOne), "Enum constant field ONE should not be filtered");
//         assertFalse(filter.filter(fieldTwo), "Enum constant field TWO should not be filtered");
//     }

    @Test
    @DisplayName("filter returns false when the declaring class is not an enum (java.lang.String)")
    void nonEnumClassStringFieldReturnsFalse() throws NoSuchFieldException {
        // private char[] value;
        Field field = String.class.getDeclaredField("value");
        assertFalse(filter.filter(field), "Fields of non‑enum classes must never be filtered");
    }

    @Test
    @DisplayName("filter returns false when the declaring class is not an enum (custom class)")
    void nonEnumClassCustomReturnsFalse() throws NoSuchFieldException {
        Field field = NonEnumClass.class.getDeclaredField("someField");
        assertFalse(filter.filter(field), "Fields of non‑enum classes must never be filtered");
    }

    /**
     * Parameterized test for all field names that the filter is expected to accept
     * (i.e., return {@code true}).
     */
    @ParameterizedTest(name = "[{index}] Enum {0} field \"{1}\" should be filtered")
    @MethodSource("filteredFieldProvider")
    @DisplayName("filter returns true for fields that must be filtered")
    void filteredFieldsReturnTrue(Class<?> enumClass, String fieldName) throws Exception {
        Field field = enumClass.getDeclaredField(fieldName);
        assertTrue(filter.filter(field), () -> String.format("Field \"%s\" on enum %s should be filtered (true)", fieldName, enumClass.getSimpleName()));
    }

    /**
     * Parameterized test for fields that must NOT be filtered (i.e., return {@code false}).
     */
    @ParameterizedTest(name = "[{index}] Enum {0} field \"{1}\" should NOT be filtered")
    @MethodSource("nonFilteredFieldProvider")
    @DisplayName("filter returns false for fields that must not be filtered")
    void nonFilteredFieldsReturnFalse(Class<?> enumClass, String fieldName) throws Exception {
        Field field = enumClass.getDeclaredField(fieldName);
        assertFalse(filter.filter(field), () -> String.format("Field \"%s\" on enum %s should NOT be filtered (false)", fieldName, enumClass.getSimpleName()));
    }

    @Test
    @DisplayName("filter throws NullPointerException when argument is null")
    void filterNullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> filter.filter(null), "Calling filter(null) should throw NullPointerException");
    }
}