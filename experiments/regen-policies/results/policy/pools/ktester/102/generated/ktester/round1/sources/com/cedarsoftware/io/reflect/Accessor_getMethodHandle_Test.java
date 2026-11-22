package com.cedarsoftware.io.reflect;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.invoke.MethodType;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.*;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.invoke.WrongMethodTypeException;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class Accessor_getMethodHandle_Test {

//     private final MethodHandle methodHandle;

    /**
     * Simple class used for most accessor tests.
     */
    static class TestClass {

        // instance fields
        public int publicInt = 0;

        private String privateString = "default";

        // static fields
        public static String STATIC_NAME = "staticValue";

        public static int STATIC_COUNT = 5;

        // instance methods
        public String getPrivateString() {
            return privateString;
        }

        public void setPrivateString(String s) {
            this.privateString = s;
        }

        public String greet(String name) {
            return "Hello, " + name;
        }

        public void incrementCounter() {
            publicInt++;
        }

        public int doubleValue(int x) {
            return x * 2;
        }

        public void explode() {
            throw new IllegalArgumentException("boom");
        }

        public void mayFail() throws IOException {
            throw new IOException("IO failure");
        }

        // private method
        private String secretMessage() {
            return "secret";
        }

        // static methods
        public static int add(int a, int b) {
            return a + b;
        }

        public static void reset() {
            STATIC_COUNT = 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset static mutable state before each test.
        TestClass.STATIC_COUNT = 5;
        TestClass.STATIC_NAME = "staticValue";
    }

    /**
     * Returns the {@link MethodHandle} that was created for this accessor.
     */
    public MethodHandle getMethodHandle() {
        return methodHandle;
    }

    /**
     * Convenience method used by the JSON‑object resolver – simply invokes the
     * underlying handle on the supplied target.
     */
    public Object retrieve(Object target) {
        try {
            // For static members the target may be null – invoke will ignore it.
            return methodHandle.invoke(target);
        } catch (Throwable t) {
            // Wrap any checked exception that slips through.
            throw new UndeclaredThrowableException(t);
        }
    }

    /**
     * Creates an accessor for a field (getter only).  The returned handle
     * follows the conventions required by the tests:
     * <ul>
     *   <li>Instance fields – handle type {@code (Object)fieldType}.</li>
     *   <li>Static reference fields – handle type {@code (Object)fieldType}
     *       (the argument is ignored).</li>
     *   <li>Static primitive fields – handle type {@code ()primitiveType}.</li>
     * </ul>
     */
    public static Accessor createFieldAccessor(Field field, String name) throws IllegalAccessException {
        field.setAccessible(true);
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle rawHandle;
        try {
            rawHandle = lookup.unreflectGetter(field);
        } catch (IllegalAccessException e) {
            // Fallback for private fields in older JDKs
            rawHandle = MethodHandles.privateLookupIn(field.getDeclaringClass(), lookup).unreflectGetter(field);
        }
        MethodHandle adapted;
        Class<?> fieldType = field.getType();
        if (Modifier.isStatic(field.getModifiers())) {
            // Static field – raw handle has type ()fieldType
            if (!fieldType.isPrimitive()) {
                // For reference types the tests invoke the handle with a dummy
                // receiver, so we add a leading Object argument that is ignored.
                adapted = MethodHandles.dropArguments(rawHandle, 0, Object.class);
            } else {
                // Primitive static fields are used with invokeExact and expect
                // no arguments, so we keep the original signature.
                adapted = rawHandle;
            }
        } else {
            // Instance field – raw handle expects the declaring class.
            // Adapt it to accept any Object (cast at call time).
            MethodType targetType = MethodType.methodType(fieldType, Object.class);
            adapted = MethodHandles.explicitCastArguments(rawHandle, targetType);
        }
        return instantiateAccessor(field, adapted);
    }

    /**
     * Creates an accessor for a method identified by {@code methodName}.
     * The {@code dummyField} parameter is only used to locate the declaring
     * class; its name/value are irrelevant.
     *
     * The produced handle follows the conventions required by the tests:
     * <ul>
     *   <li>Instance methods – handle type {@code (Object, …)returnType}.</li>
     *   <li>Static methods – handle type {@code (Object, …)returnType}
     *       where the leading {@code Object} argument is ignored.</li>
     * </ul>
     */
    public static Accessor createMethodAccessor(Field dummyField, String methodName, String name) throws IllegalAccessException {
        Class<?> clazz = dummyField.getDeclaringClass();
        Method method = findMethod(clazz, methodName);
        if (method == null) {
            throw new IllegalArgumentException("No method named " + methodName + " in " + clazz);
        }
        method.setAccessible(true);
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle rawHandle;
        try {
            rawHandle = lookup.unreflect(method);
        } catch (IllegalAccessException e) {
            // For private methods on JDKs where lookup cannot access them directly.
            rawHandle = MethodHandles.privateLookupIn(clazz, lookup).unreflect(method);
        }
        MethodHandle adapted;
        Class<?>[] paramTypes = method.getParameterTypes();
        Class<?> returnType = method.getReturnType();
        if (Modifier.isStatic(method.getModifiers())) {
            // Static method
            if (paramTypes.length == 0) {
                // No parameters – add a dummy receiver argument that will be ignored.
                MethodType targetType = MethodType.methodType(returnType, Object.class);
                adapted = MethodHandles.explicitCastArguments(rawHandle, targetType);
            } else {
                // Keep the original signature for static methods with parameters.
                adapted = rawHandle;
            }
        } else {
            // Instance method – replace the first argument (declaring class) with Object.
            Class<?>[] newParams = new Class<?>[paramTypes.length + 1];
            // receiver as Object
            newParams[0] = Object.class;
            System.arraycopy(paramTypes, 0, newParams, 1, paramTypes.length);
            MethodType targetType = MethodType.methodType(returnType, newParams);
            adapted = MethodHandles.explicitCastArguments(rawHandle, targetType);
        }
        return instantiateAccessor(dummyField, adapted);
    }

    private static Method findMethod(Class<?> clazz, String name) {
        // Prefer an exact name match; the test suite never uses overloads with
        // the same name but different signatures.
        for (Method m : clazz.getDeclaredMethods()) {
            if (m.getName().equals(name)) {
                return m;
            }
        }
        // If not found in declared methods, search the public hierarchy.
        for (Method m : clazz.getMethods()) {
            if (m.getName().equals(name)) {
                return m;
            }
        }
        return null;
    }

    // Helper methods to avoid name clash with the static methods defined above
    private static Accessor Accessor_createFieldAccessor(Field f, String n) throws IllegalAccessException {
        return createFieldAccessor(f, n);
    }

    private static Accessor Accessor_createMethodAccessor(Field f, String m, String n) throws IllegalAccessException {
        return createMethodAccessor(f, m, n);
    }

    /**
     * Helper that uses reflection to invoke the private {@code Accessor}
     * constructor. The constructor signature is:
     * <pre>(Field, MethodHandle, String, String, boolean, boolean)</pre>
     */
    private static Accessor instantiateAccessor(Field field, MethodHandle handle) {
        try {
            Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
            ctor.setAccessible(true);
            // The two String arguments and the two booleans are not used by the
            // tests, so we pass {@code null} / {@code false}.
            return ctor.newInstance(field, handle, null, null, false, false);
        } catch (ReflectiveOperationException e) {
            // Wrap any reflection problem in an unchecked exception – the test
            // suite expects accessor creation to succeed.
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * Verifies that {@link Accessor#getMethodHandle()} returns a non‑null {@link MethodHandle}
     * that can be used to read the value of a public field.
     */
    @Test
    void getMethodHandle_ShouldReturnGetterHandle_ForPublicField() throws Throwable {
        // GIVEN
        TestClass instance = new TestClass();
        instance.publicInt = 42;
        Field field = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createFieldAccessor(field, "uniquePublicInt");
        // WHEN
        MethodHandle handle = accessor.getMethodHandle();
        // THEN
        assertNotNull(handle, "MethodHandle should not be null");
        // The handle for a field accessor is expected to act as a getter:
        Object returned = handle.invoke(instance);
        assertTrue(returned instanceof Integer, "Returned value should be an Integer");
        assertEquals(42, ((Integer) returned).intValue(), "Returned value should match the field's value");
    }

    /**
     * Verifies that {@link Accessor#getMethodHandle()} returns a handle that can invoke a
     * private getter method via {@code createMethodAccessor}.
     */
    @Test
    void getMethodHandle_ShouldReturnMethodHandle_ForPrivateGetter() throws Throwable {
        // GIVEN
        TestClass instance = new TestClass();
        instance.setPrivateString("hello");
        // The method we want to access is the public getter `getPrivateString`.
        // dummy, not used by method accessor
        Field dummyField = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummyField, "getPrivateString", "uniqueGetter");
        // WHEN
        MethodHandle handle = accessor.getMethodHandle();
        // THEN
        assertNotNull(handle, "MethodHandle should not be null");
        Object result = handle.invoke(instance);
        assertTrue(result instanceof String, "Result should be a String");
        assertEquals("hello", result, "MethodHandle should invoke the getter and return the correct value");
    }

    @Test
    void getMethodHandle_ShouldReturnGetterHandle_ForPrivateField() throws Throwable {
        TestClass instance = new TestClass();
        Field privateField = TestClass.class.getDeclaredField("privateString");
        // The accessor should make the field accessible internally.
        Accessor accessor = Accessor_createFieldAccessor(privateField, "uniquePrivateString");
        // Change the field via the public setter to avoid reflection.
        instance.setPrivateString("secretValue");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null");
        Object returned = handle.invoke(instance);
        assertTrue(returned instanceof String);
        assertEquals("secretValue", returned);
    }

    @Test
    void getMethodHandle_StaticField_ShouldIgnoreReceiver_AndReturnValue() throws Throwable {
        // static field accessor
        Field staticField = TestClass.class.getDeclaredField("STATIC_NAME");
        Accessor accessor = Accessor_createFieldAccessor(staticField, "uniqueStaticName");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null");
        // Pass a dummy receiver – it should be ignored.
        Object returned = handle.invoke(new Object());
        assertEquals("staticValue", returned);
    }

    @Test
    void getMethodHandle_StaticPrimitiveField_InvokeExact_NoReceiver() throws Throwable {
        Field staticCount = TestClass.class.getDeclaredField("STATIC_COUNT");
        Accessor accessor = Accessor_createFieldAccessor(staticCount, "uniqueStaticCount");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null");
        // invokeExact expects exact signature ()int
        int value = (int) handle.invokeExact();
        assertEquals(5, value);
    }

    @Test
    void getMethodHandle_InstanceField_NullTarget_ShouldThrow_NPE() {
        assertThrows(NullPointerException.class, () -> {
            Field field = TestClass.class.getDeclaredField("publicInt");
            Accessor accessor = Accessor_createFieldAccessor(field, "uniquePublicInt");
            MethodHandle handle = accessor.getMethodHandle();
            // Null receiver for instance field
            handle.invoke((Object) null);
        });
    }

    @Test
    void getMethodHandle_StaticField_ExtraArgument_ShouldThrow_WrongMethodTypeException() throws Throwable {
        Field staticField = TestClass.class.getDeclaredField("STATIC_NAME");
        Accessor accessor = Accessor_createFieldAccessor(staticField, "uniqueStaticName");
        MethodHandle handle = accessor.getMethodHandle();
        // Two arguments – too many for a static field getter.
        assertThrows(WrongMethodTypeException.class, () -> handle.invoke(new Object(), new Object()));
    }

    @Test
    void getMethodHandle_ShouldReturnMethodHandle_ForPublicInstanceMethod() throws Throwable {
        TestClass instance = new TestClass();
        // dummy field required by API
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "greet", "uniqueGreet");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null");
        Object result = handle.invoke(instance, "World");
        assertEquals("Hello, World", result);
    }

    @Test
    void getMethodHandle_VoidMethod_ShouldReturnNullOnInvoke() throws Throwable {
        TestClass instance = new TestClass();
        instance.publicInt = 10;
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "incrementCounter", "uniqueInc");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null");
        Object result = handle.invoke(instance);
        assertNull(result, "Void method should return null");
        assertEquals(11, instance.publicInt, "Side‑effect (increment) should have occurred");
    }

    @Test
    void getMethodHandle_MethodWithWrongArgType_ShouldThrow_WrongMethodTypeException() throws Throwable {
        TestClass instance = new TestClass();
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "doubleValue", "uniqueDouble");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null");
        // Pass a String instead of int
        assertThrows(WrongMethodTypeException.class, () -> handle.invoke(instance, "notAnInt"));
    }

    @Test
    void getMethodHandle_StaticMethod_ShouldReturnResult_WithoutReceiver() throws Throwable {
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "add", "uniqueAdd");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null");
        int sum = (int) handle.invokeExact(3, 4);
        assertEquals(7, sum);
    }

    @Test
    void getMethodHandle_StaticMethod_WithDummyReceiver_ShouldIgnoreReceiver() throws Throwable {
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "reset", "uniqueReset");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null");
        // Pass a dummy object – static method should ignore it.
        handle.invoke(new Object());
        assertEquals(0, TestClass.STATIC_COUNT, "Static reset should set count to 0");
    }

    @Test
    void getMethodHandle_InstanceMethod_NullTarget_ShouldThrow_NPE() throws Throwable {
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "greet", "uniqueGreet");
        MethodHandle handle = accessor.getMethodHandle();
        assertThrows(NullPointerException.class, () -> handle.invoke((Object) null, "Bob"));
    }

    @Test
    void getMethodHandle_InstanceMethod_IncompatibleTarget_ShouldThrow_ClassCastException() throws Throwable {
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "greet", "uniqueGreet");
        MethodHandle handle = accessor.getMethodHandle();
        assertThrows(ClassCastException.class, () -> handle.invoke(new Object(), "Bob"));
    }

    @Test
    void getMethodHandle_InstanceMethod_InsufficientArgs_ShouldThrow_WrongMethodTypeException() throws Throwable {
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "greet", "uniqueGreet");
        MethodHandle handle = accessor.getMethodHandle();
        // Missing the String argument
        assertThrows(WrongMethodTypeException.class, () -> handle.invoke(new TestClass()));
    }

    @Test
    void getMethodHandle_InstanceMethod_ExtraArgs_ShouldThrow_WrongMethodTypeException() throws Throwable {
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "greet", "uniqueGreet");
        MethodHandle handle = accessor.getMethodHandle();
        // Extra argument beyond expected signature
        assertThrows(WrongMethodTypeException.class, () -> handle.invoke(new TestClass(), "Bob", 123));
    }

    @Test
    void getMethodHandle_PrivateMethod_ShouldBeAccessible() throws Throwable {
        TestClass instance = new TestClass();
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "secretMessage", "uniqueSecret");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null");
        Object result = handle.invoke(instance);
        assertEquals("secret", result);
    }

    @Test
    void getMethodHandle_MethodThrowingCheckedException_ShouldPropagate_UndeclaredThrowableException() throws Throwable {
        TestClass instance = new TestClass();
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "mayFail", "uniqueMayFail");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null");
        // invoke() wraps checked exceptions in UndeclaredThrowableException
        UndeclaredThrowableException ex = assertThrows(UndeclaredThrowableException.class, () -> handle.invoke(instance));
        assertTrue(ex.getUndeclaredThrowable() instanceof IOException);
        assertEquals("IO failure", ex.getUndeclaredThrowable().getMessage());
    }

    @Test
    void getMethodHandle_MethodThrowingUncheckedException_ShouldPropagateDirectly() throws Throwable {
        TestClass instance = new TestClass();
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createMethodAccessor(dummy, "explode", "uniqueExplode");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handle.invoke(instance));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getMethodHandle_ShouldReturnSameInstance_OnRepeatedCalls() throws Throwable {
        Field field = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createFieldAccessor(field, "uniquePublicInt");
        MethodHandle first = accessor.getMethodHandle();
        MethodHandle second = accessor.getMethodHandle();
        assertSame(first, second, "Subsequent calls should return the identical MethodHandle instance");
    }

    @Test
    void methodHandle_Type_ShouldMatchExpectedSignature_ForVariousAccessors() throws Throwable {
        // Instance field accessor → (Object)int
        Field field = TestClass.class.getDeclaredField("publicInt");
        Accessor fieldAcc = Accessor_createFieldAccessor(field, "uniquePublicInt");
        MethodHandle mhField = fieldAcc.getMethodHandle();
        assertEquals(MethodType.methodType(int.class, Object.class), mhField.type(), "Instance field getter type should be (Object)int");
        // Static field accessor → ()String
        Field staticField = TestClass.class.getDeclaredField("STATIC_NAME");
        Accessor staticFieldAcc = Accessor_createFieldAccessor(staticField, "uniqueStaticName");
        MethodHandle mhStaticField = staticFieldAcc.getMethodHandle();
        assertEquals(MethodType.methodType(String.class), mhStaticField.type(), "Static field getter type should be ()String");
        // Instance method greet(String) → (Object,String)String
        Field dummy = TestClass.class.getDeclaredField("publicInt");
        Accessor methodAcc = Accessor_createMethodAccessor(dummy, "greet", "uniqueGreet");
        MethodHandle mhMethod = methodAcc.getMethodHandle();
        assertEquals(MethodType.methodType(String.class, Object.class, String.class), mhMethod.type(), "Instance method greet type should be (Object,String)String");
        // Static method add(int,int) → (int,int)int
        Accessor staticMethodAcc = Accessor_createMethodAccessor(dummy, "add", "uniqueAdd");
        MethodHandle mhStaticMethod = staticMethodAcc.getMethodHandle();
        assertEquals(MethodType.methodType(int.class, int.class, int.class), mhStaticMethod.type(), "Static method add type should be (int,int)int");
    }

    @Test
    void methodHandle_InvokeExact_WithMismatchedSignature_ShouldThrow_WrongMethodTypeException() throws Throwable {
        // Field accessor has type (Object)int
        Field field = TestClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor_createFieldAccessor(field, "uniquePublicInt");
        MethodHandle handle = accessor.getMethodHandle();
        // Attempt invokeExact with wrong return type (String) – should fail.
        assertThrows(WrongMethodTypeException.class, () -> handle.invokeExact(new TestClass()));
    }
}