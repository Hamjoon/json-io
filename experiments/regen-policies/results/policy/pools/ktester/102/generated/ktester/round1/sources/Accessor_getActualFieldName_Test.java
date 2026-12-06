package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Accessor_getActualFieldName_Test {

    private Field field;

    private Accessor accessor;

    /**
     * Simple class used only for reflection in the tests.
     */
    private static class Sample {

        public String publicField;

        private int privateField;
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchFieldException {
        // Default setup – creates an accessor for the public field.
        // Individual tests that need a different field will overwrite these variables.
        field = Sample.class.getDeclaredField("publicField");
        accessor = Accessor.createFieldAccessor(field, "uniqueFieldName");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the pattern consistent.
        field = null;
        accessor = null;
    }

    /**
     * Supplies field names for the {@link #getActualFieldName_variousVisibilities(String)} test.
     */
    private static Stream<Arguments> fieldProvider() {
        return Stream.of(Arguments.of("publicField"), Arguments.of("privateField"));
    }

    @Test
    void getActualFieldName_returnsExactFieldName() {
        // GIVEN: an Accessor created for the field Sample.publicField (setup in @BeforeEach)
        // WHEN: we request the actual field name from the accessor
        String actualName = accessor.getActualFieldName();
        // THEN: the name should match the underlying Field's name
        assertEquals(field.getName(), actualName, "Accessor.getActualFieldName() should return the exact name of the reflected field");
    }

    /**
     * Parameterized test that verifies {@code getActualFieldName()} returns the correct name
     * for fields with different visibility modifiers.
     *
     * @param fieldName the name of the field in {@link Sample}
     */
    @ParameterizedTest(name = "Field \"{0}\" should return its exact name")
    @MethodSource("fieldProvider")
    void getActualFieldName_variousVisibilities(String fieldName) throws NoSuchFieldException {
        // GIVEN: a Field instance for the requested field name
        Field testField = Sample.class.getDeclaredField(fieldName);
        // Ensure we can access private fields for the purpose of creating the accessor
        testField.setAccessible(true);
        // AND: an Accessor built for that field
        Accessor testAccessor = Accessor.createFieldAccessor(testField, "unique-" + fieldName);
        // WHEN: retrieving the actual field name
        String actual = testAccessor.getActualFieldName();
        // THEN: the returned name matches the field's declared name
        assertEquals(fieldName, actual, "Accessor should return the exact declared name regardless of field visibility");
    }

    @Test
    void getActualFieldName_nullField_throwsNullPointerException() {
        // GIVEN: an Accessor created with a null Field reference
        Accessor nullFieldAccessor = Accessor.createFieldAccessor(null, "uniqueNull");
        // WHEN/THEN: invoking getActualFieldName() should throw NullPointerException
        assertThrows(NullPointerException.class, nullFieldAccessor::getActualFieldName, "Calling getActualFieldName() on an Accessor with a null Field should throw NPE");
    }
}
