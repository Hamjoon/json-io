package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.lang.invoke.*;
import java.util.stream.Stream;

class Accessor_retrieve_Test {

    private Constructor<Accessor> accessorCtor;

    /* -------------------------------------------------------------
     *  Simple POJOs used in the tests
     * ------------------------------------------------------------- */
    static class SampleField {

        public String publicValue = "fieldValue";

        private String privateValue = "secret";
    }

    static class SampleMethod {

        public String echo(String s) {
            return "echo:" + s;
        }

        public String explode() {
            throw new IllegalStateException("boom");
        }
    }

    static class SampleClass {

        public String value;

        private String privateValue;

        public static int STATIC_VALUE = 42;

        public int primitiveInt;

        public SampleClass(String value) {
            this.value = value;
            this.privateValue = value;
        }

        public String getValue() {
            return value;
        }

        private String privateGet() {
            return privateValue;
        }

        public static String getStaticValue() {
            return "static";
        }

        public String explode() {
            throw new IllegalStateException("boom");
        }

        public String throwsChecked() throws IOException {
            throw new IOException("checked");
        }
    }

    static class AnotherClass {

        public int dummy;
    }

    /* -------------------------------------------------------------
     *  Parameter holder for the @MethodSource tests
     * ------------------------------------------------------------- */
    private static class TestCase {

        final String description;

        final Object targetObject;

        final Object expected;

        TestCase(String description, Object targetObject, Object expected) {
            this.description = description;
            this.targetObject = targetObject;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Access the private Accessor constructor once per test.
        accessorCtor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
        accessorCtor.setAccessible(true);
    }

    /**
     * Supplies test cases for field accessor – normal operation.
     */
    static Stream<TestCase> fieldAccessorNormalProvider() {
        return Stream.of(new TestCase("public field `value`", new SampleClass("hello"), "hello"));
    }

    static Stream<TestCase> fieldAccessorExceptionProvider() {
        return Stream.of(new TestCase("private field without accessible -> IllegalAccessException", new SampleClass(null), null));
    }

    static Stream<TestCase> methodAccessorNormalProvider() {
        return Stream.of(new TestCase("instance getter `getValue()`", new SampleClass("world"), "world"));
    }

    static Stream<TestCase> methodAccessorExceptionProvider() {
        return Stream.of(new TestCase("method `explode()` throws RuntimeException", new SampleClass("boom"), null));
    }

    static Stream<TestCase> staticFieldProvider() {
        return Stream.of(new TestCase("public static int field `STATIC_VALUE`", null, 42));
    }

    static Stream<TestCase> primitiveFieldProvider() {
        return Stream.of(new TestCase("public primitive int field `primitiveInt`", new SampleClass("x"), 7));
    }

    static Stream<TestCase> staticMethodProvider() {
        return Stream.of(new TestCase("public static method `getStaticValue()`", null, "static"));
    }

    static Stream<TestCase> nullTargetProvider() {
        return Stream.of(new TestCase("non‑static field with null target", null, null));
    }

    static Stream<TestCase> privateAccessibleFieldProvider() {
        return Stream.of(new TestCase("private field `privateValue` after setAccessible(true)", new SampleClass("secret"), "secret"));
    }

    static Stream<TestCase> illegalArgumentProvider() {
        return Stream.of(new TestCase("wrong target type for field accessor", new AnotherClass(), null));
    }

    static Stream<TestCase> illegalAccessMethodProvider() {
        return Stream.of(new TestCase("private method without accessible – simulated via throwing handle", new SampleClass("secret"), null));
    }

    static Stream<TestCase> wrongMethodTypeProvider() {
        return Stream.of(new TestCase("static method invoked with non‑null target – WrongMethodTypeException", new SampleClass("unused"), null));
    }

    static Stream<TestCase> nullTargetMethodProvider() {
        return Stream.of(new TestCase("instance method with null target – NullPointerException inside invoke", null, null));
    }

    static Stream<TestCase> checkedExceptionProvider() {
        return Stream.of(new TestCase("method throws checked IOException", new SampleClass("io"), null));
    }

    /**
     * Creates an {@link Accessor} that reads a field.
     *
     * @param field      the field to read
     * @param uniqueName a unique identifier (used only for debugging)
     * @param isPublic   true if the field is public
     */
    private Accessor createFieldAccessor(Field field, String uniqueName, boolean isPublic) throws Exception {
        // isMethod = false because this accessor works with a field.
        return accessorCtor.newInstance(field, null, uniqueName, field.getName(), isPublic, false);
    }

    /**
     * Creates an {@link Accessor} that invokes a method.
     *
     * @param dummyField a dummy field (the Accessor API requires a Field instance;
     *                   it is ignored for method accessors and may be {@code null})
     * @param mh         the method handle to invoke
     * @param uniqueName a unique identifier (used only for debugging)
     * @param methodName the name of the method (for debugging)
     * @param isPublic   true if the method is public
     */
    private Accessor createMethodAccessor(Field dummyField, MethodHandle mh, String uniqueName, String methodName, boolean isPublic) throws Exception {
        // isMethod = true because this accessor works with a method.
        return accessorCtor.newInstance(dummyField, mh, uniqueName, methodName, isPublic, true);
    }

    /* -------------------------------------------------------------
     *  Individual (non‑parameterized) tests
     * ------------------------------------------------------------- */
    @Test
    void retrieve_usesFieldWhenMethodHandleIsNull() throws Exception {
        SampleField obj = new SampleField();
        Field publicField = SampleField.class.getField("publicValue");
        Accessor accessor = createFieldAccessor(publicField, "publicValue", true);
        Object result = accessor.retrieve(obj);
        assertEquals("fieldValue", result);
    }

    @Test
    void retrieve_returnsNullWhenFieldAccessThrows() throws Exception {
        SampleField obj = new SampleField();
        Field privateField = SampleField.class.getDeclaredField("privateValue");
        Accessor accessor = createFieldAccessor(privateField, "privateValue", false);
        Object result = accessor.retrieve(obj);
        assertNull(result);
    }

    @Test
    void retrieve_usesMethodHandleWhenPresent() throws Exception {
        SampleMethod obj = new SampleMethod();
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findVirtual(SampleMethod.class, "echo", MethodType.methodType(String.class, String.class));
        // Adapt the handle to a single‑argument handle that supplies a constant argument.
        MethodHandle adapted = MethodHandles.insertArguments(mh, 1, "hello");
        Accessor accessor = createMethodAccessor(null, adapted, "echoMethod", "echo", true);
        Object result = accessor.retrieve(obj);
        assertEquals("echo:hello", result);
    }

    @Test
    void retrieve_returnsNullWhenMethodHandleThrows() throws Exception {
        SampleMethod obj = new SampleMethod();
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findVirtual(SampleMethod.class, "explode", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "explodeMethod", "explode", true);
        Object result = accessor.retrieve(obj);
        assertNull(result);
    }

    @Test
    void retrieve_returnsNullWhenFieldAccessThrows_dueToIllegalAccess() throws Exception {
        SampleClass obj = new SampleClass("secret");
        Field privateField = SampleClass.class.getDeclaredField("privateValue");
        Accessor accessor = createFieldAccessor(privateField, "privateValue", false);
        assertNull(accessor.retrieve(obj));
    }

    @Test
    void retrieve_returnsNullWhenFieldAccessThrows_dueToIllegalArgument() throws Exception {
        Field publicField = SampleClass.class.getField("value");
        Accessor accessor = createFieldAccessor(publicField, "value", true);
        AnotherClass wrongTarget = new AnotherClass();
        assertNull(accessor.retrieve(wrongTarget));
    }

    @Test
    void retrieve_returnsNullWhenFieldAccessThrows_dueToNullTargetOnInstanceField() throws Exception {
        Field publicField = SampleClass.class.getField("value");
        Accessor accessor = createFieldAccessor(publicField, "value", true);
        assertNull(accessor.retrieve(null));
    }

    @Test
    void retrieve_usesStaticField() throws Exception {
        Field staticField = SampleClass.class.getField("STATIC_VALUE");
        Accessor accessor = createFieldAccessor(staticField, "STATIC_VALUE", true);
        assertEquals(42, accessor.retrieve(null));
    }

    @Test
    void retrieve_primitiveFieldIsBoxed() throws Exception {
        SampleClass obj = new SampleClass("x");
        obj.primitiveInt = 7;
        Field primField = SampleClass.class.getField("primitiveInt");
        Accessor accessor = createFieldAccessor(primField, "primitiveInt", true);
        assertEquals(7, accessor.retrieve(obj));
    }

    @Test
    void retrieve_privateFieldAfterSetAccessible() throws Exception {
        SampleClass obj = new SampleClass("secret");
        Field privateField = SampleClass.class.getDeclaredField("privateValue");
        privateField.setAccessible(true);
        Accessor accessor = createFieldAccessor(privateField, "privateValue", false);
        assertEquals("secret", accessor.retrieve(obj));
    }

    @Test
    void retrieve_usesMethodHandleWhenPresent_instanceMethod() throws Exception {
        SampleClass obj = new SampleClass("world");
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findVirtual(SampleClass.class, "getValue", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "getValueMethod", "getValue", true);
        assertEquals("world", accessor.retrieve(obj));
    }

    @Test
    void retrieve_returnsNullWhenMethodHandleThrows_runtimeException() throws Exception {
        SampleClass obj = new SampleClass("boom");
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findVirtual(SampleClass.class, "explode", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "explodeMethod", "explode", true);
        assertNull(accessor.retrieve(obj));
    }

    @Test
    void retrieve_returnsNullWhenMethodHandleThrows_checkedException() throws Exception {
        SampleClass obj = new SampleClass("io");
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findVirtual(SampleClass.class, "throwsChecked", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "checkedMethod", "throwsChecked", true);
        assertNull(accessor.retrieve(obj));
    }

    @Test
    void retrieve_staticMethodInvocation() throws Exception {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findStatic(SampleClass.class, "getStaticValue", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "staticMethod", "getStaticValue", true);
        assertEquals("static", accessor.retrieve(null));
    }

    @Test
    void retrieve_staticMethodWithWrongTarget_returnsNull() throws Exception {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findStatic(SampleClass.class, "getStaticValue", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "staticMethodWrongTarget", "getStaticValue", true);
        SampleClass obj = new SampleClass("unused");
        assertNull(accessor.retrieve(obj));
    }

    @Test
    void retrieve_privateMethodWithoutAccessible_returnsNull() throws Exception {
        MethodHandle throwingHandle = MethodHandles.throwException(String.class, IllegalAccessException.class).bindTo(new IllegalAccessException("not accessible"));
        Accessor accessor = createMethodAccessor(null, throwingHandle, "privateMethod", "privateGet", false);
        SampleClass obj = new SampleClass("secret");
        assertNull(accessor.retrieve(obj));
    }

    @Test
    void retrieve_methodHandleThrows_NullTargetForInstanceMethod() throws Exception {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findVirtual(SampleClass.class, "getValue", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "instanceMethod", "getValue", true);
        assertNull(accessor.retrieve(null));
    }

    /* -------------------------------------------------------------
     *  Parameterized tests – reuse the same helpers
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("fieldAccessorNormalProvider")
    void retrieve_fieldAccessor_normalOperation(TestCase tc) throws Exception {
        SampleClass obj = (SampleClass) tc.targetObject;
        Field f = SampleClass.class.getField("value");
        Accessor accessor = createFieldAccessor(f, "value", true);
        assertEquals(tc.expected, accessor.retrieve(obj));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("fieldAccessorExceptionProvider")
    void retrieve_fieldAccessor_exceptionHandling(TestCase tc) throws Exception {
        SampleClass obj = (SampleClass) tc.targetObject;
        Field f = SampleClass.class.getDeclaredField("privateValue");
        Accessor accessor = createFieldAccessor(f, "privateValue", false);
        assertNull(accessor.retrieve(obj));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("methodAccessorNormalProvider")
    void retrieve_methodAccessor_normalOperation(TestCase tc) throws Exception {
        SampleClass obj = (SampleClass) tc.targetObject;
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findVirtual(SampleClass.class, "getValue", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "getValueMethod", "getValue", true);
        assertEquals(tc.expected, accessor.retrieve(obj));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("methodAccessorExceptionProvider")
    void retrieve_methodAccessor_exceptionHandling(TestCase tc) throws Exception {
        SampleClass obj = (SampleClass) tc.targetObject;
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findVirtual(SampleClass.class, "explode", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "explodeMethod", "explode", true);
        assertNull(accessor.retrieve(obj));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("staticFieldProvider")
    void retrieve_staticField(TestCase tc) throws Exception {
        Field f = SampleClass.class.getField("STATIC_VALUE");
        Accessor accessor = createFieldAccessor(f, "STATIC_VALUE", true);
        assertEquals(tc.expected, accessor.retrieve(null));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("primitiveFieldProvider")
    void retrieve_primitiveField(TestCase tc) throws Exception {
        SampleClass obj = (SampleClass) tc.targetObject;
        obj.primitiveInt = 7;
        Field f = SampleClass.class.getField("primitiveInt");
        Accessor accessor = createFieldAccessor(f, "primitiveInt", true);
        assertEquals(tc.expected, accessor.retrieve(obj));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("staticMethodProvider")
    void retrieve_staticMethod(TestCase tc) throws Exception {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findStatic(SampleClass.class, "getStaticValue", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "staticMethod", "getStaticValue", true);
        assertEquals(tc.expected, accessor.retrieve(null));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nullTargetProvider")
    void retrieve_nullTargetObject(TestCase tc) throws Exception {
        Field f = SampleClass.class.getField("value");
        Accessor accessor = createFieldAccessor(f, "value", true);
        assertNull(accessor.retrieve(null));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("privateAccessibleFieldProvider")
    void retrieve_privateAccessibleField(TestCase tc) throws Exception {
        SampleClass obj = (SampleClass) tc.targetObject;
        Field f = SampleClass.class.getDeclaredField("privateValue");
        f.setAccessible(true);
        Accessor accessor = createFieldAccessor(f, "privateValue", false);
        assertEquals(tc.expected, accessor.retrieve(obj));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("illegalArgumentProvider")
    void retrieve_illegalArgument_wrongTargetType(TestCase tc) throws Exception {
        Field f = SampleClass.class.getField("value");
        Accessor accessor = createFieldAccessor(f, "value", true);
        assertNull(accessor.retrieve(tc.targetObject));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("illegalAccessMethodProvider")
    void retrieve_methodIllegalAccess_privateMethodWithoutAccessible(TestCase tc) throws Exception {
        MethodHandle throwingHandle = MethodHandles.throwException(String.class, IllegalAccessException.class).bindTo(new IllegalAccessException("not accessible"));
        Accessor accessor = createMethodAccessor(null, throwingHandle, "privateMethod", "privateGet", false);
        assertNull(accessor.retrieve(tc.targetObject));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("wrongMethodTypeProvider")
    void retrieve_wrongMethodType_staticMethodWithTarget(TestCase tc) throws Exception {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findStatic(SampleClass.class, "getStaticValue", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "staticMethodWrongTarget", "getStaticValue", true);
        assertNull(accessor.retrieve(tc.targetObject));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nullTargetMethodProvider")
    void retrieve_nullTargetForInstanceMethod(TestCase tc) throws Exception {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findVirtual(SampleClass.class, "getValue", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "instanceMethod", "getValue", true);
        assertNull(accessor.retrieve(null));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("checkedExceptionProvider")
    void retrieve_methodThrowsCheckedException(TestCase tc) throws Exception {
        SampleClass obj = (SampleClass) tc.targetObject;
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findVirtual(SampleClass.class, "throwsChecked", MethodType.methodType(String.class));
        Accessor accessor = createMethodAccessor(null, mh, "checkedMethod", "throwsChecked", true);
        assertNull(accessor.retrieve(obj));
    }
}
