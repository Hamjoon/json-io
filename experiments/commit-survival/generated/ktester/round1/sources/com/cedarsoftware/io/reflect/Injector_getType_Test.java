import com.cedarsoftware.io.reflect.Injector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

class Injector_getType_Test {

    private Injector stringInjector;

    private Injector intInjector;

    private Injector arrayInjector;

    /**
     * Simple class used only for obtaining {@link Field} objects in the original tests.
     */
    private static class Sample {

        public String stringField;

        public int intField;

        public double[] doubleArrayField;
    }

    /**
     * Helper class that contains a wide variety of field declarations.
     */
    private static class TestFields {

        public int intPrimitive;

        public String stringObject;

        public int[] intArray;

        public String[][] string2DArray;

        public List<String> stringList;

        public Map<String, Integer> stringIntegerMap;

        public Set<BigDecimal> bigDecimalSet;

        public CustomClass customObject;

        public static final double staticFinalDouble = 3.14;

        public long longPrimitive;

        public boolean booleanPrimitive;

        public char charPrimitive;

//         public Day enumField;

        public Runnable runnableField;
    }

    /**
     * Generic holder used to test a field whose compile‑time type is a type variable.
     */
    private static class GenericHolder<T> {

        public T genericField;
    }

    /**
     * Simple user‑defined class.
     */
    private static class CustomClass {
    }

    /**
     * Outer class with a non‑static inner class.
     */
    private static class Outer {

        class Inner {
        }

        public Inner innerField;
    }

    class Inner {
    }

//     class Inner {
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Obtain the fields from the Sample class.
        Field stringFld = Sample.class.getField("stringField");
        Field intFld = Sample.class.getField("intField");
        Field arrayFld = Sample.class.getField("doubleArrayField");
        // Use the public static factory method – it builds the necessary MethodHandle internally.
        stringInjector = Injector.create(stringFld, "stringField");
        intInjector = Injector.create(intFld, "intField");
        arrayInjector = Injector.create(arrayFld, "doubleArrayField");
    }

    /**
     * Provides a stream of {@link Arguments} where each argument consists of:
     * <ul>
     *   <li>a {@link Field} instance</li>
     *   <li>the expected {@link Class} returned by {@link Injector#getType()}</li>
     * </ul>
     */
//     private static Stream<Arguments> provideFieldsForGetType() throws Exception {
//         // Primitive int
//         Field intPrim = TestFields.class.getField("intPrimitive");
//         // Primitive long
//         Field longPrim = TestFields.class.getField("longPrimitive");
//         // Primitive boolean
//         Field boolPrim = TestFields.class.getField("booleanPrimitive");
//         // Primitive char
//         Field charPrim = TestFields.class.getField("charPrimitive");
//         // Object String
//         Field strObj = TestFields.class.getField("stringObject");
//         // 1‑dimensional int array
//         Field intArr = TestFields.class.getField("intArray");
//         // 2‑dimensional String array
//         Field str2DArr = TestFields.class.getField("string2DArray");
//         // Generic List (type erasure → List.class)
//         Field listFld = TestFields.class.getField("stringList");
//         // Generic Map (type erasure → Map.class)
//         Field mapFld = TestFields.class.getField("stringIntegerMap");
//         // Generic Set (type erasure → Set.class)
//         Field setFld = TestFields.class.getField("bigDecimalSet");
//         // Custom user‑defined class
//         Field customFld = TestFields.class.getField("customObject");
//         // Static final primitive double
//         Field staticFinalDoubleFld = TestFields.class.getField("staticFinalDouble");
//         // Enum field
//         Field enumFld = TestFields.class.getField("enumField");
//         // Interface field
//         Field runnableFld = TestFields.class.getField("runnableField");
//         // Type‑variable field inside a generic class (erases to Object.class)
//         Field genericFld = GenericHolder.class.getDeclaredField("genericField");
//         // Non‑static inner class field
//         Field innerFld = Outer.class.getField("innerField");
//         return Stream.of(Arguments.of(intPrim, int.class), Arguments.of(longPrim, long.class), Arguments.of(boolPrim, boolean.class), Arguments.of(charPrim, char.class), Arguments.of(strObj, String.class), Arguments.of(intArr, int[].class), Arguments.of(str2DArr, String[][].class), Arguments.of(listFld, List.class), Arguments.of(mapFld, Map.class), Arguments.of(setFld, Set.class), Arguments.of(customFld, CustomClass.class), Arguments.of(staticFinalDoubleFld, double.class), Arguments.of(enumFld, Day.class), Arguments.of(runnableFld, Runnable.class), Arguments.of(genericFld, Object.class), Arguments.of(innerFld, Outer.Inner.class));
//     }

    @Test
    void getType_returnsStringClass_forStringField() {
        Assertions.assertEquals(String.class, stringInjector.getType(), "Injector.getType() should return String.class for a String field");
    }

    @Test
    void getType_returnsIntPrimitiveClass_forIntField() {
        Assertions.assertEquals(int.class, intInjector.getType(), "Injector.getType() should return int.class for an int field");
    }

    @Test
    void getType_returnsArrayClass_forDoubleArrayField() {
        Assertions.assertEquals(double[].class, arrayInjector.getType(), "Injector.getType() should return double[].class for a double array field");
    }

    @ParameterizedTest(name = "[{index}] Field ''{0}'' → expected type {1}")
    @MethodSource("provideFieldsForGetType")
    void getType_returnsExpectedClass(Field field, Class<?> expected) {
        // The unique field name can simply be the field's own name for the purpose of these tests.
        Injector injector = Injector.create(field, field.getName());
        Assertions.assertEquals(expected, injector.getType(), () -> ("Injector.getType() returned wrong Class for field '" + field.getName()) + "'");
    }

    @Test
    void getType_throwsNullPointerException_whenInternalFieldIsNull() throws Exception {
        // Create a normal injector first.
        Field fld = Sample.class.getField("stringField");
        Injector injector = Injector.create(fld, "stringField");
        // Use reflection to nullify the private 'field' member inside Injector.
        Field internal = Injector.class.getDeclaredField("field");
        internal.setAccessible(true);
        internal.set(injector, null);
        // The contract of Injector#getType() is to call Field#getType(),
        // which will now throw NPE because the internal field reference is null.
        Assertions.assertThrows(NullPointerException.class, injector::getType, "Expected NullPointerException when internal Field is null");
    }
}