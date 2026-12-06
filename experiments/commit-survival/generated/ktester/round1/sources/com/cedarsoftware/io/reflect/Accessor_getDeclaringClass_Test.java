import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Accessor_getDeclaringClass_Test {

    @Mock
    private Field mockField;

    public interface MyInterface {

        String CONSTANT = "CONST";
    }

    public static class ClassB extends Accessor_getDeclaringClass_Test.ClassA {
    }

    public static class SubClass extends Accessor_getDeclaringClass_Test.SuperClass {
    }

//     public interface MyInterface {

        String CONSTANT = "CONST";
    }

    class Sample {

        public int sampleField;
    }

    /* ----------------------------------------------------------------------
     * Helper classes mirroring the JSON test‑case hierarchy.
     * ----------------------------------------------------------------------
     */
    public static class TestClasses {

        public static class ClassA {

            public int x;
        }

        public static class ClassB extends ClassA {
        }

        public static class ClassC {

            public static final String STATIC_VAL = "constant";
        }

        public static class ClassD {

            private long privateField;
        }

        public static class ClassE {

            public int[] intArray;
        }

        public static class Outer {

            public class Inner {

                public int innerField;
            }

            public static class StaticInner {

                private double staticInnerField;
            }
        }

        public static class SuperClass {

            protected int protectedField;
        }

        public static class SubClass extends SuperClass {
        }

        public static class PackageClass {

            // default (package‑private) visibility
            int packageField;
        }

        public static class VolatileClass {

            public volatile long volatileField;
        }

        public static class TransientClass {

            public transient String transientField;
        }

        public enum MyEnum {

            VALUE
        }

        // renamed to avoid clash with the outer test class's MyInterface
        public interface MyInterfaceInTestClasses {

            String CONSTANT = "CONST";
        }

        public static class GenericClass<T> {

            public T value;
        }
    }

    public static class ClassA {

        public int x;
    }

//     public static class ClassB extends ClassA {
    }

    public static class ClassC {

        public static final String STATIC_VAL = "constant";
    }

    public static class ClassD {

        private long privateField;
    }

    public static class ClassE {

        public int[] intArray;
    }

    public static class Outer {

        public class Inner {

            public int innerField;
        }

        public static class StaticInner {

            private double staticInnerField;
        }
    }

    public class Inner {

        public int innerField;
    }

    public static class StaticInner {

        private double staticInnerField;
    }

    public static class SuperClass {

        protected int protectedField;
    }

//     public static class SubClass extends SuperClass {
    }

    public static class PackageClass {

        // default (package‑private) visibility
        int packageField;
    }

    public static class VolatileClass {

        public volatile long volatileField;
    }

    public static class TransientClass {

        public transient String transientField;
    }

    // renamed to avoid clash with the outer test class's MyInterface
    public interface MyInterfaceInTestClasses {

        String CONSTANT = "CONST";
    }

    public static class GenericClass<T> {

        public T value;
    }

//     public static class ClassA {

        public int x;
    }

//     public static class ClassB extends ClassA {
    }

//     public static class ClassC {

        public static final String STATIC_VAL = "constant";
    }

//     public static class ClassD {

        private long privateField;
    }

//     public static class ClassE {

        public int[] intArray;
    }

//     public static class Outer {

        public class Inner {

            public int innerField;
        }

        public static class StaticInner {

            private double staticInnerField;
        }
    }

//     public class Inner {

        public int innerField;
    }

//     public static class StaticInner {

        private double staticInnerField;
    }

//     public class Inner {

        public int innerField;
    }

//     public static class StaticInner {

        private double staticInnerField;
    }

//     public static class SuperClass {

        protected int protectedField;
    }

//     public static class SubClass extends SuperClass {
    }

//     public static class PackageClass {

        // default (package‑private) visibility
        int packageField;
    }

//     public static class VolatileClass {

        public volatile long volatileField;
    }

//     public static class TransientClass {

        public transient String transientField;
    }

    // renamed to avoid clash with the outer test class's MyInterface
//     public interface MyInterfaceInTestClasses {

        String CONSTANT = "CONST";
    }

//     public static class GenericClass<T> {

        public T value;
    }

    /* ----------------------------------------------------------------------
     * Additional explicit tests (mock based) retained from the original framework.
     * ----------------------------------------------------------------------
     */
    @Nested
    @DisplayName("Mock based verification")
    class MockBasedTests {

//         @Test
//         @DisplayName("Mocked field returns class supplied by the mock")
//         void getDeclaringClass_returnsClassFromMockedField() {
//             // GIVEN – a mocked Field that pretends to belong to java.lang.String
//             when(mockField.getDeclaringClass()).thenReturn(String.class);
//             // AND – an Accessor built from that mocked field
//             Accessor accessor = Accessor.createFieldAccessor(mockField, "uniqueStringField");
//             // WHEN – we ask the accessor for its declaring class
//             Class<?> result = accessor.getDeclaringClass();
//             // THEN – the result matches the class we configured on the mock
//             assertEquals(String.class, result, "Accessor should return the declaring class supplied by the underlying Field");
//             // Verify that the accessor indeed queried the field
//             verify(mockField, times(1)).getDeclaringClass();
//         }

//         @Test
//         @DisplayName("Real field returns its actual declaring class")
//         void getDeclaringClass_returnsActualDeclaringClassForRealField() throws NoSuchFieldException {
//             // GIVEN – a real class with a known field
//             class Sample {
// 
//                 public int sampleField;
//             }
//             Field realField = Sample.class.getDeclaredField("sampleField");
//             // AND – create an Accessor from the real field
//             Accessor accessor = Accessor.createFieldAccessor(realField, "uniqueSampleField");
//             // WHEN – we request the declaring class
//             Class<?> result = accessor.getDeclaringClass();
//             // THEN – the result is the Sample class itself
//             assertEquals(Sample.class, result, "Accessor should return the actual declaring class of the supplied Field");
//         }
    }

//     class Sample {

        public int sampleField;
    }

//     class Sample {

        public int sampleField;
    }

    // inherits protectedField
    private static Stream<Arguments> declaringClassProvider() {
        return Stream.of(Arguments.of(TestClasses.ClassA.class, "x", TestClasses.ClassA.class, "uniqueA_x", false), Arguments.of(TestClasses.ClassB.class, "x", TestClasses.ClassA.class, "uniqueB_x", true), Arguments.of(TestClasses.ClassC.class, "STATIC_VAL", TestClasses.ClassC.class, "uniqueC_static", false), Arguments.of(TestClasses.ClassD.class, "privateField", TestClasses.ClassD.class, "uniqueD_private", false), Arguments.of(TestClasses.ClassE.class, "intArray", TestClasses.ClassE.class, "uniqueE_array", false), Arguments.of(TestClasses.Outer.Inner.class, "innerField", TestClasses.Outer.Inner.class, "uniqueInner_field", false), Arguments.of(TestClasses.SuperClass.class, "protectedField", TestClasses.SuperClass.class, "uniqueSuper_protected", false), Arguments.of(TestClasses.PackageClass.class, "packageField", TestClasses.PackageClass.class, "uniquePkg_default", false), Arguments.of(TestClasses.VolatileClass.class, "volatileField", TestClasses.VolatileClass.class, "uniqueVolatile_field", false), Arguments.of(TestClasses.TransientClass.class, "transientField", TestClasses.TransientClass.class, "uniqueTransient_field", false), Arguments.of(TestClasses.Outer.StaticInner.class, "staticInnerField", TestClasses.Outer.StaticInner.class, "uniqueStaticInner_field", false), Arguments.of(TestClasses.Outer.Inner.class, "this$0", TestClasses.Outer.Inner.class, "uniqueSynthetic_this0", false), Arguments.of(TestClasses.MyEnum.class, "VALUE", TestClasses.MyEnum.class, "uniqueEnum_VALUE", false), Arguments.of(TestClasses.MyInterfaceInTestClasses.class, "CONSTANT", TestClasses.MyInterfaceInTestClasses.class, "uniqueInterface_CONSTANT", false), Arguments.of(TestClasses.GenericClass.class, "value", TestClasses.GenericClass.class, "uniqueGeneric_value", false));
    }

//     @Test
//     void getDeclaringClass_returnsClassFromMockedField() {
//         // GIVEN – a mocked Field that pretends to belong to java.lang.String
//         when(mockField.getDeclaringClass()).thenReturn(String.class);
//         // AND – an Accessor built from that mocked field
//         Accessor accessor = Accessor.createFieldAccessor(mockField, "uniqueStringField");
//         // WHEN – we ask the accessor for its declaring class
//         Class<?> result = accessor.getDeclaringClass();
//         // THEN – the result matches the class we configured on the mock
//         assertEquals(String.class, result, "Accessor should return the declaring class supplied by the underlying Field");
//         // Verify that the accessor indeed queried the field
//         verify(mockField, times(1)).getDeclaringClass();
//     }

//     @Test
//     void getDeclaringClass_returnsActualDeclaringClassForRealField() throws NoSuchFieldException {
//         // GIVEN – a real class with a known field
//         class Sample {
// 
//             public int sampleField;
//         }
//         Field realField = Sample.class.getDeclaredField("sampleField");
//         // AND – create an Accessor from the real field
//         Accessor accessor = Accessor.createFieldAccessor(realField, "uniqueSampleField");
//         // WHEN – we request the declaring class
//         Class<?> result = accessor.getDeclaringClass();
//         // THEN – the result is the Sample class itself
//         assertEquals(Sample.class, result, "Accessor should return the actual declaring class of the supplied Field");
//     }

//     @ParameterizedTest(name = "[{index}] {4} – {1}")
//     @MethodSource("declaringClassProvider")
//     @DisplayName("Accessor#getDeclaringClass() – various field scenarios")
//     void testGetDeclaringClass(String containerClassName, String fieldName, String expectedDeclaring, String uniqueFieldName, boolean usePublicLookup) throws Exception {
//         // Resolve the Field instance according to the scenario
//         Field field = usePublicLookup ? // public / inherited
//         containerClass.getField(fieldName) : // private / declared
//         containerClass.getDeclaredField(fieldName);
//         // Build the Accessor under test
//         Accessor accessor = Accessor.createFieldAccessor(field, uniqueFieldName);
//         // Exercise the method under test
//         Class<?> actual = accessor.getDeclaringClass();
//         // Verify the result matches the expected declaring class
//         assertEquals(expectedDeclaring, actual, () -> String.format("Expected declaring class %s but got %s for field %s.%s", expectedDeclaring.getName(), actual.getName(), containerClass.getName(), fieldName));
//     }

//     @Test
//     @DisplayName("Accessor#getDeclaringClass() – null Field should throw NPE")
//     void testGetDeclaringClass_NullField() {
//         Accessor accessor = Accessor.createFieldAccessor(null, "nullField");
//         assertThrows(NullPointerException.class, accessor::getDeclaringClass, "Calling getDeclaringClass() on an Accessor built with a null Field must throw NPE");
//     }
}