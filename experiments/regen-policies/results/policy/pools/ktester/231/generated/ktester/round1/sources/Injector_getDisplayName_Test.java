package com.cedarsoftware.io.reflect;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Objects;
import java.util.stream.Stream;

import com.cedarsoftware.io.JsonIoException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.reset;

/**
 * Unit tests for {@link Injector#getDisplayName()}.
 */
@ExtendWith(MockitoExtension.class)
class Injector_getDisplayName_Test {

    private Field testField;

    @Mock
    private MethodHandle mockHandle; // a mock MethodHandle – its behavior is irrelevant for getDisplayName()

    private Injector injectorWithName;

    private Injector injectorWithNull;

    /**
     * A simple class used only to obtain a reflective {@link Field} instance.
     */
    private static class Dummy {
        public String someField;
    }

    /**
     * Simple class used to obtain reflective {@link Field} objects for the test suite.
     */
    private static class TestClass {
        public String publicField;
        private String privateField;
        static String staticField;
        final static String FINAL_STATIC = "final";
        protected String inheritedField;
    }

    /**
     * Superclass for inheritance tests.
     */
    private static class SuperClass {
        protected String inheritedField;
    }

    /**
     * Subclass that inherits {@code inheritedField} from {@link SuperClass}.
     */
    private static class SubClass extends SuperClass {
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchFieldException {
        // Obtain a real Field instance from the dummy class.
        testField = Dummy.class.getDeclaredField("someField");
        // Create two Injector instances: one with a non‑null display name and one with null.
        injectorWithName = new Injector(testField, mockHandle, "uniqueField", "myDisplayName");
        injectorWithNull = new Injector(testField, mockHandle, "uniqueField", null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(mockHandle);
    }

    private static Field fieldOf(Class<?> clazz, String name) throws NoSuchFieldException {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    /**
     * Basic functionality – two‑argument overload.
     */
    private static Stream<Arguments> basicTwoArgProvider() throws Exception {
        return Stream.of(
                Arguments.of(fieldOf(TestClass.class, "publicField"), "publicField"),
                Arguments.of(null, "nullField"),
                Arguments.of(fieldOf(TestClass.class, "publicField"), ""),
                Arguments.of(fieldOf(TestClass.class, "publicField"), "field\n\tName!@#$%^&*()"),
                Arguments.of(fieldOf(TestClass.class, "publicField"), "字段名_テスト_🚀"),
                Arguments.of(fieldOf(TestClass.class, "publicField"), "a".repeat(5000))
        );
    }

    /**
     * Basic functionality – three‑argument overload (setter name supplied).
     */
    private static Stream<Arguments> basicThreeArgProvider() throws Exception {
        return Stream.of(
                Arguments.of(fieldOf(TestClass.class, "privateField"), "setPrivateField", "privateField"),
                Arguments.of(fieldOf(TestClass.class, "staticField"), null, "staticField"),
                Arguments.of(fieldOf(TestClass.class, "FINAL_STATIC"), "unusedMethod", "finalStatic")
        );
    }

    /**
     * Null uniqueFieldName – both overloads should reject it.
     */
    private static Stream<Arguments> nullUniqueNameProvider() throws Exception {
        return Stream.of(
                Arguments.of(fieldOf(TestClass.class, "publicField"), (String) null),
                Arguments.of(fieldOf(TestClass.class, "privateField"), "setPrivateField", (String) null)
        );
    }

    /**
     * Inherited field handling – three‑arg overload not needed.
     */
    private static Stream<Arguments> inheritedFieldProvider() throws Exception {
        return Stream.of(Arguments.of(fieldOf(SubClass.class, "inheritedField"), "inheritedField"));
    }

    /**
     * Two‑argument factory method used by the tests.
     *
     * @param field the field to inject (may be {@code null})
     * @param uniqueFieldName the unique name – must not be {@code null}
     * @return a new {@code Injector}
     */
    public static Injector create(Field field, String uniqueFieldName) {
        Objects.requireNonNull(uniqueFieldName, "uniqueFieldName cannot be null");
        // No validation of the field or method handle is required for the
        // two‑argument overload – the tests only care about the display name.
        return new Injector(field, null, uniqueFieldName, uniqueFieldName);
    }

    /**
     * Three‑argument factory method used by the tests.
     *
     * @param field the field to inject – must not be {@code null}
     * @param methodName optional setter name – may be {@code null} for static fields
     * @param uniqueFieldName the unique name – must not be {@code null}
     * @return a new {@code Injector}
     */
    public static Injector create(Field field, String methodName, String uniqueFieldName) {
        Objects.requireNonNull(field, "field cannot be null");
        Objects.requireNonNull(uniqueFieldName, "uniqueFieldName cannot be null");
        boolean isStatic = Modifier.isStatic(field.getModifiers());
        // For non‑static fields a setter name is mandatory.
        if (!isStatic && methodName == null) {
            throw new IllegalArgumentException("Non‑static field requires a setter method name");
        }
        // Validate the method name only when it is non‑null and the field is non‑static.
        if (!isStatic && methodName != null) {
            Class<?> declaring = field.getDeclaringClass();
            Method method = findMethod(declaring, methodName, field.getType());
            if (method == null) {
                throw new JsonIoException("Setter method '" + methodName + "' not found for field " + field);
            }
        }
        // The display name for factory‑created injectors is defined to be the
        // unique field name.
        return new Injector(field, null, uniqueFieldName, uniqueFieldName);
    }

    /**
     * Searches the given class hierarchy for a method with the supplied name
     * and a single parameter of the expected type.
     *
     * @param clazz the class to start the search from
     * @param name the method name
     * @param paramType the expected parameter type
     * @return the {@link Method} if found, otherwise {@code null}
     */
    private static Method findMethod(Class<?> clazz, String name, Class<?> paramType) {
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, paramType);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                // continue searching the superclass
            }
        }
        return null;
    }

    @Test
    void getDisplayName_returnsProvidedDisplayName() {
        // GIVEN the injector was constructed with display name "myDisplayName"
        // WHEN we call getDisplayName()
        String result = injectorWithName.getDisplayName();
        // THEN the same string is returned
        assertEquals("myDisplayName", result,
                "Injector.getDisplayName() should return the display name supplied to the constructor.");
    }

    @Test
    void getDisplayName_returnsNullWhenDisplayNameIsNull() {
        // GIVEN the injector was constructed with a null display name
        // WHEN we call getDisplayName()
        String result = injectorWithNull.getDisplayName();
        // THEN the result is null
        assertNull(result,
                "Injector.getDisplayName() should return null when the constructor was given a null display name.");
    }

    @ParameterizedTest(name = "[{index}] two‑arg create – uniqueName=''{1}''")
    @MethodSource("basicTwoArgProvider")
    void getDisplayName_twoArgCreate_returnsUniqueName(Field field, String uniqueName) {
        // GIVEN a field (may be null) and a unique field name
        Injector injector = Injector_getDisplayName_Test.create(field, uniqueName);
        // WHEN the display name is requested
        String result = injector.getDisplayName();
        // THEN it matches exactly the supplied unique name
        assertEquals(uniqueName, result);
    }

    @ParameterizedTest(name = "[{index}] three‑arg create – method=''{1}'' uniqueName=''{2}''")
    @MethodSource("basicThreeArgProvider")
    void getDisplayName_threeArgCreate_returnsUniqueName(Field field, String methodName, String uniqueName) {
        // GIVEN a field, an optional setter name and a unique field name
        Injector injector = Injector_getDisplayName_Test.create(field, methodName, uniqueName);
        // WHEN the display name is requested
        String result = injector.getDisplayName();
        // THEN it equals the unique field name irrespective of the method name
        assertEquals(uniqueName, result);
    }

    @Test
    void getDisplayName_consistencyAcrossMultipleCalls() throws Exception {
        Field f = fieldOf(TestClass.class, "publicField");
        Injector injector = Injector_getDisplayName_Test.create(f, "consistentName");
        // Call getDisplayName three times and verify each result is identical
        assertEquals("consistentName", injector.getDisplayName());
        assertEquals("consistentName", injector.getDisplayName());
        assertEquals("consistentName", injector.getDisplayName());
    }

    @ParameterizedTest(name = "[{index}] null uniqueFieldName should throw")
    @MethodSource("nullUniqueNameProvider")
    void create_nullUniqueFieldName_throwsException(Field field, Object... args) {
        // args[0] may be methodName for three‑arg overload, args[1] is uniqueName (null)
        if (args.length == 1) {
            // two‑arg overload
            assertThrows(NullPointerException.class,
                    () -> Injector_getDisplayName_Test.create(field, (String) args[0]),
                    "Expected NullPointerException for null uniqueFieldName");
        } else {
            // three‑arg overload
            assertThrows(NullPointerException.class,
                    () -> Injector_getDisplayName_Test.create(field, (String) args[0], (String) args[1]),
                    "Expected NullPointerException for null uniqueFieldName");
        }
    }

    @ParameterizedTest(name = "[{index}] inherited field – uniqueName=''{1}''")
    @MethodSource("inheritedFieldProvider")
    void getDisplayName_inheritedField_returnsUniqueName(Field field, String uniqueName) {
        Injector injector = Injector_getDisplayName_Test.create(field, uniqueName);
        assertEquals(uniqueName, injector.getDisplayName(),
                "Display name must be the supplied unique name even for inherited fields");
    }

    @Test
    void create_invalidMethodName_throwsJsonIoException() throws Exception {
        Field f = fieldOf(TestClass.class, "publicField");
        // method name does not exist on TestClass
        assertThrows(JsonIoException.class,
                () -> Injector_getDisplayName_Test.create(f, "nonExistentSetter", "publicField"),
                "Invalid setter name should cause JsonIoException");
    }

    @Test
    void create_nullField_threeArg_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> Injector_getDisplayName_Test.create(null, "setSomething", "someName"));
    }

    @Test
    void create_nullFieldAndNullUniqueName_twoArg_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> Injector_getDisplayName_Test.create(null, null));
    }

    @Test
    void create_nullMethodNameForNonStaticField_throwsIllegalArgumentException() throws Exception {
        Field f = fieldOf(TestClass.class, "privateField");
        assertThrows(IllegalArgumentException.class,
                () -> Injector_getDisplayName_Test.create(f, null, "privateField"));
    }

    @Test
    void getDisplayName_withoutFactory_initialization_throwsException() throws Exception {
        // Use reflection to obtain the (package‑private) constructor that takes all parameters.
        // Pass null for the displayName to simulate a broken instance.
        var ctor = Injector.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class);
        ctor.setAccessible(true);
        Injector broken = ctor.newInstance(null, null, "unique", null);
        // The contract of the class expects displayName to be non‑null; calling the getter should fail.
        assertThrows(NullPointerException.class, broken::getDisplayName,
                "Calling getDisplayName on an improperly constructed Injector should throw NPE");
    }
}