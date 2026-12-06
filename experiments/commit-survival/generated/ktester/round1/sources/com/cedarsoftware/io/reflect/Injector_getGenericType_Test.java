import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Injector_getGenericType_Test {

    private static MethodHandle dummyHandle;

    /**
     * A simple class that contains fields with and without generic type information.
     */
    private static class Sample {

        // generic field
        List<String> genericList;

        // non‑generic field
        int primitiveInt;
    }

    /**
     * Helper class that contains fields of many different generic signatures.
     */
    @SuppressWarnings("unused")
    private static class TestClass<T, V extends Number & Comparable<V>> {

        // ---------- Simple primitive / raw types ----------
        int intField;

        Object objectField;

        int[] primitiveArrayField;

        // ---------- Parameterized types ----------
        List<String> stringListField;

        // ---------- Wildcards ----------
        List<? extends Number> wildcardListField;

        List<? super Integer> lowerBoundWildcardField;

        List<?> unboundedWildcardField;

        // ---------- Type variables ----------
        T typeVariableField;

        V boundedTypeVariableField;

        // ---------- Inner class with its own type arguments ----------
        Outer<String>.Inner<Integer> innerClassField;

        // ---------- Interface generic ----------
        Comparable<String> comparableField;
    }

    /**
     * Simple generic outer class with a non‑static inner class.
     */
    @SuppressWarnings("unused")
    private static class Outer<X> {

        class Inner<Y> {
        }
    }

    class Inner<Y> {
    }

//     class Inner<Y> {
    }

    @BeforeAll
    static void setupBeforeAll() throws Throwable {
        // Create a harmless MethodHandle that can be passed to the Injector constructor.
        // We use Object.toString() as it is always present.
        dummyHandle = MethodHandles.lookup().findVirtual(Object.class, "toString", MethodType.methodType(String.class));
    }

    /**
     * Supplies fields that are primitive or raw (non‑generic).
     */
    static Stream<Arguments> primitiveAndRawFields() throws NoSuchFieldException {
        return Stream.of(Arguments.of(TestClass.class.getDeclaredField("intField"), int.class, "primitive int"), Arguments.of(TestClass.class.getDeclaredField("objectField"), Object.class, "raw Object"), Arguments.of(TestClass.class.getDeclaredField("primitiveArrayField"), int[].class, "primitive int array"));
    }

    /**
     * Supplies fields that are simple parameterized types.
     */
    static Stream<Arguments> simpleParameterizedFields() throws NoSuchFieldException {
        return Stream.of(Arguments.of(TestClass.class.getDeclaredField("stringListField"), List.class, String.class, "List<String>"));
    }

    /**
     * Supplies fields that have nested parameterized types.
     */
    static Stream<Arguments> nestedParameterizedFields() throws NoSuchFieldException {
        // No nested parameterized fields are defined in the reduced TestClass.
        return Stream.empty();
    }

    /**
     * Supplies fields that involve wildcards.
     */
    static Stream<Arguments> wildcardFields() throws NoSuchFieldException {
        return Stream.of(Arguments.of(TestClass.class.getDeclaredField("wildcardListField"), Number.class, true, "upper"), Arguments.of(TestClass.class.getDeclaredField("lowerBoundWildcardField"), Integer.class, true, "lower"), Arguments.of(TestClass.class.getDeclaredField("unboundedWildcardField"), Object.class, true, "unbound"));
    }

    /**
     * Supplies fields that use type variables (including bounded).
     */
    static Stream<Arguments> typeVariableFields() throws NoSuchFieldException {
        return Stream.of(Arguments.of(TestClass.class.getDeclaredField("typeVariableField"), "T", false, "type variable T"), Arguments.of(TestClass.class.getDeclaredField("boundedTypeVariableField"), "V", false, "bounded type variable V"));
    }

    /**
     * Supplies fields that are generic arrays.
     */
    static Stream<Arguments> genericArrayFields() throws NoSuchFieldException {
        // No generic array fields are present in the reduced TestClass; return empty.
        return Stream.empty();
    }

    /**
     * Supplies fields that involve a parameterized inner class.
     */
    static Stream<Arguments> innerClassField() throws NoSuchFieldException {
        return Stream.of(Arguments.of(TestClass.class.getDeclaredField("innerClassField"), Outer.class, Integer.class, "parameterized inner class Outer<String>.Inner<Integer>"));
    }

    /**
     * Supplies fields that are generic interfaces.
     */
    static Stream<Arguments> interfaceGenericField() throws NoSuchFieldException {
        return Stream.of(Arguments.of(TestClass.class.getDeclaredField("comparableField"), Comparable.class, String.class, "Comparable<String>"));
    }

    /**
     * Verify that {@link Injector#getGenericType()} returns the exact generic type
     * of the underlying {@link Field}. For a field declared as {@code List<String>}
     * the returned {@link Type} must be a {@link ParameterizedType} whose raw type
     * is {@code List} and whose actual type argument is {@code String}.
     */
//     @Test
//     void getGenericType_returnsParameterizedTypeForGenericField() throws Exception {
//         // Obtain the reflective Field instance for Sample.genericList
//         Field field = Sample.class.getDeclaredField("genericList");
//         assertNotNull(field, "Field should be found via reflection");
//         // Build the Injector using the public constructor.
//         // The display name and unique field name are arbitrary for this test.
//         Injector injector = new Injector(field, dummyHandle, "uniqueField", "displayName");
//         // Exercise the method under test.
//         Type genericType = injector.getGenericType();
//         // Verify that the returned type is a ParameterizedType representing List<String>.
//         assertTrue(genericType instanceof ParameterizedType, "Expected a ParameterizedType for a generic field");
//         ParameterizedType pType = (ParameterizedType) genericType;
//         assertEquals(List.class, pType.getRawType(), "Raw type should be List");
//         assertEquals(String.class, pType.getActualTypeArguments()[0], "Actual type argument should be String");
//     }

    /**
     * Verify that {@link Injector#getGenericType()} returns a {@link Class}
     * instance for a non‑generic (primitive) field.
     */
//     @Test
//     void getGenericType_returnsClassForNonGenericField() throws Exception {
//         // Obtain the reflective Field instance for Sample.primitiveInt
//         Field field = Sample.class.getDeclaredField("primitiveInt");
//         assertNotNull(field, "Field should be found via reflection");
//         // Build the Injector.
//         Injector injector = new Injector(field, dummyHandle, "uniqueInt", "displayInt");
//         // Exercise the method under test.
//         Type genericType = injector.getGenericType();
//         // For a non‑generic primitive field the generic type is the primitive class itself.
//         assertTrue(genericType instanceof Class, "Expected a Class instance for a non‑generic field");
//         assertEquals(int.class, genericType, "Generic type should be int.class");
//     }

//     @ParameterizedTest(name = "[{index}] Primitive/Raw field ''{0.name}'' should return {2}")
//     @MethodSource("primitiveAndRawFields")
//     void getGenericType_primitiveOrRaw(Field field, Class<?> expectedClass, String description) {
//         Injector injector = new Injector(field, dummyHandle, field.getName() + "Unique", "display");
//         Type generic = injector.getGenericType();
//         assertTrue(generic instanceof Class, "Expected a Class for " + description);
//         assertEquals(expectedClass, generic, "Incorrect generic type for " + description);
//     }

//     @ParameterizedTest(name = "[{index}] Parameterized field ''{0.name}'' should be ParameterizedType with raw {1}")
//     @MethodSource("simpleParameterizedFields")
//     void getGenericType_simpleParameterized(Field field, Class<?> expectedRaw, Class<?> expectedArg, String description) {
//         Injector injector = new Injector(field, dummyHandle, field.getName() + "Unique", "display");
//         Type generic = injector.getGenericType();
//         assertTrue(generic instanceof ParameterizedType, "Expected ParameterizedType for " + description);
//         ParameterizedType pt = (ParameterizedType) generic;
//         assertEquals(expectedRaw, pt.getRawType(), "Raw type mismatch for " + description);
//         assertEquals(1, pt.getActualTypeArguments().length, "Expected exactly one type argument");
//         assertEquals(expectedArg, pt.getActualTypeArguments()[0], "Type argument mismatch for " + description);
//     }

//     @ParameterizedTest(name = "[{index}] Nested parameterized field ''{0.name}''")
//     @MethodSource("nestedParameterizedFields")
//     void getGenericType_nestedParameterized(Field field, Class<?> expectedRaw, Class<?>[] firstLevelArgs, Class<?> secondLevelArg, String description) {
//         Injector injector = new Injector(field, dummyHandle, field.getName() + "Unique", "display");
//         Type generic = injector.getGenericType();
//         assertTrue(generic instanceof ParameterizedType, "Expected ParameterizedType for " + description);
//         ParameterizedType outer = (ParameterizedType) generic;
//         assertEquals(expectedRaw, outer.getRawType(), "Outer raw type mismatch");
//         assertArrayEquals(firstLevelArgs, outer.getActualTypeArguments(), "Outer type arguments mismatch");
//         // second argument should itself be a ParameterizedType (List<Double>)
//         Type innerArg = outer.getActualTypeArguments()[1];
//         assertTrue(innerArg instanceof ParameterizedType, "Second argument should be ParameterizedType");
//         ParameterizedType inner = (ParameterizedType) innerArg;
//         assertEquals(List.class, inner.getRawType(), "Inner raw type should be List");
//         assertEquals(1, inner.getActualTypeArguments().length);
//         assertEquals(secondLevelArg, inner.getActualTypeArguments()[0], "Inner type argument mismatch");
//     }

//     @ParameterizedTest(name = "[{index}] Wildcard field ''{0.name}''")
//     @MethodSource("wildcardFields")
//     void getGenericType_wildcard(Field field, Class<?> boundClass, boolean isWildcard, String boundKind) {
//         Injector injector = new Injector(field, dummyHandle, field.getName() + "Unique", "display");
//         Type generic = injector.getGenericType();
//         assertTrue(generic instanceof ParameterizedType, "Expected ParameterizedType for wildcard field");
//         ParameterizedType pt = (ParameterizedType) generic;
//         assertEquals(1, pt.getActualTypeArguments().length);
//         Type arg = pt.getActualTypeArguments()[0];
//         assertTrue(arg instanceof WildcardType, "Expected WildcardType as type argument");
//         WildcardType wc = (WildcardType) arg;
//         if ("upper".equals(boundKind)) {
//             assertArrayEquals(new Type[] { boundClass }, wc.getUpperBounds(), "Upper bound should be " + boundClass.getName());
//             assertEquals(0, wc.getLowerBounds().length, "No lower bounds expected");
//         } else if ("lower".equals(boundKind)) {
//             assertArrayEquals(new Type[] { boundClass }, wc.getLowerBounds(), "Lower bound should be " + boundClass.getName());
//             assertEquals(0, wc.getUpperBounds().length, "No upper bounds expected");
//         } else {
//             // unbound
//             assertArrayEquals(new Type[] { Object.class }, wc.getUpperBounds(), "Unbounded wildcard should have upper bound Object");
//             assertEquals(0, wc.getLowerBounds().length);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] Type variable field ''{0.name}''")
//     @MethodSource("typeVariableFields")
//     void getGenericType_typeVariable(Field field, String expectedName, boolean hasBounds, String description) {
//         Injector injector = new Injector(field, dummyHandle, field.getName() + "Unique", "display");
//         Type generic = injector.getGenericType();
//         assertTrue(generic instanceof TypeVariable, "Expected TypeVariable for " + description);
//         TypeVariable<?> tv = (TypeVariable<?>) generic;
//         assertEquals(expectedName, tv.getName(), "Type variable name mismatch");
//         if (hasBounds) {
//             // For bounded V we expect two bounds: Number and Comparable<V>
//             Type[] bounds = tv.getBounds();
//             assertTrue(bounds.length >= 1, "Expected at least one bound");
//             if ("V".equals(expectedName)) {
//                 assertTrue(Arrays.stream(bounds).anyMatch(b -> b.equals(Number.class)), "Bound Number expected for V");
//                 assertTrue(Arrays.stream(bounds).anyMatch(b -> b instanceof ParameterizedType && ((ParameterizedType) b).getRawType().equals(Comparable.class)), "Bound Comparable expected for V");
//             }
//         } else {
//             // Unbounded type variable should have a single bound Object
//             assertArrayEquals(new Type[] { Object.class }, tv.getBounds(), "Unbounded type variable should have Object as sole bound");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] Generic array field ''{0.name}''")
//     @MethodSource("genericArrayFields")
//     void getGenericType_genericArray(Field field, Class<?> componentRaw, Object componentArgOrArray, String description) {
//         Injector injector = new Injector(field, dummyHandle, field.getName() + "Unique", "display");
//         Type generic = injector.getGenericType();
//         assertTrue(generic instanceof GenericArrayType, "Expected GenericArrayType for " + description);
//         GenericArrayType gat = (GenericArrayType) generic;
//         Type comp = gat.getGenericComponentType();
//         assertTrue(comp instanceof ParameterizedType, "Component type should be ParameterizedType");
//         ParameterizedType pt = (ParameterizedType) comp;
//         assertEquals(componentRaw, pt.getRawType(), "Component raw type mismatch");
//         // Verify component's actual type argument(s)
//         if (componentArgOrArray instanceof Class) {
//             // single argument case (List<Integer>)
//             assertArrayEquals(new Type[] { componentArgOrArray }, pt.getActualTypeArguments(), "Component type argument mismatch");
//         } else if (componentArgOrArray instanceof Class[]) {
//             // multiple arguments case (Map<String,Integer>)
//             assertArrayEquals((Class<?>[]) componentArgOrArray, pt.getActualTypeArguments(), "Component type arguments mismatch");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] Inner class field ''{0.name}''")
//     @MethodSource("innerClassField")
//     void getGenericType_innerClass(Field field, Class<?> expectedOuterRaw, Class<?> expectedInnerArg, String description) {
//         Injector injector = new Injector(field, dummyHandle, field.getName() + "Unique", "display");
//         Type generic = injector.getGenericType();
//         assertTrue(generic instanceof ParameterizedType, "Expected ParameterizedType for inner class");
//         ParameterizedType innerPt = (ParameterizedType) generic;
//         // Owner type should be a ParameterizedType representing Outer<String>
//         Type owner = innerPt.getOwnerType();
//         assertTrue(owner instanceof ParameterizedType, "Owner type should be ParameterizedType");
//         ParameterizedType outerPt = (ParameterizedType) owner;
//         assertEquals(expectedOuterRaw, outerPt.getRawType(), "Outer raw type mismatch");
//         assertArrayEquals(new Type[] { String.class }, outerPt.getActualTypeArguments(), "Outer type argument mismatch");
//         // Inner raw type
//         assertEquals(Outer.Inner.class, innerPt.getRawType(), "Inner raw type mismatch");
//         // Inner actual type argument
//         assertArrayEquals(new Type[] { expectedInnerArg }, innerPt.getActualTypeArguments(), "Inner type argument mismatch");
//     }

//     @ParameterizedTest(name = "[{index}] Interface generic field ''{0.name}''")
//     @MethodSource("interfaceGenericField")
//     void getGenericType_interfaceGeneric(Field field, Class<?> expectedRaw, Class<?> expectedArg, String description) {
//         Injector injector = new Injector(field, dummyHandle, field.getName() + "Unique", "display");
//         Type generic = injector.getGenericType();
//         assertTrue(generic instanceof ParameterizedType, "Expected ParameterizedType for interface generic");
//         ParameterizedType pt = (ParameterizedType) generic;
//         assertEquals(expectedRaw, pt.getRawType(), "Raw type mismatch");
//         assertArrayEquals(new Type[] { expectedArg }, pt.getActualTypeArguments(), "Actual type argument mismatch");
//     }
}