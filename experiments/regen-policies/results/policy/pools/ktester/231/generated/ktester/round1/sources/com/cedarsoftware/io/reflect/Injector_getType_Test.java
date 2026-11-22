package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Injector_getType_Test {

    /**
     * Holds a reference to the Sample class for reuse in the tests.
     */
    private static Class<Sample> sampleClass;

    /**
     * Sample class that contains fields of every type we need to test.
     */
    @SuppressWarnings("unused")
    private static class Sample {

        /* Primitive fields */
        public int primitiveInt;

        public boolean primitiveBoolean;

        public double primitiveDouble;

        /* Primitive wrapper fields */
        public Integer integerWrapper;

        public Boolean booleanWrapper;

        /* Reference fields */
        public String objectString;

        public Map<String, Integer> objectMap;

        /* Generic fields (raw type is List / Map) */
        public List<String> genericList;

        public Map<Integer, String> genericMap;

        /* Wildcard generic fields */
        public List<?> wildcardList;

        public Set<? extends Number> wildcardSet;

        /* Array fields */
        public int[] intArray;

        public String[] stringArray;

        public int[][] int2dArray;

        public String[][][] string3dArray;

        /* Static / final fields */
        public static final int staticFinalInt = 42;

        public static String staticString;

        public final Map<String, String> finalMap = Collections.emptyMap();
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Resolve the Sample class once for all tests.
        sampleClass = Sample.class;
    }

    /**
     * Creates an {@link Injector} for the given {@code fieldName} using the
     * two‑argument {@code create(Field, String)} factory method.
     */
    private static Injector injectorFor(String fieldName) throws Exception {
        Field f = sampleClass.getDeclaredField(fieldName);
        // Ensure the field is accessible – use trySetAccessible for Java 9+,
        // falling back to setAccessible for older runtimes.
        if (!f.trySetAccessible()) {
            f.setAccessible(true);
        }
        return Injector.create(f, "uid-" + fieldName);
    }

    /**
     * Creates an {@link Injector} for the given {@code fieldName} using the
     * three‑argument overload {@code create(Field, String, String)}.
     */
    private static Injector injectorForWithMethod(String fieldName) throws Exception {
        Field f = sampleClass.getDeclaredField(fieldName);
        if (!f.trySetAccessible()) {
            f.setAccessible(true);
        }
        // The API expects (Field, uid, methodName).  The original test passed the
        // arguments in the wrong order, which caused a null Injector to be returned.
        return Injector.create(f, "uid-" + fieldName, "dummyMethod");
    }

    static Stream<Arguments> primitiveFieldProvider() {
        return Stream.of(Arguments.of("primitiveInt", int.class), Arguments.of("primitiveBoolean", boolean.class), Arguments.of("primitiveDouble", double.class));
    }

    static Stream<Arguments> referenceFieldProvider() {
        return Stream.of(Arguments.of("objectString", String.class), Arguments.of("objectMap", Map.class));
    }

    static Stream<Arguments> wrapperFieldProvider() {
        return Stream.of(Arguments.of("integerWrapper", Integer.class), Arguments.of("booleanWrapper", Boolean.class));
    }

    static Stream<Arguments> arrayFieldProvider() {
        return Stream.of(Arguments.of("intArray", int[].class), Arguments.of("stringArray", String[].class), Arguments.of("int2dArray", int[][].class), Arguments.of("string3dArray", String[][][].class));
    }

    static Stream<Arguments> genericFieldProvider() {
        return Stream.of(Arguments.of("genericList", List.class), Arguments.of("genericMap", Map.class));
    }

    static Stream<Arguments> wildcardFieldProvider() {
        return Stream.of(Arguments.of("wildcardList", List.class), Arguments.of("wildcardSet", Set.class));
    }

    static Stream<Arguments> staticFinalFieldProvider() {
        return Stream.of(Arguments.of("staticFinalInt", int.class), Arguments.of("staticString", String.class), Arguments.of("finalMap", Map.class));
    }

    /**
     * Verifies that {@code getType()} returns the primitive type for a primitive field.
     */
    @Test
    void getType_returnsPrimitiveIntClass() throws Exception {
        Field field = sampleClass.getField("primitiveInt");
        Injector injector = Injector.create(field, "uniquePrimitiveInt");
        Class<?> type = injector.getType();
        assertEquals(int.class, type, "Injector should report the primitive int type");
    }

    /**
     * Verifies that {@code getType()} returns the correct reference type for an object field.
     */
    @Test
    void getType_returnsStringClass() throws Exception {
        Field field = sampleClass.getField("objectString");
        Injector injector = Injector.create(field, "uniqueString");
        Class<?> type = injector.getType();
        assertEquals(String.class, type, "Injector should report java.lang.String type");
    }

    /**
     * Verifies that {@code getType()} works for a private generic field.
     * The generic information is not required for {@code getType()}, only the raw class.
     */
    @Test
    void getType_returnsListClassForGenericField() throws Exception {
        Field field = sampleClass.getDeclaredField("genericList");
        field.setAccessible(true);
        Injector injector = Injector.create(field, "uniqueList");
        Class<?> type = injector.getType();
        assertEquals(java.util.List.class, type, "Injector should report java.util.List type for generic field");
    }

    /**
     * Verifies that the overload {@code create(Field, String, String)} also yields an Injector
     * whose {@code getType()} matches the field's type.
     */
    @Test
    void getType_usingCreateWithMethodName_returnsCorrectType() throws Exception {
        Field field = sampleClass.getField("objectString");
        // Correct argument order: uid first, then method name.
        Injector injector = Injector.create(field, "uniqueStringWithMethod", "dummyMethod");
        Class<?> type = injector.getType();
        assertEquals(String.class, type);
    }

    @ParameterizedTest(name = "[{index}] primitive field ''{0}'' → {1}")
    @MethodSource("primitiveFieldProvider")
    void getType_primitiveFields(String fieldName, Class<?> expected) throws Exception {
        Injector injector = injectorFor(fieldName);
        assertEquals(expected, injector.getType(), () -> "Expected type for primitive field '" + fieldName + "' to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] reference field ''{0}'' → {1}")
    @MethodSource("referenceFieldProvider")
    void getType_referenceFields(String fieldName, Class<?> expected) throws Exception {
        Injector injector = injectorFor(fieldName);
        assertEquals(expected, injector.getType(), () -> "Expected type for reference field '" + fieldName + "' to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] wrapper field ''{0}'' → {1}")
    @MethodSource("wrapperFieldProvider")
    void getType_wrapperFields(String fieldName, Class<?> expected) throws Exception {
        Injector injector = injectorFor(fieldName);
        assertEquals(expected, injector.getType(), () -> "Expected type for wrapper field '" + fieldName + "' to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] array field ''{0}'' → {1}")
    @MethodSource("arrayFieldProvider")
    void getType_arrayFields(String fieldName, Class<?> expected) throws Exception {
        Injector injector = injectorFor(fieldName);
        assertEquals(expected, injector.getType(), () -> "Expected type for array field '" + fieldName + "' to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] generic field ''{0}'' → {1}")
    @MethodSource("genericFieldProvider")
    void getType_genericFields(String fieldName, Class<?> expected) throws Exception {
        Injector injector = injectorFor(fieldName);
        assertEquals(expected, injector.getType(), () -> "Expected raw type for generic field '" + fieldName + "' to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] wildcard field ''{0}'' → {1}")
    @MethodSource("wildcardFieldProvider")
    void getType_wildcardGenericFields(String fieldName, Class<?> expected) throws Exception {
        Injector injector = injectorFor(fieldName);
        assertEquals(expected, injector.getType(), () -> "Expected raw type for wildcard generic field '" + fieldName + "' to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] static/final field ''{0}'' → {1}")
    @MethodSource("staticFinalFieldProvider")
    void getType_staticAndFinalFields(String fieldName, Class<?> expected) throws Exception {
        Injector injector = injectorFor(fieldName);
        assertEquals(expected, injector.getType(), () -> "Expected type for static/final field '" + fieldName + "' to be " + expected);
    }

    @Test
    void getType_nullField_throwsNullPointerException() throws Exception {
        // Create a normal injector first.
        Injector injector = injectorFor("primitiveInt");
        // Use reflection to replace the private final 'field' with null.
        Field internalField = Injector.class.getDeclaredField("field");
        internalField.setAccessible(true);
        internalField.set(injector, null);
        // Now calling getType() must throw NPE because the underlying field is null.
        assertThrows(NullPointerException.class, injector::getType, "Calling getType() on an Injector with a null field should throw NPE");
    }
}
