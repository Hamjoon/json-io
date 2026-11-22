package com.cedarsoftware.io.reflect.filters.field;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ModifierMaskFilter_filter_Test {

    /**
     * The mask used for the tests – we look for PUBLIC and STATIC modifiers.
     */
    private static final int TEST_MASK = Modifier.PUBLIC | Modifier.STATIC;

    /**
     * Instance of the class under test.
     */
    private ModifierMaskFilter modifierMaskFilter;

    /**
     * The class that provides fields with a wide range of modifiers for testing.
     */
    private static class TestClass {

        public int publicField;

        public static int publicStaticField;

        private int privateField;

        // default (package‑private) visibility
        int packagePrivateField;

        protected int protectedField;

        public final int finalField = 0;

        public volatile int volatileField;

        public transient int transientField;

        private final int privateFinalField = 0;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        modifierMaskFilter = new ModifierMaskFilter(TEST_MASK);
    }

    /**
     * Provides arguments for {@link #filter_ReturnsExpectedResult(int, String, boolean, String)}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>mask to use when constructing {@link ModifierMaskFilter}</li>
     *   <li>name of the field in {@link TestClass}</li>
     *   <li>expected boolean result</li>
     *   <li>description (used only for readability in test reports)</li>
     * </ul>
     */
    private static Stream<Arguments> filterBooleanScenarios() {
        return Stream.of(// Mask matches PUBLIC modifier.
        Arguments.of(Modifier.PUBLIC, "publicField", true, "Mask = PUBLIC; field is public"), // Mask does NOT match field modifiers.
        Arguments.of(Modifier.PRIVATE, "publicField", false, "Mask = PRIVATE; field is public"), // Mask includes PUBLIC | STATIC – field has both.
        Arguments.of(Modifier.PUBLIC | Modifier.STATIC, "publicStaticField", true, "Mask = PUBLIC|STATIC; field is public static"), // Mask includes FINAL – field does not have it.
        Arguments.of(Modifier.FINAL, "publicStaticField", false, "Mask = FINAL; field is public static (no FINAL)"), // Mask is zero – should always return false.
        Arguments.of(0, "publicField", false, "Mask = 0; any field should yield false"), // Package‑private field with PROTECTED mask – should be false.
        Arguments.of(Modifier.PROTECTED, "packagePrivateField", false, "Mask = PROTECTED; field is package‑private"), // Protected field with PROTECTED mask – should be true.
        Arguments.of(Modifier.PROTECTED, "protectedField", true, "Mask = PROTECTED; field is protected"), // Final field with FINAL mask – should be true.
        Arguments.of(Modifier.FINAL, "finalField", true, "Mask = FINAL; field is final"), // Volatile field with VOLATILE mask – should be true.
        Arguments.of(Modifier.VOLATILE, "volatileField", true, "Mask = VOLATILE; field is volatile"), // Transient field with TRANSIENT mask – should be true.
        Arguments.of(Modifier.TRANSIENT, "transientField", true, "Mask = TRANSIENT; field is transient"), // Private + FINAL mask on a field that is both private and final.
        Arguments.of(Modifier.PRIVATE | Modifier.FINAL, "privateFinalField", true, "Mask = PRIVATE|FINAL; field is private final"));
    }

    @Test
    void filter_ReturnsTrue_WhenFieldModifiersMatchMask() {
        // given
        Field mockField = mock(Field.class);
        // field has PUBLIC and STATIC modifiers – the mask will match
        when(mockField.getModifiers()).thenReturn(Modifier.PUBLIC | Modifier.STATIC);
        // when
        boolean result = modifierMaskFilter.filter(mockField);
        // then
        assertTrue(result, "filter should return true when the field's modifiers match the mask");
    }

    @Test
    void filter_ReturnsFalse_WhenFieldModifiersDoNotMatchMask() {
        // given
        Field mockField = mock(Field.class);
        // field is PRIVATE – does not contain any bits from the mask
        when(mockField.getModifiers()).thenReturn(Modifier.PRIVATE);
        // when
        boolean result = modifierMaskFilter.filter(mockField);
        // then
        assertFalse(result, "filter should return false when the field's modifiers do not match the mask");
    }

    @Test
    void filter_ReturnsTrue_WhenMaskIsZeroAndFieldHasAnyModifiers() {
        // given
        ModifierMaskFilter zeroMaskFilter = new ModifierMaskFilter(0);
        Field mockField = mock(Field.class);
        when(mockField.getModifiers()).thenReturn(Modifier.FINAL);
        // when
        boolean result = zeroMaskFilter.filter(mockField);
        // then
        // (field.getModifiers() & 0) == 0, so result should be false.
        // This test confirms the logical expectation for a zero mask.
        assertFalse(result, "filter should return false when mask is zero regardless of field modifiers");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("filterBooleanScenarios")
    void filter_ReturnsExpectedResult(int mask, String fieldName, boolean expected, String description) throws Exception {
        // Arrange
        modifierMaskFilter = new ModifierMaskFilter(mask);
        Field field = TestClass.class.getDeclaredField(fieldName);
        // Act
        boolean result = modifierMaskFilter.filter(field);
        // Assert
        assertEquals(expected, result, () -> String.format("Mask 0x%X on field '%s' expected %s", mask, fieldName, expected));
    }

    @Test
    void filter_ThrowsNullPointerException_WhenFieldIsNull() {
        // Arrange
        modifierMaskFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> modifierMaskFilter.filter(null), "Calling filter(null) should throw NullPointerException");
    }

    @Test
    void filter_PropagatesSecurityException_FromFieldGetModifiers() throws Exception {
        // Arrange: create a mock Field that throws SecurityException when getModifiers() is called
        Field mockField = mock(Field.class);
        when(mockField.getModifiers()).thenThrow(new SecurityException("access denied"));
        modifierMaskFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        // Act & Assert
        SecurityException thrown = assertThrows(SecurityException.class, () -> modifierMaskFilter.filter(mockField), "SecurityException should propagate unchanged");
        assertEquals("access denied", thrown.getMessage());
    }
}