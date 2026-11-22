import java.lang.invoke.MethodHandle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Accessor_getFieldType_Test {

    /**
     * Holds the synthetic field generated for the inner class.
     */
    private static final Field SYNTHETIC_FIELD;

    /**
     * Simple holder class used to obtain {@link Field} objects of various types.
     */
    private static class Dummy {

        public int primitiveInt;

        public String objectString;

        public List<String> genericList;

        public int[] intArray;
    }

    /**
     * Helper class that contains a variety of fields used by the tests.
     */
    @SuppressWarnings("unused")
    static class TestClass {

        public int primitiveInt;

        public double primitiveDouble;

        public String stringField;

        public int[] intArray;

        public List<String> genericList;

        public static Long staticLong;

        private BigDecimal privateDecimal;

        public final String finalString = "final";

        // method used for the “method accessor” test case
        public String methodReturn() {
            return "hello";
        }
    }

    /**
     * Simple inner class – the compiler generates a synthetic field (this$0).
     */
    static class Outer {

        class Inner {
        }
    }

    class Inner {
    }

//     class Inner {
    }

    /**
     * Helper that creates an {@link Accessor} instance for the supplied {@link Field}.
     */
//     private Accessor createAccessor(Field field) throws Exception {
//         Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
//         ctor.setAccessible(true);
//         MethodHandle dummyHandle = null;
//         String uniqueFieldName = "unique-" + field.getName();
//         String fieldOrMethodName = field.getName();
//         boolean isPublic = Modifier.isPublic(field.getModifiers());
//         boolean isMethod = false;
//         return ctor.newInstance(field, dummyHandle, uniqueFieldName, fieldOrMethodName, isPublic, isMethod);
//     }

    /**
     * Provides the normal (non‑exceptional) test data for {@code getFieldType()}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>field name to look up on {@link TestClass}</li>
     *   <li>expected {@link Class} result</li>
     *   <li>description – used only for readability of the test output</li>
     * </ul>
     */
    private static Stream<Arguments> fieldAccessorProvider() throws Exception {
        return Stream.of(Arguments.of("primitiveInt", int.class, "Primitive int field"), Arguments.of("primitiveDouble", double.class, "Primitive double field"), Arguments.of("stringField", String.class, "Object (String) field"), Arguments.of("intArray", int[].class, "Array field"), Arguments.of("genericList", List.class, "Generic List field (raw type)"), Arguments.of("staticLong", Long.class, "Static field"), Arguments.of("privateDecimal", BigDecimal.class, "Private field"), Arguments.of("finalString", String.class, "Final field"), Arguments.of("syntheticField", SYNTHETIC_FIELD.getType(), "Synthetic field"));
    }

//     @Test
//     void getFieldType_returnsPrimitiveIntClass() throws Exception {
//         Field field = Dummy.class.getField("primitiveInt");
//         Accessor accessor = createAccessor(field);
//         Class<?> result = accessor.getFieldType();
//         Assertions.assertEquals(int.class, result, "Expected primitive int type");
//     }

//     @Test
//     void getFieldType_returnsStringClass() throws Exception {
//         Field field = Dummy.class.getField("objectString");
//         Accessor accessor = createAccessor(field);
//         Class<?> result = accessor.getFieldType();
//         Assertions.assertEquals(String.class, result, "Expected java.lang.String type");
//     }

//     @Test
//     void getFieldType_returnsListClass() throws Exception {
//         Field field = Dummy.class.getField("genericList");
//         Accessor accessor = createAccessor(field);
//         Class<?> result = accessor.getFieldType();
//         // The raw type of a generic List field is java.util.List
//         Assertions.assertEquals(List.class, result, "Expected java.util.List type");
//     }

//     @Test
//     void getFieldType_returnsArrayClass() throws Exception {
//         Field field = Dummy.class.getField("intArray");
//         Accessor accessor = createAccessor(field);
//         Class<?> result = accessor.getFieldType();
//         Assertions.assertEquals(int[].class, result, "Expected int[] array type");
//     }

    /**
     * Parameterized test that validates {@link Accessor#getFieldType()} for a wide
     * range of field modifiers and types.
     */
//     @ParameterizedTest(name = "{2}")
//     @MethodSource("fieldAccessorProvider")
//     void getFieldType_returnsCorrectClass(String fieldName, Class<?> expected, String description) throws Exception {
//         // Resolve the {@link Field} – for the synthetic case we already have the Field object.
//         Field field;
//         if ("syntheticField".equals(fieldName)) {
//             field = SYNTHETIC_FIELD;
//         } else {
//             field = TestClass.class.getDeclaredField(fieldName);
//         }
//         // For private fields we must make them accessible before passing to the factory.
//         if (!field.canAccess(null)) {
//             field.setAccessible(true);
//         }
//         // Create the accessor via the public factory method.
//         Accessor accessor = Accessor.createFieldAccessor(field, "unique-" + fieldName);
//         // Exercise the method under test.
//         Class<?> actual = accessor.getFieldType();
//         // Verify the returned type matches the expectation.
//         Assertions.assertEquals(expected, actual, () -> "Expected field type " + expected.getName() + " but got " + actual);
//     }

    /**
     * Tests the special “method accessor” path where the accessor is created for a
     * method rather than a field.  The accessor should report the method’s return
     * type as its field type.
     */
//     @Test
//     void getFieldType_methodAccessor_returnsMethodReturnType() throws Exception {
//         // The method we want to expose via an accessor.
//         String methodName = "methodReturn";
//         // Use a dummy field whose type matches the method's return type.
//         Field dummyField = TestClass.class.getDeclaredField("stringField");
//         Accessor accessor = Accessor.createMethodAccessor(dummyField, methodName, "unique-methodReturn");
//         Class<?> actual = accessor.getFieldType();
//         Assertions.assertEquals(String.class, actual, "Method accessor should report the method's return type (String.class)");
//     }

    /**
     * Verifies that providing a {@code null} {@link Field} to the factory results
     * in a {@link NullPointerException} when {@code getFieldType()} is invoked.
     */
//     @Test
//     void getFieldType_nullField_throwsNullPointerException() {
//         Accessor accessor = Accessor.createFieldAccessor(null, "nullField");
//         Assertions.assertThrows(NullPointerException.class, accessor::getFieldType, "Calling getFieldType() on an accessor created with a null field should throw NPE");
//     }

    /**
     * Verifies that a {@code null} {@link Field} supplied to the method‑accessor
     * factory also leads to a {@link NullPointerException} when {@code getFieldType()}
     * is called.
     */
//     @Test
//     void getFieldType_nullFieldMethodAccessor_throwsNullPointerException() {
//         Accessor accessor = Accessor.createMethodAccessor(null, "someMethod", "nullMethodField");
//         Assertions.assertThrows(NullPointerException.class, accessor::getFieldType, "Calling getFieldType() on a method accessor created with a null field should throw NPE");
//     }
}