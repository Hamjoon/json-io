package com.cedarsoftware.io.reflect;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Objects;
import org.junit.jupiter.api.*;
// import com.cedarsoftware.io.reflect.models.Permission;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Injector_create_2_Test {

    /**
     * Simple class used only for reflection in the tests.
     */
    static class Sample {
        private String value;

        public void setValue(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Simple class with a correct public setter.
     */
    static class TestClass {
        private String value;

        public void setValue(String v) {
            this.value = v;
        }
    }

    /**
     * Same as {@link TestClass} but the setter is private.
     */
    static class TestClassPrivate {
        private String value;

        private void setValue(String v) {
            this.value = v;
        }
    }

    /**
     * Superclass that defines the setter; subclass declares the field.
     */
    static class SuperClass {
        public void setValue(String v) {
            // no‑op
        }
    }

    static class SubClass extends SuperClass {
        private String value;
    }

    /**
     * Class with a primitive field and matching primitive setter.
     */
    static class PrimitiveClass {
        private int count;

        public void setCount(int c) {
            this.count = c;
        }

        public void setCountObject(Integer c) {
            /* not a match for primitive */
        }
    }

    /**
     * Class that overloads the setter with different parameter types.
     */
    static class OverloadClass {
        private Integer value;

        public void setValue(String s) {
            /* irrelevant overload */
        }

        public void setValue(Integer i) {
            /* matching overload */
        }
    }

    /**
     * Class with a static setter – should not be found by findVirtual.
     */
    static class StaticMethodClass {
        private String value;

        public static void setValue(String v) {
            // static – not a virtual instance method
        }
    }

    /**
     * Package‑private class (no explicit public modifier).
     */
    static class packageprivate_TestClassPkg {
        private String value;

        public void setValue(String v) {
            this.value = v;
        }
    }

    /**
     * Class used to trigger a SecurityException via a custom SecurityManager.
     */
    static class SecureClass {
        private String value;

        public void setValue(String v) {
            this.value = v;
        }
    }

    /**
     * Simple SecurityManager that throws {@link SecurityException} when a
     * reflective operation targets a specific class.
     */
    private static class TestSecurityManager extends SecurityManager {
        private final Class<?> blockedClass;

        TestSecurityManager(Class<?> blockedClass) {
            this.blockedClass = blockedClass;
        }

        // The @Override annotation is removed to keep compatibility with
        // all Java versions where the method signatures may have changed.
//         public void checkPermission(Permission perm) {
//             // Allow everything else.
//         }

        // The @Override annotation is removed to keep compatibility with
        // all Java versions where the method signatures may have changed.
        public void checkMemberAccess(Class<?> clazz, int which) {
            if (clazz == blockedClass) {
                throw new SecurityException("Access to " + clazz.getName() + " is blocked by test SecurityManager");
            }
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any custom SecurityManager after a test that installs one.
        if (System.getSecurityManager() instanceof TestSecurityManager) {
            System.setSecurityManager(null);
        }
    }

    private static Stream<Arguments> provideSuccessfulScenarios() throws NoSuchFieldException {
        return Stream.of(
                Arguments.of(SubClass.class.getDeclaredField("value"), "setValue", "uniqueSub", String.class, "setValue"),
                Arguments.of(PrimitiveClass.class.getDeclaredField("count"), "setCount", "uniqueCount", int.class, "setCount"),
                Arguments.of(OverloadClass.class.getDeclaredField("value"), "setValue", "uniqueOverload", Integer.class, "setValue")
        );
    }

    @Test
    void create_WithValidSetter_ReturnsInjector() throws NoSuchFieldException {
        // given
        Field field = Sample.class.getDeclaredField("value");
        String methodName = "setValue";
        String uniqueFieldName = "uniqueValue";

        // when
        Injector injector = Injector.create(field, methodName, uniqueFieldName);

        // then
        assertNotNull(injector);
        assertEquals(methodName, injector.getDisplayName());
        assertEquals(uniqueFieldName, injector.getUniqueFieldName());
        assertEquals("value", injector.getName());
        assertEquals(String.class, injector.getType());
        assertEquals(String.class, injector.getGenericType());
    }

    @Test
    void create_WithNonExistentMethod_ReturnsNull() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("value");
        Injector injector = Injector.create(field, "nonExistingSetter", "uniqueValue");
        assertNull(injector);
    }

    @Test
    void create_WithMethodHavingWrongSignature_ReturnsNull() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("value");
        Injector injector = Injector.create(field, "getValue", "uniqueValue");
        assertNull(injector);
    }

    @ParameterizedTest
    @MethodSource("provideSuccessfulScenarios")
    void create_SuccessfulScenarios(Field field, String methodName, String uniqueName,
                                    Class<?> expectedType, String expectedDisplayName) {
        Injector injector = Injector.create(field, methodName, uniqueName);
        assertNotNull(injector);
        assertEquals(expectedDisplayName, injector.getDisplayName());
        assertEquals(uniqueName, injector.getUniqueFieldName());
        assertEquals(field.getName(), injector.getName());
        assertEquals(expectedType, injector.getType());
        assertEquals(expectedType, injector.getGenericType());
    }

    @Test
    void create_WithWrongSignature_ReturnsNull() throws NoSuchFieldException {
        Field field = TestClass.class.getDeclaredField("value");
        Injector injector = Injector.create(field, "getValue", "unique");
        assertNull(injector);
    }

    @Test
    void create_WithPrivateSetter_ReturnsNull() throws NoSuchFieldException {
        Field field = TestClassPrivate.class.getDeclaredField("value");
        Injector injector = Injector.create(field, "setValue", "unique");
        assertNull(injector);
    }

    @Test
    void create_WithStaticMethod_ReturnsNull() throws NoSuchFieldException {
        Field field = StaticMethodClass.class.getDeclaredField("value");
        Injector injector = Injector.create(field, "setValue", "unique");
        assertNull(injector);
    }

    @Test
    void create_WithWrapperMismatch_ReturnsNull() throws NoSuchFieldException {
        Field field = PrimitiveClass.class.getDeclaredField("count");
        Injector injector = Injector.create(field, "setCountObject", "unique");
        assertNull(injector);
    }

    @Test
    void create_WithPackagePrivateDeclaringClass_ReturnsNull() throws NoSuchFieldException {
        Field field = packageprivate_TestClassPkg.class.getDeclaredField("value");
        Injector injector = Injector.create(field, "setValue", "uniquePkg");
        assertNull(injector);
    }

    @Test
    void create_WithNullMethodName_ThrowsNPE() throws NoSuchFieldException {
        Field field = TestClass.class.getDeclaredField("value");
        assertThrows(NullPointerException.class,
                () -> Injector.create(field, null, "unique"));
    }

    @Test
    void create_WithNullField_ThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> Injector.create(null, "setValue", "unique"));
    }

    @Test
    void create_WithNullUniqueFieldName_ThrowsNPE() throws NoSuchFieldException {
        Field field = TestClass.class.getDeclaredField("value");
        assertThrows(NullPointerException.class,
                () -> Injector.create(field, "setValue", null));
    }

    @Test
    void create_WithSecurityManagerDeniesAccess_ThrowsSecurityException() throws NoSuchFieldException {
        System.setSecurityManager(new TestSecurityManager(SecureClass.class));
        Field field = SecureClass.class.getDeclaredField("value");
        assertThrows(SecurityException.class,
                () -> Injector.create(field, "setValue", "uniqueSecure"));
    }
}