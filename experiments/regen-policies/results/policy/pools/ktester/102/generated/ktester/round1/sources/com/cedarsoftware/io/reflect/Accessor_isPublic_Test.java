import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Accessor_isPublic_Test {

//     private Accessor publicFieldAccessor;

//     private Accessor privateFieldAccessor;

//     private Accessor protectedFieldAccessor;

//     private Accessor packageFieldAccessor;

    public static class PublicAbstractMethod extends Accessor_isPublic_Test.AbstractBase {

        @Override
        public void doWork() {
        }
    }

    public interface InterfaceMethod {

//         void execute() {
//         }
    }

    /**
     * Simple class containing fields with different visibility levels.
     */
    private static class Sample {

        public int publicField;

        private int privateField;

        protected int protectedField;

        // package‑private
        int packageField;
    }

    /**
     * Class with fields of every Java visibility level.
     */
    static class SampleFields {

        public int publicField;

        private int privateField;

        protected int protectedField;

        // default (package‑private)
        int packageField;

        public static final int publicStaticFinal = 1;

        public static int publicStatic = 2;

        protected static int protectedStatic = 3;

        static int packageStatic = 4;

        private static int privateStatic = 5;
    }

    /**
     * Class with a dummy field used when creating method accessors and a
     * collection of methods with various visibility modifiers.
     */
    static class SampleMethods {

        // dummy field – its only purpose is to give us a {@link Field}
        // instance whose declaring class we can pass to the factory method.
        private int dummy;

        public void publicInstance() {
        }

        private void privateInstance() {
        }

        protected void protectedInstance() {
        }

        void packageInstance() {
        }

        public static void publicStatic() {
        }

        private static void privateStatic() {
        }

        protected static void protectedStatic() {
        }

        static void packageStatic() {
        }

        public abstract static class AbstractBase {

            public abstract void doWork();
        }

        public static class PublicAbstractMethod extends AbstractBase {

            @Override
            public void doWork() {
            }
        }

        public interface InterfaceMethod {

            void execute();
        }

        public static class OverloadedMethod {

            public void process() {
            }

            public void process(int i) {
            }

            public void process(String s) {
            }
        }
    }

    public abstract static class AbstractBase {

        public abstract void doWork();
    }

//     public static class PublicAbstractMethod extends AbstractBase {

        @Override
        public void doWork() {
        }
    }

//     public interface InterfaceMethod {

        void execute();
    }

    public static class OverloadedMethod {

        public void process() {
        }

        public void process(int i) {
        }

        public void process(String s) {
        }
    }

//     public abstract static class AbstractBase {

        public abstract void doWork();
    }

//     public static class PublicAbstractMethod extends AbstractBase {

        @Override
        public void doWork() {
        }
    }

//     public interface InterfaceMethod {

        void execute();
    }

//     public static class OverloadedMethod {

        public void process() {
        }

        public void process(int i) {
        }

        public void process(String s) {
        }
    }

    /**
     * Concrete implementation of the abstract method defined in
     * {@link SampleMethods.AbstractBase}.  Used by the {@code methodProvider}
     * test case.
     */
//     public static class PublicAbstractMethod extends SampleMethods.AbstractBase {

        @Override
        public void doWork() {
        }
    }

    /* --------------------------------------------------------------------- */
    static class NonPublicClass {

        public int publicFieldInNonPublicClass;

        public void publicMethodInNonPublicClass() {
        }
    }

    // implicitly public abstract
    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Obtain Field objects for each visibility level.
        Field publicFld = Sample.class.getDeclaredField("publicField");
        Field privateFld = Sample.class.getDeclaredField("privateField");
        Field protectedFld = Sample.class.getDeclaredField("protectedField");
        Field packageFld = Sample.class.getDeclaredField("packageField");
        // Create Accessor instances via the public factory method.
//         publicFieldAccessor = Accessor.createFieldAccessor(publicFld, "publicField");
//         privateFieldAccessor = Accessor.createFieldAccessor(privateFld, "privateField");
//         protectedFieldAccessor = Accessor.createFieldAccessor(protectedFld, "protectedField");
//         packageFieldAccessor = Accessor.createFieldAccessor(packageFld, "packageField");
    }

    @AfterEach
    void teardownAfterEach() {
        publicFieldAccessor = null;
        privateFieldAccessor = null;
        protectedFieldAccessor = null;
        packageFieldAccessor = null;
    }

    /**
     * Provides fields together with the expected {@code isPublic()} result.
     */
    static Stream<Arguments> fieldProvider() throws Exception {
        return Stream.of(Arguments.of(SampleFields.class.getDeclaredField("publicField"), true), Arguments.of(SampleFields.class.getDeclaredField("privateField"), false), Arguments.of(SampleFields.class.getDeclaredField("protectedField"), false), Arguments.of(SampleFields.class.getDeclaredField("packageField"), false), Arguments.of(SampleFields.class.getDeclaredField("publicStaticFinal"), true), Arguments.of(SampleFields.class.getDeclaredField("publicStatic"), true), Arguments.of(SampleFields.class.getDeclaredField("protectedStatic"), false), Arguments.of(SampleFields.class.getDeclaredField("packageStatic"), false), Arguments.of(SampleFields.class.getDeclaredField("privateStatic"), false), Arguments.of(NonPublicClass.class.getDeclaredField("publicFieldInNonPublicClass"), false));
    }

    /**
     * Provides method information together with the expected {@code isPublic()} result.
     */
    static Stream<Arguments> methodProvider() throws Exception {
        // dummy field from SampleMethods – used for the majority of the entries.
        Field dummy = SampleMethods.class.getDeclaredField("dummy");
        return Stream.of(// instance methods
        Arguments.of(dummy, "publicInstance", true), Arguments.of(dummy, "privateInstance", false), Arguments.of(dummy, "protectedInstance", false), Arguments.of(dummy, "packageInstance", false), // static methods
        Arguments.of(dummy, "publicStatic", true), Arguments.of(dummy, "privateStatic", false), Arguments.of(dummy, "protectedStatic", false), Arguments.of(dummy, "packageStatic", false), // abstract method (public) – we can use a null field because the factory
        // only needs the method name for this case.
        Arguments.of(null, "doWork", true), // interface method (implicitly public)
        Arguments.of(null, "execute", true), // overloaded public method – the no‑arg overload is public.
        Arguments.of(null, "process", true));
    }

    /**
     * Provides synthetic / edge‑case methods (expected false).
     */
    static Stream<Arguments> syntheticMethodProvider() throws Exception {
        // Create a synthetic lambda method via a lambda expression.
        Runnable lambda = () -> {
        };
        Method synthetic = lambda.getClass().getDeclaredMethods()[0];
        return Stream.of(Arguments.of((Field) null, synthetic.getName(), false));
    }

    /**
     * Provides method accessors defined inside a non‑public class.
     */
    static Stream<Arguments> nonPublicClassMethodProvider() throws Exception {
        Field dummy = NonPublicClass.class.getDeclaredField("publicFieldInNonPublicClass");
        return Stream.of(Arguments.of(dummy, "publicMethodInNonPublicClass", false));
    }

    @Test
    void isPublic_returnsTrueForPublicField() {
        assertTrue(publicFieldAccessor.isPublic(), "Accessor for a public field should report isPublic() == true");
    }

    @Test
    void isPublic_returnsFalseForPrivateField() {
        assertFalse(privateFieldAccessor.isPublic(), "Accessor for a private field should report isPublic() == false");
    }

    @Test
    void isPublic_returnsFalseForProtectedField() {
        assertFalse(protectedFieldAccessor.isPublic(), "Accessor for a protected field should report isPublic() == false");
    }

    @Test
    void isPublic_returnsFalseForPackagePrivateField() {
        assertFalse(packageFieldAccessor.isPublic(), "Accessor for a package‑private field should report isPublic() == false");
    }

//     @ParameterizedTest(name = "[{index}] Field ''{0}'' expected isPublic={1}")
//     @MethodSource("fieldProvider")
//     void fieldAccessor_isPublic(Field field, boolean expected) {
//         Accessor accessor = Accessor.createFieldAccessor(field, field.getName());
//         assertEquals(expected, accessor.isPublic(), () -> "Field '" + field.getName() + "' declared in " + field.getDeclaringClass().getName() + " should report isPublic() == " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] Method ''{1}'' expected isPublic={2}")
//     @MethodSource("methodProvider")
//     void methodAccessor_isPublic(Field dummyField, String methodName, boolean expected) throws Exception {
//         // Resolve the method to ensure it exists (when dummyField is non‑null).
//         if (dummyField != null) {
//             Class<?> declaringClass = dummyField.getDeclaringClass();
//             declaringClass.getDeclaredMethod(methodName);
//         }
//         Accessor accessor = Accessor.createMethodAccessor(dummyField, methodName, methodName);
//         assertEquals(expected, accessor.isPublic(), () -> "Method '" + methodName + "' should report isPublic() == " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] Synthetic method ''{1}'' expected isPublic={2}")
//     @MethodSource("syntheticMethodProvider")
//     void syntheticMethodAccessor_isPublic(Field dummyField, String syntheticMethodName, boolean expected) {
//         Accessor accessor = Accessor.createMethodAccessor(dummyField, syntheticMethodName, syntheticMethodName);
//         assertEquals(expected, accessor.isPublic(), () -> "Synthetic method '" + syntheticMethodName + "' should report isPublic() == false");
//     }

//     @ParameterizedTest(name = "[{index}] Method in non‑public class ''{1}'' expected isPublic={2}")
//     @MethodSource("nonPublicClassMethodProvider")
//     void nonPublicClassMethodAccessor_isPublic(Field dummyField, String methodName, boolean expected) throws Exception {
//         Accessor accessor = Accessor.createMethodAccessor(dummyField, methodName, methodName);
//         assertEquals(expected, accessor.isPublic(), () -> "Method '" + methodName + "' in non‑public class should report isPublic() == false");
//     }

//     @Test
//     void nullAccessor_isPublic_throws_NullPointerException() {
//         Accessor accessor = null;
//         assertThrows(NullPointerException.class, accessor::isPublic, "Calling isPublic() on a null Accessor reference should throw NullPointerException");
//     }
}