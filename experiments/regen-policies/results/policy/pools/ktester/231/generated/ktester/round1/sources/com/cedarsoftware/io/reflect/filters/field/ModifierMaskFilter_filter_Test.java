package com.cedarsoftware.io.reflect.filters.field;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModifierMaskFilter_filter_Test {

    private ModifierMaskFilter filter;

    /**
     * Helper class that defines fields with a variety of modifiers.
     */
    private static class Sample {

        public int publicField;

        private int privateField;

        protected static int protectedStaticField;

        static final int staticFinalField = 0;

        final int finalField = 0;

        private static final int privateStaticFinalField = 0;

        protected volatile int protectedVolatileField;

        // package‑private (no explicit modifier)
        int packageField;
    }

    @BeforeEach
    void setupBeforeEach() {
        // The filter instance will be created per test case where needed.
        // Keeping the field null here; each test will initialise its own instance.
        filter = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        filter = null;
    }

    /**
     * Helper to obtain a {@link Field} instance from {@link Sample} by name.
     */
    private static Field getField(String name) throws NoSuchFieldException {
        return Sample.class.getDeclaredField(name);
    }

    /**
     * Cases where the mask should match at least one modifier bit (expected true).
     */
    static Stream<Arguments> trueMaskMatchesProvider() {
        return Stream.of(// public field, PUBLIC mask
        Arguments.of(Modifier.PUBLIC, "publicField", true), // private static final field, mask STATIC|FINAL
        Arguments.of(Modifier.STATIC | Modifier.FINAL, "privateStaticFinalField", true), // protected volatile field, VOLATILE mask
        Arguments.of(Modifier.VOLATILE, "protectedVolatileField", true));
    }

    /**
     * Cases where the mask does NOT match any modifier bits (expected false).
     */
    static Stream<Arguments> falseMaskNoMatchProvider() {
        return Stream.of(// public field, PRIVATE mask
        Arguments.of(Modifier.PRIVATE, "publicField", false), // public field, STATIC mask
        Arguments.of(Modifier.STATIC, "publicField", false), // any field, zero mask
        Arguments.of(0, "privateStaticFinalField", false), // undefined high bit (0x8000) with package‑private field
        Arguments.of(0x8000, "packageField", false));
    }

    /**
     * Cases where the mask contains multiple bits and at least one matches (expected true).
     */
    static Stream<Arguments> trueMultipleBitsProvider() {
        return Stream.of(// PUBLIC | PRIVATE mask, public field
        Arguments.of(Modifier.PUBLIC | Modifier.PRIVATE, "publicField", true), // STATIC | FINAL mask, private static final field
        Arguments.of(Modifier.STATIC | Modifier.FINAL, "privateStaticFinalField", true));
    }

    /**
     * Cases where the mask contains multiple bits but none match (expected false).
     */
    static Stream<Arguments> falseMultipleBitsProvider() {
        return Stream.of(// STATIC | TRANSIENT mask, public field (neither)
        Arguments.of(Modifier.STATIC | Modifier.TRANSIENT, "publicField", false), // PRIVATE | FINAL mask, public field (neither)
        Arguments.of(Modifier.PRIVATE | Modifier.FINAL, "publicField", false));
    }

    /**
     * Cases with a negative mask (all bits set).
     */
    static Stream<Arguments> negativeMaskProvider() {
        return Stream.of(// -1 mask, public field → true (public modifier is non‑zero)
        Arguments.of(-1, "publicField", true), // -1 mask, package‑private field → false (modifier value is 0)
        Arguments.of(-1, "packageField", false));
    }

    /**
     * Cases where the mask mixes undefined bits with defined bits.
     */
    static Stream<Arguments> undefinedBitsMixedProvider() {
        return Stream.of(// undefined 0x8000 + PUBLIC, public field → true
        Arguments.of(0x8000 | Modifier.PUBLIC, "publicField", true), // undefined 0x8000 + PRIVATE, public field → false
        Arguments.of(0x8000 | Modifier.PRIVATE, "publicField", false));
    }

    /**
     * Cases using a full mask (all defined bits set).
     */
    static Stream<Arguments> fullMaskProvider() {
        return Stream.of(// Integer.MAX_VALUE, public field → true
        Arguments.of(Integer.MAX_VALUE, "publicField", true), // Integer.MAX_VALUE, package‑private field → false
        Arguments.of(Integer.MAX_VALUE, "packageField", false));
    }

    @Test
    void filter_returnsTrue_whenMaskMatchesPublicModifier() throws Exception {
        Field field = getField("publicField");
        filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue(filter.filter(field), "Public field should match PUBLIC mask");
    }

    @Test
    void filter_returnsFalse_whenMaskDoesNotMatchPublicModifier() throws Exception {
        Field field = getField("publicField");
        filter = new ModifierMaskFilter(Modifier.PRIVATE);
        assertFalse(filter.filter(field), "Public field should not match PRIVATE mask");
    }

    @Test
    void filter_returnsTrue_whenMaskMatchesStaticModifier() throws Exception {
        Field field = getField("protectedStaticField");
        filter = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue(filter.filter(field), "Static field should match STATIC mask");
    }

    @Test
    void filter_returnsTrue_whenMaskMatchesMultipleModifiers() throws Exception {
        Field field = getField("staticFinalField");
        // Mask includes both STATIC and FINAL bits.
        filter = new ModifierMaskFilter(Modifier.STATIC | Modifier.FINAL);
        assertTrue(filter.filter(field), "Field with STATIC and FINAL should match combined mask");
    }

    @Test
    void filter_returnsFalse_whenMaskDoesNotMatchAnyModifier() throws Exception {
        Field field = getField("privateField");
        filter = new ModifierMaskFilter(Modifier.PUBLIC | Modifier.PROTECTED);
        assertFalse(filter.filter(field), "Private field should not match PUBLIC|PROTECTED mask");
    }

    @Test
    void filter_returnsFalse_whenMaskIsZero() throws Exception {
        Field field = getField("finalField");
        filter = new ModifierMaskFilter(0);
        assertFalse(filter.filter(field), "Any field with zero mask should return false");
    }

    @ParameterizedTest(name = "[{index}] mask=0x{0} field={1} → true")
    @MethodSource("trueMaskMatchesProvider")
    void filter_returnsTrue_whenMaskMatches(int mask, String fieldName, boolean expected) throws Exception {
        Field field = getField(fieldName);
        filter = new ModifierMaskFilter(mask);
        assertEquals(expected, filter.filter(field), () -> String.format("Mask 0x%X should match field %s", mask, fieldName));
    }

    @ParameterizedTest(name = "[{index}] mask=0x{0} field={1} → false")
    @MethodSource("falseMaskNoMatchProvider")
    void filter_returnsFalse_whenMaskDoesNotMatch(int mask, String fieldName, boolean expected) throws Exception {
        Field field = getField(fieldName);
        filter = new ModifierMaskFilter(mask);
        assertEquals(expected, filter.filter(field), () -> String.format("Mask 0x%X should NOT match field %s", mask, fieldName));
    }

    @ParameterizedTest(name = "[{index}] mask=0x{0} field={1} → true (multiple bits)")
    @MethodSource("trueMultipleBitsProvider")
    void filter_returnsTrue_whenMaskContainsAnyMatchingBit(int mask, String fieldName, boolean expected) throws Exception {
        Field field = getField(fieldName);
        filter = new ModifierMaskFilter(mask);
        assertEquals(expected, filter.filter(field));
    }

    @ParameterizedTest(name = "[{index}] mask=0x{0} field={1} → false (multiple bits)")
    @MethodSource("falseMultipleBitsProvider")
    void filter_returnsFalse_whenMaskMultipleBitsNoMatch(int mask, String fieldName, boolean expected) throws Exception {
        Field field = getField(fieldName);
        filter = new ModifierMaskFilter(mask);
        assertEquals(expected, filter.filter(field));
    }

    @ParameterizedTest(name = "[{index}] mask={0} field={1} → {2}")
    @MethodSource("negativeMaskProvider")
    void filter_behavior_withNegativeMask(int mask, String fieldName, boolean expected) throws Exception {
        Field field = getField(fieldName);
        filter = new ModifierMaskFilter(mask);
        assertEquals(expected, filter.filter(field));
    }

    @ParameterizedTest(name = "[{index}] mask=0x{0} field={1} → {2}")
    @MethodSource("undefinedBitsMixedProvider")
    void filter_behavior_withUndefinedBits(int mask, String fieldName, boolean expected) throws Exception {
        Field field = getField(fieldName);
        filter = new ModifierMaskFilter(mask);
        assertEquals(expected, filter.filter(field));
    }

    @ParameterizedTest(name = "[{index}] mask=Integer.MAX_VALUE field={1} → {2}")
    @MethodSource("fullMaskProvider")
    void filter_behavior_withFullMask(int mask, String fieldName, boolean expected) throws Exception {
        Field field = getField(fieldName);
        filter = new ModifierMaskFilter(mask);
        assertEquals(expected, filter.filter(field));
    }

    @Test
    void filter_throws_NullPointerException_whenFieldIsNull() {
        filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertThrows(NullPointerException.class, () -> filter.filter(null), "Passing a null Field should throw NullPointerException");
    }
}
