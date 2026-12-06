package com.cedarsoftware.io;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addNonReferenceableClass_Test {

    class MyNonRef {
    }

    class AnotherNonRef {
    }

    class DuplicateNonRef {
    }

    /* -------------------------------------------------------------
     *  Helper class used in parameterized tests
     * ------------------------------------------------------------- */
    static class SampleClass {
        // empty placeholder – only the type matters for the test
    }

    /* -------------------------------------------------------------
     *  Test data for the basic functionality group
     * ------------------------------------------------------------- */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// A user‑defined class that we explicitly add – should be recognised.
        Arguments.of(SampleClass.class, true, "Adds a regular user‑defined class and expects it to be non‑referenceable."), // java.lang.Object is not added and is not covered by the default non‑referenceable rules.
        Arguments.of(Object.class, false, "Object is not added; builder should report it as referenceable."));
    }

    /**
     * Verify that a class added via {@code addNonReferenceableClass} is reported as
     * non‑referenceable by the built {@link ReadOptions}.
     */
    @Test
    void testAddNonReferenceableClass_isRecognized() {
        // Arrange – a simple user‑defined class to be marked non‑referenceable
        class MyNonRef {
        }
        // Act – build options with the class added
        ReadOptions options = new ReadOptionsBuilder().addNonReferenceableClass(MyNonRef.class).build();
        // Assert – the options should recognise the class as non‑referenceable
        assertTrue(options.isNonReferenceableClass(MyNonRef.class), "The class added via addNonReferenceableClass should be reported as non‑referenceable");
    }

    /**
     * Ensure that adding a non‑referenceable class does not affect other unrelated
     * configuration options (e.g., locale, charset, custom options).
     */
    @Test
    void testAddNonReferenceableClass_doesNotAffectOtherSettings() {
        class AnotherNonRef {
        }
        ReadOptions options = new ReadOptionsBuilder().setLocale(Locale.FRANCE).setCharset(StandardCharsets.ISO_8859_1).addCustomOption("key", "value").addNonReferenceableClass(AnotherNonRef.class).build();
        // Verify unrelated settings are preserved
        assertThat(options.getConverterOptions().getLocale()).isEqualTo(Locale.FRANCE);
        assertThat(options.getConverterOptions().getCharset()).isEqualTo(StandardCharsets.ISO_8859_1);
        assertThat(options.getCustomOption("key")).isEqualTo("value");
        // Verify the newly added class is non‑referenceable
        assertTrue(options.isNonReferenceableClass(AnotherNonRef.class), "Class added via addNonReferenceableClass should be reported as non‑referenceable");
    }

    /**
     * Adding the same class multiple times should be idempotent and must not cause
     * exceptions or duplicate entries.
     */
    @Test
    void testAddNonReferenceableClass_idempotent() {
        class DuplicateNonRef {
        }
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addNonReferenceableClass(DuplicateNonRef.class).addNonReferenceableClass(// duplicate add
        DuplicateNonRef.class);
        // No exception should be thrown; build the options
        ReadOptions options = builder.build();
        // The class should be recognized as non‑referenceable
        assertTrue(options.isNonReferenceableClass(DuplicateNonRef.class));
        // Internally the set should contain the class only once; we infer this
        // by checking that the size of the non‑referenceable set is 1 after
        // adding only this class (plus any defaults). Since we cannot access the
        // private set directly, we simply ensure the method still returns true.
    }

    /**
     * Parameterized test that verifies {@code addNonReferenceableClass} correctly
     * influences the {@link ReadOptions#isNonReferenceableClass(Class)} result.
     *
     * @param clazz          class to add (or not) via the builder
     * @param expectedResult expected outcome of {@code isNonReferenceableClass}
     * @param description    human‑readable description for the test case
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicFunctionalityProvider")
    void testAddNonReferenceableClass_basicFunctionality(Class<?> clazz, boolean expectedResult, String description) {
        // Arrange – build options, adding the class only when the expected result is true.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        if (expectedResult) {
            builder.addNonReferenceableClass(clazz);
        }
        // Act – build the immutable ReadOptions instance.
        ReadOptions options = builder.build();
        // Assert – the builder's effect matches the expectation.
        assertEquals(expectedResult, options.isNonReferenceableClass(clazz), "Unexpected non‑referenceable status for class: " + clazz.getName());
    }

    /**
     * Verify that passing {@code null} to {@code addNonReferenceableClass}
     * results in a {@link NullPointerException}. The internal {@code Set}
     * used to store classes does not accept {@code null} values.
     */
    @Test
    void testAddNonReferenceableClass_nullArgument_throwsNPE() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> builder.addNonReferenceableClass(null), "addNonReferenceableClass(null) should throw NullPointerException");
    }
}
