package com.cedarsoftware.io.reflect.filters.field;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModifierMaskFilter_filter_Test {

    /**
     * Simple class whose fields have a variety of modifiers for testing.
     */
    private static class Sample {

        public int publicField;

        private int privateField;

        protected static int protectedStaticField;

        final int finalField = 0;
    }

    /**
     * Additional class used by the JSON‑driven test cases.
     */
    private static class TestClass {

        public static int publicStaticField;

        private final int privateFinalField = 42;
    }

    /**
     * Provides field‑mask‑expected triples for the "filter_MatchingMask_ReturnsTrue"
     * group. Each argument mirrors a case from the supplied JSON.
     */
    private static Stream<Arguments> matchingMaskProvider() throws NoSuchFieldException {
        Field publicStatic = TestClass.class.getDeclaredField("publicStaticField");
        Field privateFinal = TestClass.class.getDeclaredField("privateFinalField");
        return Stream.of(// Mask includes PUBLIC; field is public static → should match.
        Arguments.of(publicStatic, Modifier.PUBLIC, true), // Mask includes PRIVATE; field is private final → should match.
        Arguments.of(privateFinal, Modifier.PRIVATE, true));
    }

    @Test
    @DisplayName("filter returns true for fields whose modifiers match the mask")
    void filterMatchesMask() throws NoSuchFieldException {
        // given
        Field publicField = Sample.class.getDeclaredField("publicField");
        Field privateField = Sample.class.getDeclaredField("privateField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        // when
        boolean publicResult = filter.filter(publicField);
        boolean privateResult = filter.filter(privateField);
        // then
        assertTrue(publicResult, "public field should match PUBLIC mask");
        assertFalse(privateResult, "private field should not match PUBLIC mask");
    }

    @Test
    @DisplayName("filter returns true for fields matching a composite mask")
    void filterMatchesCompositeMask() throws NoSuchFieldException {
        // given
        Field privateField = Sample.class.getDeclaredField("privateField");
        Field protectedStaticField = Sample.class.getDeclaredField("protectedStaticField");
        // mask that matches either PRIVATE or STATIC
        int compositeMask = Modifier.PRIVATE | Modifier.STATIC;
        ModifierMaskFilter filter = new ModifierMaskFilter(compositeMask);
        // when
        boolean privateResult = filter.filter(privateField);
        boolean protectedStaticResult = filter.filter(protectedStaticField);
        // then
        assertTrue(privateResult, "private field should match PRIVATE part of mask");
        assertTrue(protectedStaticResult, "protected static field should match STATIC part of mask");
    }

    @Test
    @DisplayName("filter returns false when mask does not intersect field modifiers")
    void filterNoMatch() throws NoSuchFieldException {
        // given
        Field finalField = Sample.class.getDeclaredField("finalField");
        // mask that looks for PUBLIC, which finalField is not
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        // when
        boolean result = filter.filter(finalField);
        // then
        assertFalse(result, "final field should not match PUBLIC mask");
    }

    @Test
    @DisplayName("filter with zero mask always returns false")
    void filterZeroMaskAlwaysFalse() throws NoSuchFieldException {
        // given
        Field anyField = Sample.class.getDeclaredField("publicField");
        ModifierMaskFilter filter = new ModifierMaskFilter(0);
        // when
        boolean result = filter.filter(anyField);
        // then
        assertFalse(result, "any field with zero mask should return false");
    }

    @ParameterizedTest(name = "[{index}] mask=0x{1} on field={0.name} → expected={2}")
    @MethodSource("matchingMaskProvider")
    @DisplayName("filter returns true when field modifiers intersect the mask (parameterized)")
    void filter_MatchingMask_ReturnsTrue(Field field, int mask, boolean expected) {
        // given
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);
        // when
        boolean result = filter.filter(field);
        // then
        assertEquals(expected, result, () -> String.format("Field '%s' with mask 0x%04X should return %s", field.getName(), mask, expected));
    }

    @Test
    @DisplayName("filter throws NullPointerException when passed a null Field")
    void filter_NullField_ThrowsNullPointerException() {
        // given
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        // when / then
        assertThrows(NullPointerException.class, () -> filter.filter(null), "Passing null to filter() should throw NullPointerException");
    }
}
