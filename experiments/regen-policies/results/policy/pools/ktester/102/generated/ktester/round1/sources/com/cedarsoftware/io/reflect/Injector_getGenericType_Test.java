package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class Injector_getGenericType_Test {

    private static Field genericField;

    private static Field primitiveField;

    private Injector injectorForGeneric;

    private Injector injectorForPrimitive;

    /**
     * Simple class used only for reflection in the tests.
     */
    private static class Sample {

        // generic field
        List<String> genericList;

        // non‑generic field
        int primitive;
    }

    @BeforeAll
    static void setupBeforeAll() throws NoSuchFieldException {
        // Resolve the fields once for the whole test suite.
        genericField = Sample.class.getDeclaredField("genericList");
        primitiveField = Sample.class.getDeclaredField("primitive");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create Injector instances using the public factory method.
        // The unique field name is arbitrary for the purpose of this test.
        injectorForGeneric = Injector.create(genericField, "genericList");
        injectorForPrimitive = Injector.create(primitiveField, "primitive");
    }

    @AfterEach
    void teardownAfterEach() {
        // No mutable state to clean up; method present for completeness.
        injectorForGeneric = null;
        injectorForPrimitive = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references.
        genericField = null;
        primitiveField = null;
    }

    /**
     * Uses reflection to instantiate {@link Injector} with a {@code null} {@link Field}.
     *
     * <p>The public {@code Injector.create(...)} factory methods validate the
     * arguments and therefore cannot be used for this edge‑case test. By locating
     * a constructor whose first parameter is of type {@link Field}, we can
     * pass {@code null} for that argument while supplying dummy values for any
     * remaining parameters.</p>
     *
     * @return an {@link Injector} whose internal {@code field} reference is {@code null}
     * @throws Exception if reflection fails (e.g., no suitable constructor)
     */
    private Injector createInjectorWithNullField() throws Exception {
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] paramTypes = ctor.getParameterTypes();
            if (paramTypes.length > 0 && Field.class.isAssignableFrom(paramTypes[0])) {
                ctor.setAccessible(true);
                Object[] args = new Object[paramTypes.length];
                // the Field argument we want to be null
                args[0] = null;
                // Fill remaining arguments with harmless dummy values.
                for (int i = 1; i < paramTypes.length; i++) {
                    if (paramTypes[i].isPrimitive()) {
                        // Primitive defaults (0 / false)
                        args[i] = 0;
                    } else {
                        args[i] = "dummy";
                    }
                }
                return (Injector) ctor.newInstance(args);
            }
        }
        throw new IllegalStateException("No suitable Injector constructor found for null‑field test");
    }

    @Test
    void getGenericType_ReturnsParameterizedType_ForGenericField() {
        // Act
        Type type = injectorForGeneric.getGenericType();
        // Assert
        assertNotNull(type, "Returned type should not be null");
        assertTrue(type instanceof ParameterizedType, "Expected a ParameterizedType for a generic field");
        ParameterizedType pType = (ParameterizedType) type;
        assertEquals(List.class, pType.getRawType(), "Raw type should be java.util.List");
        assertEquals(1, pType.getActualTypeArguments().length, "List should have exactly one type argument");
        assertEquals(String.class, pType.getActualTypeArguments()[0], "The type argument of the list should be java.lang.String");
    }

    @Test
    void getGenericType_ReturnsClass_ForNonGenericField() {
        // Act
        Type type = injectorForPrimitive.getGenericType();
        // Assert
        assertNotNull(type, "Returned type should not be null");
        assertTrue(type instanceof Class, "Expected a Class instance for a non‑generic (primitive) field");
        assertEquals(int.class, type, "The type should be int.class");
    }

    @Test
    void getGenericType_MatchesFieldGetGenericType() {
        // Verify that the method simply delegates to Field#getGenericType()
        assertEquals(genericField.getGenericType(), injectorForGeneric.getGenericType(), "Injector#getGenericType should return the same Type as Field#getGenericType");
        assertEquals(primitiveField.getGenericType(), injectorForPrimitive.getGenericType(), "Injector#getGenericType should return the same Type as Field#getGenericType");
    }

    @Test
    void getGenericType_nullField_throwsNullPointerException() throws Exception {
        // Arrange: create an Injector instance whose internal 'field' is null.
        Injector injectorWithNullField = createInjectorWithNullField();
        // Act & Assert: calling getGenericType() must throw NPE.
        assertThrows(NullPointerException.class, injectorWithNullField::getGenericType, "Calling getGenericType() on an Injector with a null Field should throw NullPointerException");
    }
}
