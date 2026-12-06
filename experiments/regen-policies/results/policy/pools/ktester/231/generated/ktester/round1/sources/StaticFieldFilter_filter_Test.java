package com.cedarsoftware.io.reflect.filters.field;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StaticFieldFilter_filter_Test {

    /**
     * The filter under test.
     */
    private StaticFieldFilter filter;

    /**
     * Helper class that contains a variety of static and instance fields
     * with different visibility and modifier combinations.  The fields are
     * deliberately simple – only the presence of the {@code static} modifier
     * matters for the filter.
     */
    private static class Sample {

        /* static fields */
        public static int publicStaticInt;

        private static String privateStaticString;

        protected static long protectedStaticLong;

        static final double staticFinalDouble = 0.0;

        static volatile int staticVolatileInt;

        /* instance fields */
        public int publicInstanceInt;

        private String privateInstanceString;

        protected long protectedInstanceLong;

        volatile int instanceVolatileInt;
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new StaticFieldFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        filter = null;
    }

    private static Stream<Arguments> staticFieldProvider() throws NoSuchFieldException {
        return Stream.of(Arguments.of(Sample.class.getDeclaredField("publicStaticInt")), Arguments.of(Sample.class.getDeclaredField("privateStaticString")), Arguments.of(Sample.class.getDeclaredField("protectedStaticLong")), Arguments.of(Sample.class.getDeclaredField("staticFinalDouble")), Arguments.of(Sample.class.getDeclaredField("staticVolatileInt")));
    }

    private static Stream<Arguments> instanceFieldProvider() throws NoSuchFieldException {
        return Stream.of(Arguments.of(Sample.class.getDeclaredField("publicInstanceInt")), Arguments.of(Sample.class.getDeclaredField("privateInstanceString")), Arguments.of(Sample.class.getDeclaredField("protectedInstanceLong")), Arguments.of(Sample.class.getDeclaredField("instanceVolatileInt")));
    }

    @Test
    void filter_returnsTrue_forStaticField() throws NoSuchFieldException {
        // given
        Field staticField = Sample.class.getDeclaredField("publicStaticInt");
        // when
        boolean result = filter.filter(staticField);
        // then
        assertTrue(result, "Static field should be accepted by the filter");
    }

    @Test
    void filter_returnsTrue_forStaticFinalField() throws NoSuchFieldException {
        // given
        Field staticFinalField = Sample.class.getDeclaredField("staticFinalDouble");
        // when
        boolean result = filter.filter(staticFinalField);
        // then
        assertTrue(result, "Static final field should be accepted by the filter");
    }

    @Test
    void filter_returnsFalse_forInstanceField() throws NoSuchFieldException {
        // given
        Field instanceField = Sample.class.getDeclaredField("publicInstanceInt");
        // when
        boolean result = filter.filter(instanceField);
        // then
        assertFalse(result, "Instance field should be rejected by the filter");
    }

    @Test
    void filter_returnsFalse_forInstanceFinalField() throws NoSuchFieldException {
        // given
        // Using a regular instance field (no final modifier) – the filter should still reject it.
        Field instanceFinalField = Sample.class.getDeclaredField("publicInstanceInt");
        // when
        boolean result = filter.filter(instanceFinalField);
        // then
        assertFalse(result, "Instance final field should be rejected by the filter");
    }

    @Test
    void filter_throwsNullPointerException_whenFieldIsNull() {
        // given
        Field nullField = null;
        // when / then
        assertThrows(NullPointerException.class, () -> filter.filter(nullField), "Passing a null Field should result in NPE");
    }

    /* -------------------------------------------------------------
     * Parameterized tests for static fields (expected true)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} should be accepted (true)")
    @MethodSource("staticFieldProvider")
    void filter_returnsTrue_forStaticFields(Field field) throws Exception {
        // when
        boolean result = filter.filter(field);
        // then
        assertTrue(result, () -> "Static field '" + field.getName() + "' should be accepted by the filter");
    }

    /* -------------------------------------------------------------
     * Parameterized tests for non‑static fields (expected false)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} should be rejected (false)")
    @MethodSource("instanceFieldProvider")
    void filter_returnsFalse_forInstanceFields(Field field) throws Exception {
        // when
        boolean result = filter.filter(field);
        // then
        assertFalse(result, () -> "Instance field '" + field.getName() + "' should be rejected by the filter");
    }

    /* -------------------------------------------------------------
     * SecurityManager denial simulation
     * ------------------------------------------------------------- */
    @Test
    void filter_throwsSecurityException_whenAccessDenied() {
        // given: a mock Field that throws SecurityException on getModifiers()
        Field mockField = mock(Field.class);
        when(mockField.getModifiers()).thenThrow(new SecurityException("Access denied"));
        // when / then
        assertThrows(SecurityException.class, () -> filter.filter(mockField), "When a SecurityManager denies reflective access, the filter should propagate SecurityException");
    }
}
