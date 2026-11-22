package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Injector_getName_Test {

    private Injector injectorForFirst;

    private Injector injectorForSecond;

    private Field firstField;

    private Field secondField;

    /**
     * Simple class used only for obtaining {@link Field} objects.
     */
    private static class Dummy {

        // public instance field
        public int myField;

        // private static field
        private static int hidden;

        // unusual characters
        private int $weird_name;

        // field name equals "uniqueField"
        private int uniqueField;

        // protected instance field
        protected int protectedField;

        // Additional fields used by the originally provided tests (kept unchanged)
        private int firstField;

        private String secondField;
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchFieldException {
        // Obtain the reflective Field objects from the Dummy class.
        firstField = Dummy.class.getDeclaredField("firstField");
        secondField = Dummy.class.getDeclaredField("secondField");
        // Create Injector instances using the public factory method.
        // The unique field name can be any string – it is not used by getName().
        injectorForFirst = Injector.create(firstField, "uniqueFirst");
        injectorForSecond = Injector.create(secondField, "uniqueSecond");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector; not strictly required.
        injectorForFirst = null;
        injectorForSecond = null;
        firstField = null;
        secondField = null;
    }

    /**
     * Provides a stream of {@link Field}/{@link String} pairs for the
     * {@code Injector#getName} group.  Each pair represents a distinct test
     * case from the JSON description.
     */
    private static Stream<Arguments> fieldProvider() throws NoSuchFieldException {
        return Stream.of(// public instance field named 'myField'
        Arguments.of(Dummy.class.getDeclaredField("myField"), "myField"), // private static field named 'hidden'
        Arguments.of(Dummy.class.getDeclaredField("hidden"), "hidden"), // field with unusual characters '$weird_name'
        Arguments.of(Dummy.class.getDeclaredField("$weird_name"), "$weird_name"), // field where a unique name is supplied – should still return the original name
        Arguments.of(Dummy.class.getDeclaredField("uniqueField"), "uniqueField"));
    }

    @Test
    void getName_returnsCorrectFieldName_forFirstField() {
        // GIVEN – injectorForFirst was created in @BeforeEach with firstField
        // WHEN
        String name = injectorForFirst.getName();
        // THEN
        assertEquals("firstField", name, "Injector#getName() should return the exact name of the underlying field");
    }

    @Test
    void getName_returnsCorrectFieldName_forSecondField() {
        // GIVEN – injectorForSecond was created in @BeforeEach with secondField
        // WHEN
        String name = injectorForSecond.getName();
        // THEN
        assertEquals("secondField", name, "Injector#getName() should return the exact name of the underlying field");
    }

    @Test
    void getName_isConsistentAcrossMultipleCalls() {
        // GIVEN – an injector created for firstField
        // WHEN
        String firstCall = injectorForFirst.getName();
        String secondCall = injectorForFirst.getName();
        // THEN
        assertAll(() -> assertEquals("firstField", firstCall, "First call should return the field name"), () -> assertEquals("firstField", secondCall, "Second call should return the same field name"));
    }

    @ParameterizedTest(name = "Injector#getName – field ''{1}'' should return ''{1}''")
    @MethodSource("fieldProvider")
    void getName_returnsCorrectFieldName_forVariousFields(Field field, String expectedName) {
        // GIVEN – an Injector built from the supplied field (unique name is irrelevant)
        Injector injector = Injector.create(field, "anyUniqueName");
        // WHEN
        String actualName = injector.getName();
        // THEN
        assertEquals(expectedName, actualName, () -> "Injector#getName() must return the exact field name '" + expectedName + "'");
    }

    @Test
    void getName_returnsCorrectFieldName_forProtectedField() throws NoSuchFieldException {
        // GIVEN – a protected instance field named 'protectedField'
        Field protectedField = Dummy.class.getDeclaredField("protectedField");
        Injector injector = Injector.create(protectedField, "uniqueProtected");
        // WHEN
        String name = injector.getName();
        // THEN
        assertEquals("protectedField", name, "Injector#getName() must return the declared name of a protected field");
    }

    @Test
    void getName_throwsNullPointerException_whenFieldIsNull() {
        // GIVEN – a null Field passed to the factory method
        Injector injector = Injector.create(null, "whatever");
        // WHEN / THEN – calling getName() should throw NPE because the internal field is null
        assertThrows(NullPointerException.class, injector::getName, "Injector#getName() should throw NullPointerException when constructed with a null Field");
    }
}
