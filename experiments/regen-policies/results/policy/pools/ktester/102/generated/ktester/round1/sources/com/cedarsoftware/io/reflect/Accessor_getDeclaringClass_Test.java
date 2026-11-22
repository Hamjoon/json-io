import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Accessor_getDeclaringClass_Test {

    /**
     * Mocked {@link Field} that will be used to build an {@link Accessor}.
     */
    @Mock
    private Field mockField;

    /**
     * The {@link Accessor} instance under test.
     */
//     private Accessor accessor;

    /**
     * The class that the mocked field pretends to belong to.
     */
    private static final Class<?> EXPECTED_DECLARING_CLASS = String.class;

    /**
     * Subclass that inherits the field from {@code BaseClass}.
     */
    public static class SubClass extends Accessor_getDeclaringClass_Test.BaseClass {
    }

    /**
     * Simple hierarchy used for reflection‑based tests.
     */
    static class TestClasses {

        /**
         * Base class with a public field.
         */
        public static class BaseClass {

            public int basePublicField;
        }

        /**
         * Subclass that inherits the field from {@code BaseClass}.
         */
        public static class SubClass extends BaseClass {
        }

        /**
         * Utility class containing a static field.
         */
        public static class Utility {

            public static String staticField;
        }

        /**
         * Inner class with a private field.
         */
        public static class InnerClass {

            private double innerPrivateField;
        }
    }

    /**
     * Base class with a public field.
     */
    public static class BaseClass {

        public int basePublicField;
    }

    /**
     * Subclass that inherits the field from {@code BaseClass}.
     */
//     public static class SubClass extends BaseClass {
    }

    /**
     * Utility class containing a static field.
     */
    public static class Utility {

        public static String staticField;
    }

    /**
     * Inner class with a private field.
     */
    public static class InnerClass {

        private double innerPrivateField;
    }

    /**
     * Base class with a public field.
     */
//     public static class BaseClass {

        public int basePublicField;
    }

    /**
     * Subclass that inherits the field from {@code BaseClass}.
     */
//     public static class SubClass extends BaseClass {
    }

    /**
     * Utility class containing a static field.
     */
//     public static class Utility {

        public static String staticField;
    }

    /**
     * Inner class with a private field.
     */
//     public static class InnerClass {

        private double innerPrivateField;
    }

    /**
     * Subclass that inherits the field from {@code BaseClass}.
     */
    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Arrange the mock to return a known declaring class.
//         when(mockField.getDeclaringClass()).thenReturn(EXPECTED_DECLARING_CLASS);
        // Use reflection to invoke the private Accessor constructor.
//         Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
        ctor.setAccessible(true);
        // Parameters for the constructor:
        // field                -> mockField
        // methodHandle         -> null (not a method accessor)
        // uniqueFieldName      -> "uniqueField"
        // fieldOrMethodName    -> "someField"
        // isPublic             -> true (irrelevant for this test)
        // isMethod             -> false (field accessor)
        accessor = ctor.newInstance(mockField, null, "uniqueField", "someField", true, false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test contamination.
        reset(mockField);
        accessor = null;
    }

    /**
     * Provides a stream of arguments for the parameterized test.
     * Each entry corresponds to a JSON test case from the {@code getDeclaringClass}
     * group.
     */
    static Stream<Arguments> declaringClassProvider() throws NoSuchFieldException {
        return Stream.of(Arguments.of("BaseClass direct public field", TestClasses.BaseClass.class.getDeclaredField("basePublicField"), TestClasses.BaseClass.class), Arguments.of("Inherited field via SubClass", TestClasses.SubClass.class.getField("basePublicField"), TestClasses.BaseClass.class), Arguments.of("Static field in Utility", TestClasses.Utility.class.getDeclaredField("staticField"), TestClasses.Utility.class), Arguments.of("Private field inside InnerClass", TestClasses.InnerClass.class.getDeclaredField("innerPrivateField"), TestClasses.InnerClass.class));
    }

    @Test
    void getDeclaringClass_returnsFieldDeclaringClass() {
        // Act
        Class<?> actual = accessor.getDeclaringClass();
        // Assert
        assertNotNull(actual, "The declaring class should not be null");
        assertEquals(EXPECTED_DECLARING_CLASS, actual, "Accessor#getDeclaringClass() must return the declaring class of the wrapped Field");
        // Verify that the accessor really delegated to the field.
        verify(mockField, times(1)).getDeclaringClass();
    }

    /**
     * Parameterized test that creates a real {@link Accessor} for various
     * {@link Field} instances and checks that {@code getDeclaringClass()}
     * returns the expected class.
     *
     * @param description
     * 		description of the test case (used as display name)
     * @param field
     * 		the reflective {@link Field} to wrap
     * @param expected
     * 		the expected declaring class
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("declaringClassProvider")
    void getDeclaringClass_variousFields(String description, Field field, Class<?> expected) throws Exception {
        // Use the same private constructor as in the @BeforeEach setup.
//         Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
        ctor.setAccessible(true);
        // Create an Accessor instance for the supplied field.
//         Accessor realAccessor = ctor.newInstance(field, null, "unique-" + field.getName(), field.getName(), Modifier.isPublic(field.getModifiers()), false);
        // Act
        Class<?> actual = realAccessor.getDeclaringClass();
        // Assert
        assertEquals(expected, actual, () -> "For field '" + field.getName() + "' the declaring class should be " + expected.getName());
    }

    /**
     * Ensures that a {@link NullPointerException} is thrown when the underlying
     * {@link Field} reference inside {@link Accessor} is {@code null}.
     */
//     @Test
//     void getDeclaringClass_nullField_throwsNullPointerException() throws Exception {
//         // Build an Accessor with a null field via reflection.
//         Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
//         ctor.setAccessible(true);
//         Accessor accessorWithNullField = ctor.newInstance(null, null, "uniqueNull", "nullField", true, false);
//         // Act & Assert
//         assertThrows(NullPointerException.class, accessorWithNullField::getDeclaringClass, "Calling getDeclaringClass() on an Accessor with a null Field should throw NPE");
//     }
}