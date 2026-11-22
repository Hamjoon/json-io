import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MetaUtils_trySetAccessible_Test {

    class Dummy {

        private String secret = "hidden";
    }

//     class Dummy {

        private String whisper() {
            return "shhh";
        }
    }

    /**
     * Simple dummy class used in some tests.
     */
//     class Dummy {

        private String secret = "hidden";

        private String whisper() {
            return "shhh";
        }
    }

    /**
     * An {@link AccessibleObject} implementation whose {@code setAccessible}
     * method always throws a {@link RuntimeException}. Used to verify that
     * {@code MetaUtils.trySetAccessible} swallows such exceptions.
     */
    class ExplodingAccessibleObject extends AccessibleObject {

        @Override
        public void setAccessible(boolean flag) {
            throw new RuntimeException("boom");
        }
    }

    /**
     * Simple class with a private field, method and constructor used for
     * reflection tests.
     */
    static class SampleClass {

        private String value = "secret";

        private SampleClass() {
        }

        private String secret() {
            return "shhh";
        }
    }

//     class Dummy {

        private String secret = "hidden";
    }

//     class Dummy {

        private String whisper() {
            return "shhh";
        }
    }

    static Stream<Exception> ignoredExceptionsProvider() {
        return Stream.of(new SecurityException("security"), new InaccessibleObjectException("inaccessible"), new IllegalStateException("illegal state"), new IllegalArgumentException("illegal argument"));
    }

    static Stream<Error> propagatedErrorsProvider() {
        return Stream.of(new AssertionError("assertion error"), new OutOfMemoryError("oom"));
    }

//     @Test
//     void trySetAccessible_makesPrivateFieldAccessible() throws Exception {
//         // GIVEN – a class with a private field
//         class Dummy {
// 
//             private String secret = "hidden";
//         }
//         Dummy instance = new Dummy();
//         Field field = Dummy.class.getDeclaredField("secret");
//         // pre‑condition: the field is not accessible
//         assertFalse(field.canAccess(instance), "Field should not be accessible before calling trySetAccessible");
//         // WHEN – we ask MetaUtils to make it accessible
//         MetaUtils.trySetAccessible(field);
//         // THEN – the field becomes accessible and we can read its value
//         assertTrue(field.canAccess(instance), "Field should be accessible after calling trySetAccessible");
//         Object value = field.get(instance);
//         assertEquals("hidden", value);
//     }

//     @Test
//     void trySetAccessible_swallowsExceptionFromAccessibleObject() {
//         // GIVEN – an AccessibleObject whose setAccessible method always throws
//         AccessibleObject exploding = new ExplodingAccessibleObject();
//         // WHEN – we invoke the method under test – it must NOT propagate the exception
//         assertDoesNotThrow(() -> MetaUtils.trySetAccessible(exploding), "MetaUtils.trySetAccessible should swallow any exception thrown by setAccessible");
//     }

//     @Test
//     void trySetAccessible_onPrivateMethodMakesItInvocable() throws Exception {
//         // GIVEN – a class with a private method
//         class Dummy {
// 
//             private String whisper() {
//                 return "shhh";
//             }
//         }
//         Method method = Dummy.class.getDeclaredMethod("whisper");
//         Dummy instance = new Dummy();
//         // pre‑condition: method is not accessible
//         assertFalse(method.canAccess(instance), "Method should not be accessible before calling trySetAccessible");
//         // WHEN
//         MetaUtils.trySetAccessible(method);
//         // THEN – we can invoke it successfully
//         assertTrue(method.canAccess(instance), "Method should be accessible after calling trySetAccessible");
//         Object result = method.invoke(instance);
//         assertEquals("shhh", result);
//     }

//     @Test
//     void trySetAccessible_success_privateField() throws Exception {
//         // GIVEN – a private field of SampleClass
//         SampleClass instance = new SampleClass();
//         Field field = SampleClass.class.getDeclaredField("value");
//         // pre‑condition: field is not accessible
//         assertFalse(field.canAccess(instance), "Field should be inaccessible before trySetAccessible");
//         // WHEN
//         MetaUtils.trySetAccessible(field);
//         // THEN – field becomes accessible and we can read its value
//         assertTrue(field.canAccess(instance), "Field should be accessible after trySetAccessible");
//         assertEquals("secret", field.get(instance));
//     }

//     @Test
//     void trySetAccessible_nullInput() {
//         // GIVEN a null reference
//         AccessibleObject nullObj = null;
//         // WHEN / THEN – the call must not throw any exception
//         assertDoesNotThrow(() -> MetaUtils.trySetAccessible(nullObj), "Calling trySetAccessible with null should be safely ignored");
//     }

//     @Test
//     void trySetAccessible_alreadyAccessible_publicField() throws Exception {
//         // GIVEN – a public static field that is already accessible
//         Field field = String.class.getField("CASE_INSENSITIVE_ORDER");
//         // sanity check – the field is already accessible
//         assertTrue(field.canAccess(null), "Public field should already be accessible");
//         // WHEN – invoke the utility (should be a no‑op)
//         MetaUtils.trySetAccessible(field);
//         // THEN – accessibility flag remains true and no exception is thrown
//         assertTrue(field.canAccess(null), "Field should remain accessible after trySetAccessible");
//     }

//     @Test
//     void trySetAccessible_methodObject_privateMethod() throws Exception {
//         // GIVEN – a private method of SampleClass
//         Method method = SampleClass.class.getDeclaredMethod("secret");
//         SampleClass instance = new SampleClass();
//         assertFalse(method.canAccess(instance), "Method should be inaccessible before trySetAccessible");
//         // WHEN
//         MetaUtils.trySetAccessible(method);
//         // THEN – method becomes invocable
//         assertTrue(method.canAccess(instance), "Method should be accessible after trySetAccessible");
//         assertEquals("shhh", method.invoke(instance));
//     }

//     @Test
//     void trySetAccessible_constructorObject_privateConstructor() throws Exception {
//         // GIVEN – a private no‑arg constructor of SampleClass
//         Constructor<SampleClass> ctor = SampleClass.class.getDeclaredConstructor();
//         // pre‑condition: not accessible
//         assertFalse(ctor.canAccess(null), "Constructor should be inaccessible before trySetAccessible");
//         // WHEN
//         MetaUtils.trySetAccessible(ctor);
//         // THEN – we can instantiate the class via reflection
//         assertTrue(ctor.canAccess(null), "Constructor should be accessible after trySetAccessible");
//         SampleClass instance = ctor.newInstance();
//         assertNotNull(instance);
//     }

//     @ParameterizedTest(name = "trySetAccessible_swallows_{0}")
//     @MethodSource("ignoredExceptionsProvider")
//     void trySetAccessible_ignoresVariousExceptions(Exception toThrow) throws Exception {
//         // GIVEN – a mock AccessibleObject that throws the supplied exception when setAccessible(true) is called
//         AccessibleObject mock = mock(AccessibleObject.class);
//         doThrow(toThrow).when(mock).setAccessible(true);
//         // WHEN / THEN – the utility must NOT propagate the exception
//         assertDoesNotThrow(() -> MetaUtils.trySetAccessible(mock), "Exception " + toThrow.getClass().getSimpleName() + " should be swallowed");
//     }

//     @ParameterizedTest(name = "trySetAccessible_propagates_{0}")
//     @MethodSource("propagatedErrorsProvider")
//     void trySetAccessible_propagatesErrors(Error toThrow) throws Exception {
//         // GIVEN – a mock AccessibleObject that throws the supplied Error when setAccessible(true) is called
//         AccessibleObject mock = mock(AccessibleObject.class);
//         doThrow(toThrow).when(mock).setAccessible(true);
//         // WHEN / THEN – the Error must escape the utility method
//         assertThrows(toThrow.getClass(), () -> MetaUtils.trySetAccessible(mock), "Error " + toThrow.getClass().getSimpleName() + " should propagate");
//     }
}