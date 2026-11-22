package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Injector_create_2_Test {

    /**
     * Simple class used only for reflection in the tests.
     */
    static class Sample {

        private String value;

        // correct setter – returns void and takes a single argument of the field type
        public void setValue(String v) {
            this.value = v;
        }

        // a method with a different signature (won’t be found by Injector.create)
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
        public void checkPermission(Permission perm) {
            // Allow everything else.
        }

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
        return Stream.of(// field declared in subclass, setter in superclass
        Arguments.of(SubClass.class.getDeclaredField("value"), "setValue", "uniqueSub", String.class, "setValue"), // primitive int field with exact primitive setter
        Arguments.of(PrimitiveClass.class.getDeclaredField("count"), "setCount", "uniqueCount", int.class, "setCount"), // overload – Integer field matches Integer overload
        Arguments.of(OverloadClass.class.getDeclaredField("value"), "setValue", "uniqueOverload", Integer.class, "setValue"));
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
        assertNotNull(injector, "Injector should be created when a matching setter exists");
        assertEquals(methodName, injector.getDisplayName(), "Display name should be the method name supplied to create()");
        assertEquals(uniqueFieldName, injector.getUniqueFieldName(), "Unique field name should be stored unchanged");
        assertEquals("value", injector.getName(), "Injector name should correspond to the underlying field name");
        assertEquals(String.class, injector.getType(), "Injector type should match the field's type");
        assertEquals(String.class, injector.getGenericType(), "Generic type should also be the field's type for non‑parameterized fields");
    }

    @Test
    void create_WithNonExistentMethod_ReturnsNull() throws NoSuchFieldException {
        // given
        Field field = Sample.class.getDeclaredField("value");
        String methodName = "nonExistingSetter";
        String uniqueFieldName = "uniqueValue";
        // when
        Injector injector = Injector.create(field, methodName, uniqueFieldName);
        // then
        assertNull(injector, "Injector should be null when the specified method cannot be found");
    }

    @Test
    void create_WithMethodHavingWrongSignature_ReturnsNull() throws NoSuchFieldException {
        // given
        // The Sample class has a method getValue() that returns String, not void.
        Field field = Sample.class.getDeclaredField("value");
        // wrong signature for a setter
        String methodName = "getValue";
        String uniqueFieldName = "uniqueValue";
        // when
        Injector injector = Injector.create(field, methodName, uniqueFieldName);
        // then
        assertNull(injector, "Injector should be null when the method exists but does not match the required signature");
    }

    @ParameterizedTest
    @MethodSource("provideSuccessfulScenarios")
    void create_SuccessfulScenarios(Field field, String methodName, String uniqueName, Class<?> expectedType, String expectedDisplayName) {
        Injector injector = Injector.create(field, methodName, uniqueName);
        assertNotNull(injector, "Injector should be created for a matching method");
        assertEquals(expectedDisplayName, injector.getDisplayName());
        assertEquals(uniqueName, injector.getUniqueFieldName());
        assertEquals(field.getName(), injector.getName());
        assertEquals(expectedType, injector.getType());
        assertEquals(expectedType, injector.getGenericType());
    }

    @Test
    void create_WithWrongSignature_ReturnsNull() throws NoSuchFieldException {
        // getValue returns String, not void – not a setter.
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
        // int field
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
        assertThrows(NullPointerException.class, () -> Injector.create(field, null, "unique"));
    }

    @Test
    void create_WithNullField_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Injector.create(null, "setValue", "unique"));
    }

    @Test
    void create_WithNullUniqueFieldName_ThrowsNPE() throws NoSuchFieldException {
        Field field = TestClass.class.getDeclaredField("value");
        // The constructor of Injector expects a non‑null unique name; the
        // create method does not guard against it, so a NPE propagates.
        assertThrows(NullPointerException.class, () -> Injector.create(field, "setValue", null));
    }

    @Test
    void create_WithSecurityManagerDeniesAccess_ThrowsSecurityException() throws NoSuchFieldException {
        // Install a SecurityManager that denies reflective access to SecureClass.
        System.setSecurityManager(new TestSecurityManager(SecureClass.class));
        Field field = SecureClass.class.getDeclaredField("value");
        // The call to MethodHandles.publicLookup().findVirtual triggers a
        // SecurityException which is not caught inside Injector.create.
        assertThrows(SecurityException.class, () -> Injector.create(field, "setValue", "uniqueSecure"));
    }
}
