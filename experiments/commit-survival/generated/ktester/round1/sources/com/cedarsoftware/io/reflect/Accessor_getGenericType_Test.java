package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Accessor_getGenericType_Test {

    private Field genericListField;

    private Accessor accessor;

    /**
     * A simple class used only for reflection in the tests.
     */
    private static class Sample {

        // generic field – the type we expect to be returned by Accessor#getGenericType()
        List<String> genericList;
    }

    /**
     * Primitive wrapper field.
     */
    private static class PrimitiveWrapperHolder {

        Integer value;
    }

    /**
     * Primitive field.
     */
    private static class PrimitiveHolder {

        int count;
    }

    /**
     * Simple parameterized field.
     */
    private static class ParameterizedHolder {

        List<String> names;
    }

    /**
     * Map with generic parameters.
     */
    private static class MapHolder {

        Map<String, Integer> map;
    }

    /**
     * Various wildcard usages.
     */
    private static class WildcardHolder {

        List<?> unknown;

        List<? extends Number> bounded;

        List<? super Integer> lowerBound;
    }

    /**
     * Nested generic type.
     */
    private static class NestedHolder {

        List<List<String>> nested;
    }

    /**
     * Generic array type.
     */
    private static class GenericArrayHolder {

        List<String>[] array;
    }

    /**
     * Generic class with a type variable.
     */
    private static class GenericHolder<T> {

        T genericVar;
    }

    /**
     * Generic class with a bounded type variable.
     */
    private static class BoundedHolder<T extends Number> {

        List<T> boundedList;
    }

    /**
     * Generic array whose component type is a type variable.
     */
    private static class ArrayHolder<T> {

        T[] typeVarArray;
    }

    /**
     * Static final generic field.
     */
    private static class StaticFinalHolder {

        static final List<String> STATIC_FINAL_LIST = null;
    }

    /**
     * Field of an inner interface type (Map.Entry).
     */
    private static class InnerEntryHolder {

        Map.Entry<String, Integer> entry;
    }

    /**
     * Class used for the method‑accessor test.
     */
    private static class MethodHolder {

        List<String> names;

        List<String> getNames() {
            return names;
        }
    }

    @FunctionalInterface
    private interface Consumer<T> {

        void accept(T t) throws Exception;
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Obtain the Field instance for Sample.genericList via reflection.
        genericListField = Sample.class.getDeclaredField("genericList");
        // Use the public factory method to create an Accessor for the field.
        // The unique field name can be any non‑null string – it is only used internally.
        accessor = Accessor.createFieldAccessor(genericListField, "uniqueGenericList");
    }

    /**
     * Supplies a stream of arguments: the {@link Field} to be wrapped by an
     * {@link Accessor} and a lambda that asserts the expected {@link Type}
     * characteristics.
     */
    private static Stream<Arguments> fieldProvider() throws Exception {
        return Stream.of(// Integer wrapper – generic type is the raw class Integer
        Arguments.of(PrimitiveWrapperHolder.class.getDeclaredField("value"), (Consumer<Type>) type -> {
            assertEquals(Integer.class, type, "Wrapper field should yield Integer.class");
        }), // Primitive int – generic type is the primitive class int
        Arguments.of(PrimitiveHolder.class.getDeclaredField("count"), (Consumer<Type>) type -> {
            assertEquals(int.class, type, "Primitive field should yield int.class");
        }), // List<String> – ParameterizedType with raw type List and arg String
        Arguments.of(ParameterizedHolder.class.getDeclaredField("names"), (Consumer<Type>) type -> {
            assertTrue(type instanceof ParameterizedType, "Expected ParameterizedType");
            ParameterizedType pt = (ParameterizedType) type;
            assertEquals(List.class, pt.getRawType());
            assertArrayEquals(new Type[] { String.class }, pt.getActualTypeArguments());
        }), // Map<String,Integer> – ParameterizedType with two arguments
        Arguments.of(MapHolder.class.getDeclaredField("map"), (Consumer<Type>) type -> {
            assertTrue(type instanceof ParameterizedType);
            ParameterizedType pt = (ParameterizedType) type;
            assertEquals(Map.class, pt.getRawType());
            assertArrayEquals(new Type[] { String.class, Integer.class }, pt.getActualTypeArguments());
        }), // List<?> – ParameterizedType with a WildcardType argument
        Arguments.of(WildcardHolder.class.getDeclaredField("unknown"), (Consumer<Type>) type -> {
            assertTrue(type instanceof ParameterizedType);
            ParameterizedType pt = (ParameterizedType) type;
            assertEquals(List.class, pt.getRawType());
            Type arg = pt.getActualTypeArguments()[0];
            assertTrue(arg instanceof WildcardType);
            WildcardType wt = (WildcardType) arg;
            assertEquals(0, wt.getUpperBounds().length);
            assertEquals(0, wt.getLowerBounds().length);
        }), // List<? extends Number> – Wildcard with upper bound
        Arguments.of(WildcardHolder.class.getDeclaredField("bounded"), (Consumer<Type>) type -> {
            assertTrue(type instanceof ParameterizedType);
            ParameterizedType pt = (ParameterizedType) type;
            Type arg = pt.getActualTypeArguments()[0];
            assertTrue(arg instanceof WildcardType);
            WildcardType wt = (WildcardType) arg;
            assertArrayEquals(new Type[] { Number.class }, wt.getUpperBounds());
            assertEquals(0, wt.getLowerBounds().length);
        }), // List<? super Integer> – Wildcard with lower bound
        Arguments.of(WildcardHolder.class.getDeclaredField("lowerBound"), (Consumer<Type>) type -> {
            assertTrue(type instanceof ParameterizedType);
            ParameterizedType pt = (ParameterizedType) type;
            Type arg = pt.getActualTypeArguments()[0];
            assertTrue(arg instanceof WildcardType);
            WildcardType wt = (WildcardType) arg;
            assertArrayEquals(new Type[] { Integer.class }, wt.getLowerBounds());
            assertEquals(0, wt.getUpperBounds().length);
        }), // List<List<String>> – nested ParameterizedType
        Arguments.of(NestedHolder.class.getDeclaredField("nested"), (Consumer<Type>) type -> {
            assertTrue(type instanceof ParameterizedType);
            ParameterizedType outer = (ParameterizedType) type;
            assertEquals(List.class, outer.getRawType());
            Type inner = outer.getActualTypeArguments()[0];
            assertTrue(inner instanceof ParameterizedType);
            ParameterizedType innerPt = (ParameterizedType) inner;
            assertEquals(List.class, innerPt.getRawType());
            assertArrayEquals(new Type[] { String.class }, innerPt.getActualTypeArguments());
        }), // List<String>[] – GenericArrayType with component List<String>
        Arguments.of(GenericArrayHolder.class.getDeclaredField("array"), (Consumer<Type>) type -> {
            assertTrue(type instanceof GenericArrayType);
            GenericArrayType gat = (GenericArrayType) type;
            Type comp = gat.getGenericComponentType();
            assertTrue(comp instanceof ParameterizedType);
            ParameterizedType pt = (ParameterizedType) comp;
            assertEquals(List.class, pt.getRawType());
            assertArrayEquals(new Type[] { String.class }, pt.getActualTypeArguments());
        }), // Type variable D in a generic class
        Arguments.of(GenericHolder.class.getDeclaredField("genericVar"), (Consumer<Type>) type -> {
            assertTrue(type instanceof TypeVariable);
            TypeVariable<?> tv = (TypeVariable<?>) type;
            assertEquals("T", tv.getName());
            assertArrayEquals(new Type[] { Object.class }, tv.getBounds());
        }), // Static final List<String>
        Arguments.of(StaticFinalHolder.class.getDeclaredField("STATIC_FINAL_LIST"), (Consumer<Type>) type -> {
            assertTrue(type instanceof ParameterizedType);
            ParameterizedType pt = (ParameterizedType) type;
            assertEquals(List.class, pt.getRawType());
            assertArrayEquals(new Type[] { String.class }, pt.getActualTypeArguments());
        }), // Map.Entry<String,Integer> – ParameterizedType with owner type
        Arguments.of(InnerEntryHolder.class.getDeclaredField("entry"), (Consumer<Type>) type -> {
            assertTrue(type instanceof ParameterizedType);
            ParameterizedType pt = (ParameterizedType) type;
            assertEquals(Map.Entry.class, pt.getRawType());
            assertEquals(Map.class, pt.getOwnerType());
            assertArrayEquals(new Type[] { String.class, Integer.class }, pt.getActualTypeArguments());
        }), // Bounded type variable T extends Number inside List<T>
        Arguments.of(BoundedHolder.class.getDeclaredField("boundedList"), (Consumer<Type>) type -> {
            assertTrue(type instanceof ParameterizedType);
            ParameterizedType pt = (ParameterizedType) type;
            assertEquals(List.class, pt.getRawType());
            Type arg = pt.getActualTypeArguments()[0];
            assertTrue(arg instanceof TypeVariable);
            TypeVariable<?> tv = (TypeVariable<?>) arg;
            assertEquals("T", tv.getName());
            assertArrayEquals(new Type[] { Number.class }, tv.getBounds());
        }), // Generic array of type variable T[] inside generic class ArrayHolder<T>
        Arguments.of(ArrayHolder.class.getDeclaredField("typeVarArray"), (Consumer<Type>) type -> {
            assertTrue(type instanceof GenericArrayType);
            GenericArrayType gat = (GenericArrayType) type;
            Type comp = gat.getGenericComponentType();
            assertTrue(comp instanceof TypeVariable);
            TypeVariable<?> tv = (TypeVariable<?>) comp;
            assertEquals("T", tv.getName());
        }));
    }

    @Test
    void getGenericType_returnsFieldGenericType() {
        // GIVEN – the accessor has been created for a field with a generic type
        // (setup performed in @BeforeEach)
        // WHEN
        Type result = accessor.getGenericType();
        // THEN
        assertNotNull(result, "The generic type should not be null");
        assertEquals(genericListField.getGenericType(), result, "Accessor#getGenericType() must return the same generic type as the underlying Field");
    }

    @ParameterizedTest(name = "{index}: {0.name}")
    @MethodSource("fieldProvider")
    void getGenericType_variousFieldTypes(Field field, Consumer<Type> assertion) throws Exception {
        // Arrange – create an Accessor for the supplied field
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-" + field.getName());
        // Act
        Type result = accessor.getGenericType();
        // Assert – delegate to the per‑case lambda
        assertion.accept(result);
    }

//     @Test
//     void getGenericType_methodAccessorConsistency() throws Exception {
//         // Arrange – field and its getter method
//         Field field = MethodHolder.class.getDeclaredField("names");
//         Method method = MethodHolder.class.getDeclaredMethod("getNames");
//         // The Accessor factory for a method accessor expects the Method object, not just its name.
//         Accessor accessor = Accessor.createMethodAccessor(method, "unique-method-names");
//         // Act
//         Type result = accessor.getGenericType();
//         // Assert – should be identical to the field's generic type
//         assertEquals(field.getGenericType(), result, "Method accessor must return the same generic type as the underlying field");
//     }

    @Test
    void getGenericType_referenceEqualityWithField() throws Exception {
        // Arrange – any simple field
        Field field = PrimitiveHolder.class.getDeclaredField("count");
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-count");
        // Act
        Type result = accessor.getGenericType();
        // Assert – the same instance (reference equality)
        assertSame(field.getGenericType(), result, "Accessor#getGenericType() must return the exact same Type instance as Field#getGenericType()");
    }

    @Test
    void getGenericType_nullUnderlyingField_throwsNPE() throws Exception {
        // Arrange – create a normal accessor then replace its private final field with null.
        Field field = PrimitiveHolder.class.getDeclaredField("count");
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-null-test");
        // Use reflection to set the private final 'field' member to null.
        java.lang.reflect.Field accessorField = Accessor.class.getDeclaredField("field");
        accessorField.setAccessible(true);
        accessorField.set(accessor, null);
        // Act & Assert
        assertThrows(NullPointerException.class, accessor::getGenericType, "Calling getGenericType() when the underlying Field is null should throw NPE");
    }
}