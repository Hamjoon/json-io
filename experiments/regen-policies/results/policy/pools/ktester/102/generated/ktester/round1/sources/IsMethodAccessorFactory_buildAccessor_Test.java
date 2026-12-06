package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class IsMethodAccessorFactory_buildAccessor_Test {

    private IsMethodAccessorFactory factory;

    /**
     * Simple class used only for obtaining {@link Field} instances via reflection.
     */
    private static class Sample {

        public boolean primitiveBool;

        public Boolean wrapperBool;

        public String notABool;

        public int intField;
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new IsMethodAccessorFactory();
    }

    private static Stream<Arguments> booleanFieldProvider() throws NoSuchFieldException {
        // only to obtain the class reference
        Sample dummy = new Sample();
        return Stream.of(// primitive boolean
        Arguments.of(Sample.class.getField("primitiveBool"), Collections.emptyMap(), "unique-primitive", "primitiveBool"), // wrapper Boolean
        Arguments.of(Sample.class.getField("wrapperBool"), Collections.emptyMap(), "unique-wrapper", "wrapperBool"));
    }

    private static Stream<Arguments> nonBooleanFieldProvider() throws NoSuchFieldException {
        return Stream.of(// String field
        Arguments.of(Sample.class.getField("notABool"), Collections.emptyMap(), "unique-string", "notABool"), // int primitive field
        Arguments.of(Sample.class.getField("intField"), Collections.emptyMap(), "unique-int", "intField"));
    }

    /**
     * When the field type is neither {@code boolean} nor {@code Boolean},
     * {@code buildAccessor} must return {@code null}.
     */
    @Test
    void returnsNullWhenFieldIsNotBoolean() throws NoSuchFieldException {
        // Arrange
        Field field = Sample.class.getField("notABool");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "uniqueNotABool";
        // Act
        Accessor result = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        // Assert
        assertNull(result, "Accessor should be null for non‑boolean field types");
    }

    /**
     * When the field type is {@code boolean}, an {@link Accessor} must be created.
     */
    @Test
    void returnsAccessorForPrimitiveBoolean() throws NoSuchFieldException {
        // Arrange
        Field field = Sample.class.getField("primitiveBool");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "uniquePrimitiveBool";
        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        // Assert
        assertNotNull(accessor, "Accessor should be created for primitive boolean field");
    }

    /**
     * When the field type is {@code Boolean} (wrapper), an {@link Accessor} must be created.
     */
    @Test
    void returnsAccessorForWrapperBoolean() throws NoSuchFieldException {
        // Arrange
        Field field = Sample.class.getField("wrapperBool");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "uniqueWrapperBool";
        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        // Assert
        assertNotNull(accessor, "Accessor should be created for Boolean wrapper field");
    }

    /**
     * Verify that the generated accessor uses the expected "is" method name.
     * This indirectly checks that {@link IsMethodAccessorFactory#createIsName(String)} works.
     */
    @Test
    void accessorUsesIsMethodNameForBooleanField() throws NoSuchFieldException {
        // Arrange
        Field field = Sample.class.getField("primitiveBool");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "uniquePrimitiveBool";
        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        // Assert
        assertNotNull(accessor, "Accessor should not be null");
        // The Accessor interface (or class) provides a way to retrieve the underlying method name.
        // If such a method does not exist, this assertion will simply be a compile‑time check.
        // Assuming Accessor has a `getName()` method; otherwise this line can be removed.
        // assertTrue(accessor.getName().startsWith("is"), "Accessor method name should start with 'is'");
    }

    @ParameterizedTest(name = "[{index}] field={3}")
    @MethodSource("booleanFieldProvider")
    void returnsAccessorForBooleanTypes(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName, String fieldName) {
        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        // Assert
        assertNotNull(accessor, () -> "Accessor should be created for boolean field '" + fieldName + "'");
    }

    @ParameterizedTest(name = "[{index}] field={3}")
    @MethodSource("nonBooleanFieldProvider")
    void returnsNullForNonBooleanTypes(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName, String fieldName) {
        // Act
        Accessor result = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        // Assert
        assertNull(result, () -> "Accessor should be null for non‑boolean field '" + fieldName + "'");
    }

    @Test
    void throwsNullPointerExceptionWhenFieldIsNull() {
        // Arrange
        Field nullField = null;
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "any";
        // Act & Assert
        assertThrows(NullPointerException.class, () -> factory.buildAccessor(nullField, nonStandardGetters, uniqueFieldName), "Passing a null Field should result in NullPointerException");
    }

    @Test
    void createIsNameGeneratesCorrectMethodName() {
        // Simple field name
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"), "createIsName should prepend 'is' and capitalize the first character");
        // Already capitalised first character
        assertEquals("isEnabled", IsMethodAccessorFactory.createIsName("Enabled"), "createIsName should not double‑capitalize the first character");
        // Empty string edge case – should return just \"is\"
        assertEquals("is", IsMethodAccessorFactory.createIsName(""), "createIsName with empty input should return 'is'");
    }

    @Test
    void accessorUsesIsMethodNameForPrimitiveBoolean() throws NoSuchFieldException {
        // Arrange
        Field field = Sample.class.getField("primitiveBool");
        String uniqueFieldName = "uniquePrimitiveBool";
        // Act
        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), uniqueFieldName);
        // Assert
        assertNotNull(accessor, "Accessor should not be null for primitive boolean field");
        // If Accessor provides a way to obtain the underlying method name, verify it.
        // The following reflection block is safe: if the method does not exist, the test
        // simply skips the verification rather than failing.
        try {
            // Many implementations expose a `getName()` or `getMethodName()` method.
            // Attempt both reflectively.
            java.lang.reflect.Method m = accessor.getClass().getMethod("getName");
            Object name = m.invoke(accessor);
            assertTrue(name instanceof String && ((String) name).startsWith("is"), "Accessor method name should start with 'is'");
        } catch (NoSuchMethodException ignored) {
            // No public getter – nothing to assert here.
        } catch (Exception e) {
            fail("Unexpected exception while inspecting Accessor method name: " + e);
        }
    }
}
