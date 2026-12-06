import java.lang.invoke.MethodHandle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Accessor_getGenericType_Test {

    private Field genericListField;

    private Field primitiveIntField;

//     private Accessor genericListAccessor;

//     private Accessor primitiveIntAccessor;

    /**
     * A simple class used only for obtaining {@link Field} objects with known generic signatures.
     */
    private static class Sample {

        // generic field
        List<String> genericList;

        // primitive field
        int primitiveInt;
    }

    /* --------------------------------------------------------------------- */
    private static class TestClass {

        int primitiveInt;

        String[] stringArray;

        List<String> genericList;

        Map<String, Integer> genericMap;

        List<? extends Number> wildcardList;

        DayOfWeek enumField;

        static double staticDouble;

        final long finalLong = 0L;

        List<String>[] genericArray;
    }

    /**
     * Generic class used to expose a {@link TypeVariable}.
     */
    private static class GenericClass<T> {

        T typeVariableField;
    }

    /**
     * Outer class containing a non‑static inner class.
     */
    private static class Outer {

        class Inner {
        }

        Inner innerInstance;
    }

    class Inner {
    }

//     class Inner {
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Obtain the fields from the Sample class.
        genericListField = Sample.class.getDeclaredField("genericList");
        primitiveIntField = Sample.class.getDeclaredField("primitiveInt");
        // Use reflection to invoke the private constructor of Accessor.
//         Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
        ctor.setAccessible(true);
        // The remaining constructor arguments are not used by getGenericType(),
        // so we can safely pass null / dummy values.
        genericListAccessor = ctor.newInstance(genericListField, null, "genericList", "genericList", true, false);
        primitiveIntAccessor = ctor.newInstance(primitiveIntField, null, "primitiveInt", "primitiveInt", true, false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        genericListField = null;
        primitiveIntField = null;
        genericListAccessor = null;
        primitiveIntAccessor = null;
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> provideSuccessfulCases() throws Exception {
        return Stream.of(Arguments.of(TestClass.class.getDeclaredField("primitiveInt"), "primitiveInt_unique", "int", "Primitive int field should return int.class"), Arguments.of(TestClass.class.getDeclaredField("stringArray"), "stringArray_unique", "class [Ljava.lang.String;", "String[] field should return the array Class object"), Arguments.of(TestClass.class.getDeclaredField("genericList"), "genericList_unique", "java.util.List<java.lang.String>", "List<String> field should return a ParameterizedType"), Arguments.of(TestClass.class.getDeclaredField("genericMap"), "genericMap_unique", "java.util.Map<java.lang.String, java.lang.Integer>", "Map<String,Integer> field should return a ParameterizedType"), Arguments.of(TestClass.class.getDeclaredField("wildcardList"), "wildcardList_unique", "java.util.List<? extends java.lang.Number>", "Wildcard bounded list should return a ParameterizedType with a wildcard"), Arguments.of(TestClass.class.getDeclaredField("enumField"), "enumField_unique", "class java.time.DayOfWeek", "Enum field should return the enum Class object"), Arguments.of(TestClass.class.getDeclaredField("staticDouble"), "staticDouble_unique", "double", "Static primitive double field should return double.class"), Arguments.of(TestClass.class.getDeclaredField("finalLong"), "finalLong_unique", "long", "Final primitive long field should return long.class"), Arguments.of(TestClass.class.getDeclaredField("genericArray"), "genericArray_unique", "java.util.List<java.lang.String>[]", "Generic array field should return a GenericArrayType"), Arguments.of(GenericClass.class.getDeclaredField("typeVariableField"), "typeVariableField_unique", "T", "Type variable field should return a TypeVariable named T"), Arguments.of(Outer.class.getDeclaredField("innerInstance"), "innerInstance_unique", "class Accessor_getGenericType_Test$Outer$Inner", "Inner class field should return the inner class Class object"));
    }

    private static Stream<Arguments> provideExceptionCases() throws Exception {
        return Stream.of(Arguments.of(null, "nullField_unique", NullPointerException.class, "Creating Accessor with null Field must throw NPE on getGenericType()"));
    }

    /* --------------------------------------------------------------------- */
//     private static Accessor createAccessor(Field field, String uniqueFieldName) throws Exception {
//         Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
//         ctor.setAccessible(true);
//         // The remaining arguments are dummy values; they are irrelevant for getGenericType().
//         return ctor.newInstance(field, null, uniqueFieldName, uniqueFieldName, true, false);
//     }

    @Test
    void getGenericType_returnsGenericSignatureForParameterizedField() {
        // Act
        Type genericType = genericListAccessor.getGenericType();
        // Assert
        assertNotNull(genericType, "Generic type should not be null");
        assertTrue(genericType instanceof ParameterizedType, "Expected a ParameterizedType for a generic field");
        ParameterizedType pt = (ParameterizedType) genericType;
        assertEquals(List.class, pt.getRawType(), "Raw type should be java.util.List");
        // Verify the single actual type argument is java.lang.String
        Type[] typeArgs = pt.getActualTypeArguments();
        assertEquals(1, typeArgs.length, "List should have exactly one type argument");
        assertEquals(String.class, typeArgs[0], "Type argument should be java.lang.String");
    }

    @Test
    void getGenericType_returnsClassForPrimitiveField() {
        // Act
        Type genericType = primitiveIntAccessor.getGenericType();
        // Assert
        assertNotNull(genericType, "Generic type should not be null");
        // For a non‑generic primitive field, getGenericType() returns the primitive Class object.
        assertEquals(int.class, genericType, "Expected int.class for a primitive int field");
    }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("provideSuccessfulCases")
//     void getGenericType_returnsExpectedType(Field field, String uniqueFieldName, String expectedToString, String description) throws Exception {
//         // Arrange
//         Accessor accessor = createAccessor(field, uniqueFieldName);
//         // Act
//         Type genericType = accessor.getGenericType();
//         // Assert
//         assertNotNull(genericType, "Returned Type must not be null");
//         assertEquals(expectedToString, genericType.toString(), "Unexpected generic type for field '" + field.getName() + "'");
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("provideExceptionCases")
//     void getGenericType_nullField_throwsException(Field field, String uniqueFieldName, Class<? extends Throwable> expectedException, String description) throws Exception {
//         // Arrange
//         Accessor accessor = createAccessor(field, uniqueFieldName);
//         // Act & Assert
//         assertThrows(expectedException, accessor::getGenericType, "Expected " + expectedException.getSimpleName() + " when field is null");
//     }
}