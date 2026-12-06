package com.cedarsoftware.io.reflect.filters.field;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnumFieldFilter_filter_Test {

    private EnumFieldFilter filter;

    @BeforeEach
    void setupBeforeEach() {
        filter = new EnumFieldFilter();
    }

    /**
     * Provides {@link Field} instances (real or mocked) together with the expected
     * boolean result and a short description for each test case.
     */
//     static Stream<Arguments> booleanFieldProvider() throws NoSuchFieldException {
//         // 1. Non‑enum declaring class (java.lang.String)
//         Field stringValueField = String.class.getDeclaredField("value");
//         // 2. Enum fields that should be filtered (return true)
//         Field internalField = mock(Field.class);
//         when(internalField.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(internalField.getName()).thenReturn("internal");
//         Field enumValuesField = mock(Field.class);
//         when(enumValuesField.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(enumValuesField.getName()).thenReturn("ENUM$VALUES");
//         Field enumValuesMixedCaseField = mock(Field.class);
//         when(enumValuesMixedCaseField.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(enumValuesMixedCaseField.getName()).thenReturn("EnUm$VaLuEs");
//         Field hashField = mock(Field.class);
//         when(hashField.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(hashField.getName()).thenReturn("hash");
//         Field ordinalField = mock(Field.class);
//         when(ordinalField.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(ordinalField.getName()).thenReturn("ordinal");
//         // 3. Enum fields that should NOT be filtered (return false)
//         Field regularField = SampleEnum.class.getDeclaredField("regularField");
//         Field internalUpperCase = mock(Field.class);
//         when(internalUpperCase.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(internalUpperCase.getName()).thenReturn("INTERNAL");
//         Field hashUpperCase = mock(Field.class);
//         when(hashUpperCase.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(hashUpperCase.getName()).thenReturn("Hash");
//         Field enumValuesExtra = mock(Field.class);
//         when(enumValuesExtra.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(enumValuesExtra.getName()).thenReturn("enum$valuesExtra");
//         Field internalSuperset = mock(Field.class);
//         when(internalSuperset.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(internalSuperset.getName()).thenReturn("internalValue");
//         Field enumValuesUnderscore = mock(Field.class);
//         when(enumValuesUnderscore.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(enumValuesUnderscore.getName()).thenReturn("ENUM_VALUES");
//         Field dollarValuesOnly = mock(Field.class);
//         when(dollarValuesOnly.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(dollarValuesOnly.getName()).thenReturn("$VALUES");
//         Field ordinalWithSpace = mock(Field.class);
//         when(ordinalWithSpace.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(ordinalWithSpace.getName()).thenReturn("ordinal ");
//         Field emptyName = mock(Field.class);
//         when(emptyName.getDeclaringClass()).thenReturn(SampleEnum.class);
//         when(emptyName.getName()).thenReturn("");
//         return Stream.of(// non‑enum class
//         Arguments.of(stringValueField, false, "Non‑enum declaring class should always return false"), // true cases
//         Arguments.of(internalField, true, "Special field named exactly \"internal\" should be filtered (true)"), Arguments.of(enumValuesField, true, "Field named \"ENUM$VALUES\" (exact case) should be filtered (true)"), Arguments.of(enumValuesMixedCaseField, true, "Mixed‑case \"EnUm$VaLuEs\" should be filtered due to case‑insensitive match (true)"), Arguments.of(hashField, true, "Field named \"hash\" should be filtered (true)"), Arguments.of(ordinalField, true, "Field named \"ordinal\" should be filtered (true)"), // false cases (enum but not special)
//         Arguments.of(regularField, false, "User‑defined enum field should not be filtered (false)"), Arguments.of(internalUpperCase, false, "Upper‑case \"INTERNAL\" does not match case‑sensitive \"internal\" (false)"), Arguments.of(hashUpperCase, false, "Capitalised \"Hash\" does not match lower‑case \"hash\" (false)"), Arguments.of(enumValuesExtra, false, "\"enum$valuesExtra\" contains token but is not an exact match (false)"), Arguments.of(internalSuperset, false, "\"internalValue\" is a superset of \"internal\" (false)"), Arguments.of(enumValuesUnderscore, false, "\"ENUM_VALUES\" uses underscore instead of dollar sign (false)"), Arguments.of(dollarValuesOnly, false, "\"$VALUES\" lacks the required \"ENUM\" prefix (false)"), Arguments.of(ordinalWithSpace, false, "\"ordinal \" has trailing space – exact match fails (false)"), Arguments.of(emptyName, false, "Empty field name should never match (false)"));
//     }

    @Test
    void filter_ReturnsFalse_WhenDeclaringClassIsNotEnum() throws NoSuchFieldException {
        // Arrange: obtain a field from a non‑enum class (java.lang.String)
        Field field = String.class.getDeclaredField("value");
        // Act
        boolean result = filter.filter(field);
        // Assert
        assertFalse(result, "filter should return false for non‑enum declaring class");
    }

//     @Test
//     void filter_ReturnsTrue_ForInternalField() throws NoSuchFieldException {
//         // The synthetic "internal" field exists in enum classes.
//         Field field = SampleEnum.class.getDeclaredField("internal");
//         assertTrue(filter.filter(field), "filter should return true for field named 'internal'");
//     }

//     @Test
//     void filter_ReturnsTrue_ForEnumValuesField_IgnoringCase() throws NoSuchFieldException {
//         // The field name may appear as "ENUM$VALUES" (case‑insensitive check)
//         Field field = SampleEnum.class.getDeclaredField("ENUM$VALUES");
//         assertTrue(filter.filter(field), "filter should return true for field named 'ENUM$VALUES' (case‑insensitive)");
//     }

//     @Test
//     void filter_ReturnsTrue_ForHashField() throws NoSuchFieldException {
//         Field field = SampleEnum.class.getDeclaredField("hash");
//         assertTrue(filter.filter(field), "filter should return true for field named 'hash'");
//     }

//     @Test
//     void filter_ReturnsTrue_ForOrdinalField() throws NoSuchFieldException {
//         Field field = SampleEnum.class.getDeclaredField("ordinal");
//         assertTrue(filter.filter(field), "filter should return true for field named 'ordinal'");
//     }

//     @Test
//     void filter_ReturnsFalse_ForOtherEnumField() throws NoSuchFieldException {
//         // Regular user‑defined field inside the enum
//         Field field = SampleEnum.class.getDeclaredField("regularField");
//         assertFalse(filter.filter(field), "filter should return false for non‑special enum fields");
//     }

    /* -------------------------------------------------------------
     *  Parameterized tests for the boolean‑returning scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("booleanFieldProvider")
    void filter_ReturnsExpectedBoolean(Field field, boolean expected, String description) {
        // Act
        boolean result = filter.filter(field);
        // Assert
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Test for null argument – expect NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void filter_ThrowsNullPointerException_WhenFieldIsNull() {
        assertThrows(NullPointerException.class, () -> filter.filter(null), "Calling filter(null) should throw NullPointerException");
    }
}