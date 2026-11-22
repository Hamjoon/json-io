// import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.JsonIoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Injector_inject_Test {

//     private Target target;

    class PrivateHolder {

        private final String secret = "x";
    }

//     class PrivateHolder {

        private final String secret = "x";
    }

    /**
     * Simple POJO used as the injection target in the tests.
     */
    static class Target {

        public String strField;

        public int intField;

        public Integer integerObject;

        public Object objectField;

        public final String finalField = "unchanged";

        public static String staticField;
    }

    /**
     * Sub‑class used to test injection of a subclass into a superclass field.
     */
    static class SubClass extends Target {
    }

//     class PrivateHolder {

        private final String secret = "x";
    }

    @BeforeEach
    void setupBeforeEach() {
        target = new Target();
        // reset static field between tests
        Target.staticField = null;
    }

    /**
     * Creates an {@link Injector} instance and injects the supplied internal
     * configuration via reflection.
     *
     * @param field
     * 		the {@link Field} that the injector will target
     * @param methodHandle
     * 		a {@link MethodHandle} to be used for injection
     * 		(may be {@code null})
     * @param useFieldSet
     * 		whether the injector should fall back to
     * 		{@link Field#set(Object, Object)}
     * @param varHandle
     * 		a {@link VarHandle} to trigger the JDK‑17+ path
     * 		(may be {@code null})
     * @return a fully‑initialised {@link Injector}
     */
//     private Injector buildInjector(Field field, MethodHandle methodHandle, boolean useFieldSet, VarHandle varHandle) throws Exception {
//         // The static factory creates a basic injector (methodHandle == null,
//         // useFieldSet == false, varHandle == null).  We then overwrite the
//         // private fields to obtain the exact configuration we need.
//         Injector injector = ((Injector) (Injector.class.getDeclaredMethod("create", Field.class, String.class).invoke(null, field, field.getName())));
//         // injector (MethodHandle)
//         Field mhField = Injector.class.getDeclaredField("injector");
//         mhField.setAccessible(true);
//         mhField.set(injector, methodHandle);
//         // useFieldSet flag
//         Field useFieldSetField = Injector.class.getDeclaredField("useFieldSet");
//         useFieldSetField.setAccessible(true);
//         useFieldSetField.set(injector, useFieldSet);
//         // varHandle (VarHandle)
//         Field varHandleField = Injector.class.getDeclaredField("varHandle");
//         varHandleField.setAccessible(true);
//         varHandleField.set(injector, varHandle);
//         return injector;
//     }

    // Helper method that deliberately throws IllegalAccessException
    private static void illegalAccessThrower(Object o, Object v) throws IllegalAccessException {
        throw new IllegalAccessException("forced");
    }

    // Helper that throws JsonIoException directly
    private static void jsonIoThrower(Object o, Object v) throws JsonIoException {
        throw new JsonIoException("already json");
    }

    /**
     * Verify the normal path where a MethodHandle is used to set a field.
     */
//     @Test
//     void inject_usesMethodHandle_successful() throws Throwable {
//         // Arrange – obtain the field and a MethodHandle that can set it.
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("strField");
//         MethodHandle setter = MethodHandles.lookup().unreflectSetter(field);
//         Injector injector = new Injector(field, setter, "strField", "strField");
//         // Act
//         injector.inject(target, "hello");
//         // Assert
//         assertEquals("hello", target.strField);
//     }

    /**
     * Verify the fallback path that uses {@code Field.set(...)} when the injector
     * was constructed with {@code useFieldSet = true}.
     */
//     @Test
//     void inject_usesFieldSet_successful() throws Exception {
//         // Arrange – create an Injector via the private constructor that forces the
//         // field‑set path.  Reflection is used because the constructor is private.
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("intField");
//         Injector injector;
//         {
//             var ctor = Injector.class.getDeclaredConstructor(Field.class, String.class, String.class, boolean.class);
//             ctor.setAccessible(true);
//             injector = ctor.newInstance(field, "intField", "intField", true);
//         }
//         // Act
//         injector.inject(target, 42);
//         // Assert
//         assertEquals(42, target.intField);
//     }

    /**
     * Verify that a {@link ClassCastException} is handled by converting the supplied
     * value to the field's type and then performing the injection.
     */
//     @Test
//     void inject_classCastException_convertsAndInjects() throws Throwable {
//         // Arrange – field of type {@code Integer} but we will pass a {@code String}.
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("integerObject");
//         MethodHandle setter = MethodHandles.lookup().unreflectSetter(field);
//         Injector injector = new Injector(field, setter, "integerObject", "integerObject");
//         // Act – the MethodHandle will throw ClassCastException; the injector should
//         // convert the string to Integer and set the field.
//         injector.inject(target, "123");
//         // Assert – the conversion should have produced the integer value 123.
//         assertEquals(Integer.valueOf(123), target.integerObject);
//     }

    /**
     * Verify that when the {@code ClassCastException} message contains the text
     * “LinkedHashMap”, a {@link JsonIoException} is thrown with an explanatory
     * message.
     */
//     @Test
//     void inject_classCastExceptionWithLinkedHashMap_throwsJsonIoException() throws Throwable {
//         // Arrange – field of type {@code String} but we will supply a LinkedHashMap.
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("strField");
//         MethodHandle setter = MethodHandles.lookup().unreflectSetter(field);
//         Injector injector = new Injector(field, setter, "strField", "strField");
//         // Act & Assert
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(target, new LinkedHashMap<>()));
//         assertTrue(ex.getMessage().contains("Unable to set field: strField"));
//         assertTrue(ex.getMessage().contains("using"));
//     }

//     @Test
//     void inject_nullObject_throwsJsonIoException() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("strField");
//         Injector injector = buildInjector(field, null, false, null);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(null, "any"));
//         assertTrue(ex.getMessage().contains("Attempting to set field"));
//         assertTrue(ex.getMessage().contains("strField"));
//     }

//     @Test
//     void inject_varHandlePath_successful() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("strField");
//         VarHandle varHandle = MethodHandles.lookup().findVarHandle(Injector_inject_Test.Target.class, "strField", String.class);
//         Injector injector = buildInjector(field, null, false, varHandle);
//         injector.inject(target, "varHandleValue");
//         assertEquals("varHandleValue", target.strField);
//     }

//     @Test
//     void inject_fieldSetPath_successful() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("intField");
//         Injector injector = buildInjector(field, null, true, null);
//         injector.inject(target, 123);
//         assertEquals(123, target.intField);
//     }

//     @Test
//     void inject_methodHandlePath_successful() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("strField");
//         MethodHandle mh = MethodHandles.lookup().unreflectSetter(field);
//         Injector injector = buildInjector(field, mh, false, null);
//         injector.inject(target, "mhValue");
//         assertEquals("mhValue", target.strField);
//     }

//     @Test
//     void inject_classCastException_withoutLinkedHashMap_convertsAndInjects() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("intField");
//         MethodHandle mh = MethodHandles.lookup().unreflectSetter(field);
//         Injector injector = buildInjector(field, mh, false, null);
//         // MethodHandle expects an int; passing a String causes ClassCastException.
//         injector.inject(target, "123");
//         assertEquals(123, target.intField);
//     }

//     @Test
//     void inject_classCastException_conversionFails_throwsJsonIoException() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("intField");
//         MethodHandle mh = MethodHandles.lookup().unreflectSetter(field);
//         Injector injector = buildInjector(field, mh, false, null);
//         // Force Converter.convert to throw a RuntimeException.
//         try (MockedStatic<Converter> mocked = mockStatic(Converter.class)) {
//             mocked.when(() -> Converter.convert(any(), eq(int.class))).thenThrow(new RuntimeException("conversion failure"));
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(target, new Object()));
//             assertTrue(ex.getMessage().contains("Unable to set field"));
//             assertTrue(ex.getMessage().contains("Getting a ClassCastException"));
//             // The cause of the JsonIoException must be the original ClassCastException
//             assertTrue(ex.getCause() instanceof ClassCastException);
//         }
//     }

//     @Test
//     void inject_unexpectedThrowable_wrappedInJsonIoException() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("strField");
//         MethodHandle mh = MethodHandles.lookup().findStatic(Injector_inject_Test.class, "illegalAccessThrower", MethodType.methodType(void.class, Object.class, Object.class));
//         Injector injector = buildInjector(field, mh, false, null);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(target, "trigger"));
//         assertTrue(ex.getMessage().contains("Unable to set field"));
//         assertTrue(ex.getCause() instanceof IllegalAccessException);
//     }

//     @Test
//     void inject_throwingJsonIoException_isReThrownUnchanged() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("strField");
//         MethodHandle mh = MethodHandles.lookup().findStatic(Injector_inject_Test.class, "jsonIoThrower", MethodType.methodType(void.class, Object.class, Object.class));
//         Injector injector = buildInjector(field, mh, false, null);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(target, "any"));
//         assertEquals("already json", ex.getMessage());
//     }

//     @Test
//     void inject_nullIntoPrimitiveField_usingFieldSet_throwsJsonIoException() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("intField");
//         Injector injector = buildInjector(field, null, true, null);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(target, null));
//         assertTrue(ex.getMessage().contains("Unable to set field"));
//         assertTrue(ex.getCause() instanceof IllegalArgumentException);
//     }

//     @Test
//     void inject_varHandleClassCastException_convertsAndInjects() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("intField");
//         VarHandle varHandle = MethodHandles.lookup().findVarHandle(Injector_inject_Test.Target.class, "intField", int.class);
//         Injector injector = buildInjector(field, null, false, varHandle);
//         // Passing a String causes VarHandle.set to throw ClassCastException.
//         injector.inject(target, "123");
//         assertEquals(123, target.intField);
//     }

    // We achieve this by supplying a VarHandle that points to a non‑accessible field.
//     @Test
//     void inject_varHandleUnexpectedThrowable_wrappedInJsonIoException() throws Exception {
//         // Create a private final field that cannot be accessed via VarHandle
//         class PrivateHolder {
// 
//             private final String secret = "x";
//         }
//         Field privateField = PrivateHolder.class.getDeclaredField("secret");
//         VarHandle varHandle = MethodHandles.lookup().findVarHandle(PrivateHolder.class, "secret", String.class);
//         // Build injector targeting the private field of a new holder instance.
//         // dummy, not used
//         Field dummyField = Injector_inject_Test.Target.class.getDeclaredField("strField");
//         Injector injector = buildInjector(dummyField, null, false, varHandle);
//         // The VarHandle will throw IllegalAccessException because the field is final.
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(new PrivateHolder(), "new"));
//         assertTrue(ex.getMessage().contains("Unable to set field"));
//         assertTrue(ex.getCause() instanceof IllegalAccessException);
//     }

//     @Test
//     void inject_fieldSetOnFinalField_throwsJsonIoException() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("finalField");
//         Injector injector = buildInjector(field, null, true, null);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(target, "newValue"));
//         assertTrue(ex.getMessage().contains("Unable to set field"));
//         assertTrue(ex.getCause() instanceof IllegalAccessException);
//     }

//     @Test
//     void inject_methodHandleUnexpectedThrowable_wrappedInJsonIoException() throws Exception {
//         // Re‑use the static helper that throws IllegalAccessException
//         MethodHandle mh = MethodHandles.lookup().findStatic(Injector_inject_Test.class, "illegalAccessThrower", MethodType.methodType(void.class, Object.class, Object.class));
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("strField");
//         Injector injector = buildInjector(field, mh, false, null);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(target, "triggerMHException"));
//         assertTrue(ex.getMessage().contains("Unable to set field"));
//         assertTrue(ex.getCause() instanceof IllegalAccessException);
//     }

//     @Test
//     void inject_nullIntoReferenceField_usingMethodHandle_successful() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("strField");
//         MethodHandle mh = MethodHandles.lookup().unreflectSetter(field);
//         Injector injector = buildInjector(field, mh, false, null);
//         injector.inject(target, null);
//         assertNull(target.strField);
//     }

//     @Test
//     void inject_subclassIntoObjectField_successful() throws Exception {
//         Field field = Injector_inject_Test.Target.class.getDeclaredField("objectField");
//         MethodHandle mh = MethodHandles.lookup().unreflectSetter(field);
//         Injector injector = buildInjector(field, mh, false, null);
//         SubClass sub = new SubClass();
//         injector.inject(target, sub);
//         assertSame(sub, target.objectField);
//     }

//     @Test
//     void inject_staticField_usingFieldSet_successful() throws Exception {
//         // static field is declared in Target
//         Field staticFld = Injector_inject_Test.Target.class.getDeclaredField("staticField");
//         Injector injector = buildInjector(staticFld, null, true, null);
//         injector.inject(target, "staticValue");
//         assertEquals("staticValue", Target.staticField);
//     }
}