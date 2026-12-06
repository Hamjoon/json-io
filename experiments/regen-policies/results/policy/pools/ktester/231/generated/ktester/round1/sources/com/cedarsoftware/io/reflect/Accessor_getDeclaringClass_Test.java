import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Accessor_getDeclaringClass_Test {

//     private Accessor accessor;

    private Field field;

    class GenericInner {

//         T genericField;
    }

    /**
     * Simple class used for the declared‑field test.
     */
    private static class SimpleClass {

        private int privateInt;

        public String publicString;
    }

    // no additional fields
    private static class SubClass extends SuperClass {
    }

    /**
     * Simple class with various kinds of fields.
     */
    static class SampleClass {

        public int publicInt;

        private String privateStr;

        static double staticDouble;
    }

    /**
     * Superclass used for inherited‑field tests.
     */
    static class SuperClass {

        protected long protectedLong;
    }

    /**
     * Interface containing a constant (public static final field).
     */
    interface SampleInterface {

        int CONST = 42;
    }

    /**
     * Outer class with a non‑static inner class (produces a synthetic field).
     */
    static class OuterClass {

        class InnerClass {

            int innerField;
        }
    }

    class InnerClass {

        int innerField;
    }

//     class InnerClass {

        int innerField;
    }

    /**
     * Abstract superclass with a protected field.
     */
    static abstract class AbstractSuperClass {

        protected long abstractProtected;
    }

    // no extra fields
    static class ConcreteSub extends AbstractSuperClass {
    }

    /**
     * Generic container with a generic inner class.
     */
    static class GenericContainer<T> {

        class GenericInner {

            T genericField;
        }
    }

//     class GenericInner {

        T genericField;
    }

//     class GenericInner {

        T genericField;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset per‑test state.
        accessor = null;
        field = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC / avoid accidental reuse.
        accessor = null;
        field = null;
    }

//     @Test
//     @DisplayName("getDeclaringClass returns the class that actually declares the field")
//     void testDeclaringClassForDeclaredField() throws NoSuchFieldException {
//         // given: a private field declared directly in SimpleClass
//         field = SimpleClass.class.getDeclaredField("privateInt");
//         accessor = Accessor.createFieldAccessor(field, "uniquePrivateInt");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(SimpleClass.class, declaringClass, "The declaring class should be SimpleClass for a field declared there");
//     }

//     @Test
//     @DisplayName("getDeclaringClass returns the superclass that declares an inherited public field")
//     void testDeclaringClassForInheritedField() throws NoSuchFieldException {
//         // given: a protected field defined in SuperClass but accessed via SubClass
//         // getField works for public/protected members
//         field = SubClass.class.getField("protectedLong");
//         accessor = Accessor.createFieldAccessor(field, "uniqueSuperLong");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(SuperClass.class, declaringClass, "The declaring class should be SuperClass for an inherited public field");
//     }

//     @Test
//     @DisplayName("Declared public instance field returns its own class")
//     void testPublicInstanceFieldDeclaredInClass() throws NoSuchFieldException {
//         // given: a public field declared directly in SampleClass
//         field = SampleClass.class.getField("publicInt");
//         accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(SampleClass.class, declaringClass, "The declaring class should be SampleClass for a public instance field declared there");
//     }

//     @Test
//     @DisplayName("Declared private instance field returns its own class")
//     void testPrivateInstanceFieldDeclaredInClass() throws NoSuchFieldException {
//         // given: a private field declared directly in SampleClass
//         field = SampleClass.class.getDeclaredField("privateStr");
//         accessor = Accessor.createFieldAccessor(field, "uniquePrivateStr");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(SampleClass.class, declaringClass, "The declaring class should be SampleClass for a private instance field declared there");
//     }

//     @Test
//     @DisplayName("Inherited protected field returns the superclass that declares it")
//     void testInheritedProtectedField() throws NoSuchFieldException {
//         // given: a protected field declared in SuperClass but accessed via SubClass
//         field = SuperClass.class.getDeclaredField("protectedLong");
//         accessor = Accessor.createFieldAccessor(field, "uniqueProtectedLong");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(SuperClass.class, declaringClass, "The declaring class should be SuperClass for an inherited protected field");
//     }

//     @Test
//     @DisplayName("Static field still returns its declaring class")
//     void testStaticField() throws NoSuchFieldException {
//         // given: a static field declared in SampleClass
//         field = SampleClass.class.getDeclaredField("staticDouble");
//         accessor = Accessor.createFieldAccessor(field, "uniqueStaticDouble");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(SampleClass.class, declaringClass, "The declaring class should be SampleClass for a static field");
//     }

//     @Test
//     @DisplayName("Interface constant returns the interface type")
//     void testInterfaceConstant() throws NoSuchFieldException {
//         // given: a constant declared in an interface
//         field = SampleInterface.class.getField("CONST");
//         accessor = Accessor.createFieldAccessor(field, "uniqueConst");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(SampleInterface.class, declaringClass, "The declaring class should be the interface for a constant field");
//     }

//     @Test
//     @DisplayName("Enum field returns the enum type")
//     void testEnumField() throws NoSuchFieldException {
//         // given: an explicit field declared inside an enum
//         field = SampleEnum.class.getDeclaredField("enumField");
//         accessor = Accessor.createFieldAccessor(field, "uniqueEnumField");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(SampleEnum.class, declaringClass, "The declaring class should be the enum type for a field declared inside an enum");
//     }

//     @Test
//     @DisplayName("Field declared in a non‑static inner class returns the inner class type")
//     void testInnerClassField() throws NoSuchFieldException {
//         // given: a field declared inside OuterClass.InnerClass
//         field = OuterClass.InnerClass.class.getDeclaredField("innerField");
//         accessor = Accessor.createFieldAccessor(field, "uniqueInnerField");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(OuterClass.InnerClass.class, declaringClass, "The declaring class should be the inner class for a field declared there");
//     }

//     @Test
//     @DisplayName("Protected field declared in an abstract superclass returns that abstract class")
//     void testAbstractSuperclassProtectedField() throws NoSuchFieldException {
//         // given: a protected field declared in AbstractSuperClass
//         field = AbstractSuperClass.class.getDeclaredField("abstractProtected");
//         accessor = Accessor.createFieldAccessor(field, "uniqueAbstractProtected");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(AbstractSuperClass.class, declaringClass, "The declaring class should be the abstract superclass for its protected field");
//     }

//     @Test
//     @DisplayName("Field declared in a generic inner class returns the generic inner class")
//     void testGenericInnerClassField() throws NoSuchFieldException {
//         // given: a field declared inside GenericContainer.GenericInner
//         field = GenericContainer.GenericInner.class.getDeclaredField("genericField");
//         accessor = Accessor.createFieldAccessor(field, "uniqueGenericField");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(GenericContainer.GenericInner.class, declaringClass, "The declaring class should be the generic inner class irrespective of type parameters");
//     }

//     @Test
//     @DisplayName("Synthetic field generated for a non‑static inner class returns the inner class")
//     void testSyntheticField() throws NoSuchFieldException {
//         // given: the compiler‑generated synthetic field (e.g., this$0) inside InnerClass
//         Field[] declared = OuterClass.InnerClass.class.getDeclaredFields();
//         Field synthetic = Stream.of(declared).filter(Field::isSynthetic).findFirst().orElseThrow(() -> new AssertionError("Synthetic field not found"));
//         accessor = Accessor.createFieldAccessor(synthetic, "uniqueSynthetic");
//         // when
//         Class<?> declaringClass = accessor.getDeclaringClass();
//         // then
//         assertEquals(OuterClass.InnerClass.class, declaringClass, "The declaring class should be the inner class that actually declares the synthetic field");
//     }

//     @Test
//     @DisplayName("Creating Accessor with null Field throws NullPointerException on getDeclaringClass")
//     void testNullFieldThrowsNPE() {
//         // given: a null Field reference
//         Accessor nullAccessor = Accessor.createFieldAccessor(null, "nullField");
//         // when / then
//         assertThrows(NullPointerException.class, nullAccessor::getDeclaringClass, "Calling getDeclaringClass on an Accessor with a null underlying Field should throw NPE");
//     }
}