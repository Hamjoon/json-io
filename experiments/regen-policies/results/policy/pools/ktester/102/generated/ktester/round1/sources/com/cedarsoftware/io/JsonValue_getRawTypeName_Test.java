import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonValue_getRawTypeName_Test {

//     private TestJsonValue jsonValue;

    class GenericHolder {

        List<String> list;

        Map<String, Integer> map;
    }

    class ArrayHolder {

        List<String>[] listArray;
    }

    class TypeVarHolder<T> {

        T[] array;
    }

//     class GenericHolder {

        List<String> list;
    }

    class Generic<T extends Number> {
    }

    class WildcardHolder {

        List<? extends CharSequence> wildcardList;
    }

    class WildcardParamHolder {

        List<? extends Number> list;
    }

//     class GenericHolder {

        List<String> list;

        Map<String, Integer> map;
    }

//     class ArrayHolder {

        List<String>[] listArray;
    }

//     class TypeVarHolder<T> {

        T[] array;
    }

    /**
     * The original class had duplicate type‑variable names – they have been
     *  corrected to three distinct variables.
     */
//     class Generic<T extends Number, U extends Number, V extends Number> {
    }

//     class WildcardHolder {

        List<? extends CharSequence> wildcardList;
    }

//     class WildcardParamHolder {

        List<? extends Number> list;
    }

    /**
     * Simple concrete implementation of the abstract {@code JsonValue}.
     */
//     private static class TestJsonValue extends JsonValue {

//         @Override
//         public boolean isArray() {
//             return false;
//         }
    }

//     class GenericHolder {

        List<String> list;

        Map<String, Integer> map;
    }

//     class ArrayHolder {

        List<String>[] listArray;
    }

//     class TypeVarHolder<T> {

        T[] array;
    }

//     class GenericHolder {

        List<String> list;
    }

//     class Generic<T extends Number> {
    }

//     class WildcardHolder {

        List<? extends CharSequence> wildcardList;
    }

//     class WildcardParamHolder {

        List<? extends Number> list;
    }

    // Field with type variable array: T[]
    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    static Stream<Arguments> classTypeProvider() {
        // Inner class – Class#getName() uses '$' as separator.
        return Stream.of(Arguments.of(String.class, String.class.getName()), Arguments.of(int.class, "int"), Arguments.of(Map.Entry.class, Map.Entry.class.getName()));
    }

    static Stream<Arguments> parameterizedTypeProvider() throws NoSuchFieldException {
        // Helper class to expose generic fields.
        class GenericHolder {

            List<String> list;

            Map<String, Integer> map;
        }
        Field listField = GenericHolder.class.getDeclaredField("list");
        Field mapField = GenericHolder.class.getDeclaredField("map");
        return Stream.of(Arguments.of(listField.getGenericType(), List.class.getName()), Arguments.of(mapField.getGenericType(), Map.class.getName()));
    }

    static Stream<Arguments> genericArrayTypeProvider() throws NoSuchFieldException {
        // Field with generic array component: List<String>[]
        class ArrayHolder {

            List<String>[] listArray;
        }
        Field listArrayField = ArrayHolder.class.getDeclaredField("listArray");
        // For the type variable array we need a generic class.
        class TypeVarHolder<T> {

            T[] array;
        }
        Field typeVarArrayField = TypeVarHolder.class.getDeclaredField("array");
        return Stream.of(Arguments.of(listArrayField.getGenericType(), "[Ljava.util.List;"), Arguments.of(typeVarArrayField.getGenericType(), "[Ljava.lang.Object;"));
    }

    static Stream<Arguments> arrayClassProvider() {
        return Stream.of(Arguments.of(String[].class, "[Ljava.lang.String;"), Arguments.of(int[].class, "[I"));
    }

    @Test
    void getRawTypeName_ReturnsNull_WhenTypeIsNotSet() {
        // By default the protected 'type' field is null.
        assertNull(jsonValue.getRawTypeName(), "Expected getRawTypeName() to return null when type is not set.");
    }

    @Test
    void getRawTypeName_ReturnsClassName_ForConcreteClass() {
        jsonValue.setType(String.class);
        assertEquals(String.class.getName(), jsonValue.getRawTypeName(), "Expected raw type name to match the concrete class name.");
    }

    @Test
    void getRawTypeName_ReturnsRawClassName_ForParameterizedType() throws NoSuchFieldException {
        // Obtain a ParameterizedType instance via reflection on a generic field.
        class GenericHolder {

            List<String> list;
        }
        Field field = GenericHolder.class.getDeclaredField("list");
        // java.util.List<java.lang.String>
        Type genericType = field.getGenericType();
        jsonValue.setType(genericType);
        assertEquals(List.class.getName(), jsonValue.getRawTypeName(), "Expected raw type name to be the raw class of the parameterized type.");
    }

    @ParameterizedTest(name = "{index}: type={0}")
    @MethodSource("classTypeProvider")
    void getRawTypeName_ReturnsClassName_ForClassTypes(Class<?> clazz, String expectedName) {
        jsonValue.setType(clazz);
        assertEquals(expectedName, jsonValue.getRawTypeName(), "Raw type name should match the class name for " + clazz);
    }

    @ParameterizedTest(name = "{index}: type={0}")
    @MethodSource("parameterizedTypeProvider")
    void getRawTypeName_ReturnsRawClassName_ForParameterizedTypes(Type type, String expectedRawName) {
        jsonValue.setType(type);
        assertEquals(expectedRawName, jsonValue.getRawTypeName(), "Raw type name should be the raw class of the parameterized type.");
    }

    @ParameterizedTest(name = "{index}: type={0}")
    @MethodSource("genericArrayTypeProvider")
    void getRawTypeName_ReturnsArrayDescriptor_ForGenericArrayTypes(Type type, String expectedDescriptor) {
        jsonValue.setType(type);
        assertEquals(expectedDescriptor, jsonValue.getRawTypeName(), "Raw type name for GenericArrayType should be the JVM array descriptor.");
    }

    @Test
    void getRawTypeName_ReturnsObject_ForTypeVariable() throws NoSuchFieldException {
        // Generic class with a bounded type variable.
        class Generic<T extends Number> {
        }
        TypeVariable<?> typeVar = Generic.class.getTypeParameters()[0];
        jsonValue.setType(typeVar);
        assertEquals(Object.class.getName(), jsonValue.getRawTypeName(), "Unbound TypeVariable should resolve to java.lang.Object.");
    }

    @Test
    void getRawTypeName_ReturnsObject_ForWildcardType() throws NoSuchFieldException {
        // Field with a wildcard type argument.
        class WildcardHolder {

            List<? extends CharSequence> wildcardList;
        }
        Field field = WildcardHolder.class.getDeclaredField("wildcardList");
        Type wildcardType = ((ParameterizedType) field.getGenericType()).getActualTypeArguments()[0];
        jsonValue.setType(wildcardType);
        assertEquals(Object.class.getName(), jsonValue.getRawTypeName(), "WildcardType should resolve to java.lang.Object.");
    }

    @ParameterizedTest(name = "{index}: type={0}")
    @MethodSource("arrayClassProvider")
    void getRawTypeName_ReturnsDescriptor_ForArrayClass(Class<?> arrayClass, String expectedDescriptor) {
        jsonValue.setType(arrayClass);
        assertEquals(expectedDescriptor, jsonValue.getRawTypeName(), "Array class should return its JVM descriptor.");
    }

    @Test
    void getRawTypeName_ThrowsIllegalArgumentException_ForParameterizedTypeWithWildcard() throws NoSuchFieldException {
        // List<? extends Number>
        class WildcardParamHolder {

            List<? extends Number> list;
        }
        Field field = WildcardParamHolder.class.getDeclaredField("list");
        // ParameterizedType with a wildcard argument
        Type paramType = field.getGenericType();
        jsonValue.setType(paramType);
        // The underlying JsonValue.getRawTypeName() is expected to throw IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> jsonValue.getRawTypeName(), "Expected IllegalArgumentException for ParameterizedType containing an unresolved wildcard.");
    }
}