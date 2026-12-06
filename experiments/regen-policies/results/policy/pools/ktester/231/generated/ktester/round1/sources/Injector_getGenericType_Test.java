package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Injector_getGenericType_Test {

    /**
     * Holds the {@link Injector} instance created for each test case.
     */
    private Injector injector;

    /**
     * Simple class used only for reflective field access in the tests.
     */
    private static class Dummy {

        // Parameterised field – we expect a ParameterizedType with raw type List and argument String
        public List<String> stringList;

        // Primitive field – we expect the raw Class object for int
        public int primitiveInt;

        // Wrapper field – we expect the raw Class object for Integer
        public Integer wrapperField;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the injector reference before each test.
        injector = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern symmetrical.
        injector = null;
    }

    /**
     * Verifies that {@code getGenericType()} returns a {@link ParameterizedType}
     * for a field declared with generic type arguments.
     */
    @Test
    void testGetGenericTypeParameterizedField() throws Exception {
        // Arrange: obtain the reflective Field for Dummy.stringList
        Field field = Dummy.class.getDeclaredField("stringList");
        // The static factory method creates an appropriate Injector instance.
        injector = Injector.create(field, "stringList");
        // Act: retrieve the generic type from the injector.
        Type genericType = injector.getGenericType();
        // Assert: the type must be a ParameterizedType with raw type List and argument String.
        assertNotNull(genericType, "Generic type should not be null");
        assertTrue(genericType instanceof ParameterizedType, "Expected a ParameterizedType for a generic field");
        ParameterizedType pType = (ParameterizedType) genericType;
        assertEquals(List.class, pType.getRawType(), "Raw type of the generic field should be java.util.List");
        Type[] actualArgs = pType.getActualTypeArguments();
        assertEquals(1, actualArgs.length, "List should have exactly one type argument");
        assertEquals(String.class, actualArgs[0], "The type argument of the list should be java.lang.String");
    }

    /**
     * Verifies that {@code getGenericType()} returns the raw {@link Class}
     * for a non‑parameterised (primitive) field.
     */
    @Test
    void testGetGenericTypePrimitiveField() throws Exception {
        // Arrange: obtain the reflective Field for Dummy.primitiveInt
        Field field = Dummy.class.getDeclaredField("primitiveInt");
        injector = Injector.create(field, "primitiveInt");
        // Act: retrieve the generic type from the injector.
        Type genericType = injector.getGenericType();
        // Assert: the type should be the primitive int class.
        assertNotNull(genericType, "Generic type should not be null");
        assertEquals(int.class, genericType, "Generic type of a primitive field should be the primitive class (int)");
    }

    /**
     * Verifies that {@code getGenericType()} returns the raw {@link Class}
     * for a wrapper (Integer) field.
     */
    @Test
    void testGetGenericTypeWrapperField() throws Exception {
        // Arrange: obtain the reflective Field for Dummy.wrapperField
        Field field = Dummy.class.getDeclaredField("wrapperField");
        injector = Injector.create(field, "wrapperField");
        // Act: retrieve the generic type from the injector.
        Type genericType = injector.getGenericType();
        // Assert: the type should be java.lang.Integer.class.
        assertNotNull(genericType, "Generic type should not be null");
        assertEquals(Integer.class, genericType, "Generic type of a wrapper field should be java.lang.Integer");
    }

    /**
     * Ensures that a {@link NullPointerException} is thrown when the internal
     * {@code Field} reference of the {@link Injector} is {@code null}.
     *
     * <p>We create a valid {@code Injector} via the factory method and then
     * use reflection to set its private {@code field} member to {@code null}
     * before invoking {@code getGenericType()}.</p>
     */
    @Test
    void testGetGenericTypeNullFieldHandling() throws Exception {
        // Arrange: create a normal injector for any field (primitiveInt works)
        Field field = Dummy.class.getDeclaredField("primitiveInt");
        injector = Injector.create(field, "primitiveInt");
        // Use reflection to nullify the private final 'field' member.
        Field internalField = Injector.class.getDeclaredField("field");
        internalField.setAccessible(true);
        internalField.set(injector, null);
        // Act & Assert: calling getGenericType() should throw NPE.
        assertThrows(NullPointerException.class, () -> injector.getGenericType(), "When the internal field is null, getGenericType() must throw NullPointerException");
    }
}
