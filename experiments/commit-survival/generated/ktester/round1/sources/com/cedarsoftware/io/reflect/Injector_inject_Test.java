import com.cedarsoftware.io.JsonIoException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Injector_inject_Test {

    /**
     * Shared reflective objects created once for the whole test suite.
     */
    private static Field nameField;

    private static MethodHandle nameSetter;

//     private static Injector nameInjector;

    private static Field countField;

    private static MethodHandle countSetter;

//     private static Injector countInjector;

    /**
     * Fresh target instance for each test.
     */
    private Target target;

    private static Field intField;

    private static MethodHandle intSetter;

    // real injector for TestClass.intField
//     private static Injector intInjector;

    private static Field finalIntField;

    // will be used with a mock to throw IllegalArgumentException
    private static MethodHandle finalIntSetter;

    private TestClass testClass;

    class Unconvertible {
    }

    /* -------------------------------------------------------------
    Simple POJOs used as injection targets.
    ------------------------------------------------------------- */
    static class Target {

        // reference type
        public String name;

        // primitive type
        public int count;
    }

    /**
     * A class with a primitive field used for conversion‑failure tests.
     */
    static class TestClass {

        public int intField;

        public String strField;

        // used to provoke IllegalArgumentException when trying to set a final field
        public final int finalInt = 0;
    }

    /* -------------------------------------------------------------
    Lifecycle methods – initialise reflective handles once,
    create a new target before each test and clean‑up afterwards.
    -------------------------------------------------------------
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // ----- String field "name" -------------------------------------------------
        nameField = Target.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameSetter = MethodHandles.lookup().unreflectSetter(nameField);
        nameInjector = createInjector(nameField, nameSetter, "uniqueName", "Target.name");
        // ----- Primitive int field "count" -----------------------------------------
        countField = Target.class.getDeclaredField("count");
        countField.setAccessible(true);
        countSetter = MethodHandles.lookup().unreflectSetter(countField);
        countInjector = createInjector(countField, countSetter, "uniqueCount", "Target.count");
        // ----- int field in TestClass ------------------------------------------------
        intField = TestClass.class.getDeclaredField("intField");
        intField.setAccessible(true);
        intSetter = MethodHandles.lookup().unreflectSetter(intField);
        intInjector = createInjector(intField, intSetter, "uniqueInt", "TestClass.intField");
        // ----- final int field (used only for mocking) ------------------------------
        finalIntField = TestClass.class.getDeclaredField("finalInt");
        finalIntField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // a clean target for every test
        target = new Target();
        testClass = new TestClass();
    }

    /* -------------------------------------------------------------
    Helper – creates an Injector instance via the (package‑private) constructor.
    -------------------------------------------------------------
     */
//     private static Injector createInjector(Field field, MethodHandle mh, String uniqueName, String displayName) throws Exception {
//         Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class);
//         ctor.setAccessible(true);
//         return ctor.newInstance(field, mh, uniqueName, displayName);
//     }

    @Test
    void inject_NullObject_throwsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> Injector_inject_Test.nameInjector.inject(null, "anyValue"));
        assertTrue(ex.getMessage().contains("Attempting to set field"));
        assertTrue(ex.getMessage().contains("on null object"));
    }

    @Test
    void inject_MatchingType_SetsFieldDirectly() {
        // value type matches the field type (String -> String)
        nameInjector.inject(target, "hello");
        assertEquals("hello", target.name);
    }

    @Test
    void inject_TypeMismatch_UsesConverterAndSetsField() {
        // Pass an Integer where a String is expected – this will cause a
        // ClassCastException inside the MethodHandle, triggering the conversion path.
        Integer source = 12345;
        nameInjector.inject(target, source);
        // Converter.convert(Integer, String.class) yields the string representation.
        assertEquals(source.toString(), target.name);
    }

    @Test
    void inject_PrimitiveField_NullValue_ConvertsAndSets() {
        // For a primitive field, a null value is converted to the default primitive
        // (int -> 0) by the Converter. The Injector first tries the direct invoke,
        // which throws a ClassCastException, then falls back to conversion.
        // null for a String field – should become null
        nameInjector.inject(target, null);
        assertNull(target.name);
        // Now test primitive int field with null – should become 0 after conversion.
        countInjector.inject(target, null);
        assertEquals(0, target.count);
    }

    @Test
    void inject_ConversionFails_ThrowsJsonIoExceptionWithCause() {
        // Create a field of type Integer and try to inject a value that cannot be
        // converted (e.g., an object of an unsupported type). We'll use a custom
        // class that Converter cannot handle.
        Unconvertible bad = new Unconvertible();
        JsonIoException ex = assertThrows(JsonIoException.class, () -> Injector_inject_Test.nameInjector.inject(target, bad));
        // The cause should be the original ClassCastException.
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof ClassCastException);
    }

    @Test
    void inject_PrimitiveMatching_SetsFieldDirectly() {
        // Integer value matches the primitive int field (auto‑unboxing works).
        intInjector.inject(testClass, 42);
        assertEquals(42, testClass.intField);
    }

//     @Test
//     void inject_ClassCastExceptionWithLinkedHashMapMessage_throwsJsonIoException() throws Exception {
//         // Mock a MethodHandle that always throws the required ClassCastException.
//         MethodHandle mockHandle = mock(MethodHandle.class);
//         ClassCastException cce = new ClassCastException("cannot cast java.util.LinkedHashMap to java.lang.Integer");
//         when(mockHandle.invoke(any(), any())).thenThrow(cce);
//         Injector injector = createInjector(intField, mockHandle, "uniqueIntMap", "TestClass.intField");
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(testClass, new LinkedHashMap<>()));
//         // The cause must be the original ClassCastException.
//         assertSame(cce, ex.getCause());
//         // Message must contain the standard prefix.
//         assertTrue(ex.getMessage().contains("Unable to set field: intField using TestClass.intField."));
//     }

//     @Test
//     void inject_ClassCastExceptionWithoutLinkedHashMap_ConversionFails_throwsJsonIoException() throws Exception {
//         // First invoke throws a ClassCastException (no LinkedHashMap hint).
//         // Second invoke (after conversion) throws IllegalArgumentException.
//         MethodHandle mockHandle = mock(MethodHandle.class);
//         ClassCastException firstCce = new ClassCastException("cannot cast java.lang.String to int");
//         IllegalArgumentException secondExc = new IllegalArgumentException("conversion failed");
//         // Configure sequential throws.
//         when(mockHandle.invoke(any(), any())).thenThrow(firstCce).thenThrow(secondExc);
//         Injector injector = createInjector(intField, mockHandle, "uniqueInt", "TestClass.intField");
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(testClass, "notANumber"));
//         // The message must contain the “Getting a ClassCastException.” suffix.
//         assertTrue(ex.getMessage().contains("Getting a ClassCastException."));
//         // The cause should be the original ClassCastException, not the second exception.
//         assertSame(firstCce, ex.getCause());
//     }

//     @Test
//     void inject_NonClassCastException_ThrowableWrappedInJsonIoException() throws Exception {
//         // Mock a MethodHandle that throws IllegalStateException (not a ClassCastException).
//         MethodHandle mockHandle = mock(MethodHandle.class);
//         IllegalStateException illegalState = new IllegalStateException("field is final");
//         when(mockHandle.invoke(any(), any())).thenThrow(illegalState);
//         Injector injector = createInjector(finalIntField, mockHandle, "uniqueFinalInt", "TestClass.finalInt");
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(testClass, 99));
//         // The cause must be the original IllegalStateException.
//         assertSame(illegalState, ex.getCause());
//         assertTrue(ex.getMessage().contains("Unable to set field: finalInt using TestClass.finalInt"));
//     }

//     @Test
//     void inject_JsonIoExceptionFromMethodHandle_isPropagatedUnchanged() throws Exception {
//         // Mock a MethodHandle that throws a JsonIoException directly.
//         MethodHandle mockHandle = mock(MethodHandle.class);
//         JsonIoException original = new JsonIoException("field validation failed");
//         when(mockHandle.invoke(any(), any())).thenThrow(original);
//         Injector injector = createInjector(nameField, mockHandle, "uniqueName", "Target.name");
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> injector.inject(target, "value"));
//         // The same instance should be re‑thrown (no extra wrapping).
//         assertSame(original, ex);
//     }
}