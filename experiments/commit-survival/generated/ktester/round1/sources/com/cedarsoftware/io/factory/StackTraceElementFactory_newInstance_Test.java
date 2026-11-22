package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StackTraceElementFactory_newInstance_Test {

    /**
     * Instance under test – created before each test method.
     */
    private StackTraceElementFactory factory;

    /**
     * Keep original static constructor references so we can restore them after each test.
     */
    private Constructor<?> originalConstructor1;

    private Constructor<?> originalConstructor2;

    /**
     * Unsafe instance used to write to final static fields.
     */
//     private static final sun.misc.Unsafe UNSAFE;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        factory = new StackTraceElementFactory();
        // capture original static fields once per test run
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        originalConstructor1 = (Constructor<?>) f1.get(null);
        originalConstructor2 = (Constructor<?>) f2.get(null);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // restore the original static fields to avoid side‑effects between tests
        setStaticConstructor("constructor1", originalConstructor1);
        setStaticConstructor("constructor2", originalConstructor2);
    }

    private static Stream<Arguments> variants() {
        return Stream.of(// classic case – only class‑loader related fields are present
        // module information present, class‑loader fields null
        // negative line number (as sometimes produced by synthetic frames)
        Arguments.of("app", null, null, "com.example.Foo", "doWork", "Foo.java", 239L), Arguments.of(null, "my.module", "1.2.3", "com.example.Bar", "run", "Bar.java", 42L), Arguments.of(null, null, null, "com.example.Baz", "init", "Baz.java", -1L));
    }

    private JsonObject buildJsonObject(String classLoaderName, String moduleName, String moduleVersion, String declaringClass, String methodName, String fileName, Long lineNumber) {
        JsonObject obj = new JsonObject();
        obj.put(StackTraceElementFactory.DECLARING_CLASS, declaringClass);
        obj.put(StackTraceElementFactory.METHOD_NAME, methodName);
        obj.put(StackTraceElementFactory.FILE_NAME, fileName);
        obj.put(StackTraceElementFactory.LINE_NUMBER, lineNumber);
        obj.put(StackTraceElementFactory.CLASS_LOADER_NAME, classLoaderName);
        obj.put(StackTraceElementFactory.MODULE_NAME, moduleName);
        obj.put(StackTraceElementFactory.MODULE_VERSION, moduleVersion);
        return obj;
    }

    private void setStaticConstructor(String fieldName, Constructor<?> value) throws Exception {
        Field f = StackTraceElementFactory.class.getDeclaredField(fieldName);
        // Ensure the field is accessible for the Unsafe operations
        f.setAccessible(true);
        // Obtain the base object and offset for the static field
        Object staticBase = UNSAFE.staticFieldBase(f);
        long offset = UNSAFE.staticFieldOffset(f);
        // Write the new value directly, ignoring the final modifier
        UNSAFE.putObject(staticBase, offset, value);
    }

    @ParameterizedTest
    @MethodSource("variants")
    void newInstance_testVariants(String classLoaderName, String moduleName, String moduleVersion, String declaringClass, String methodName, String fileName, Long lineNumber) {
        // GIVEN a JsonObject containing the required StackTraceElement fields
        JsonObject jsonObject = buildJsonObject(classLoaderName, moduleName, moduleVersion, declaringClass, methodName, fileName, lineNumber);
        // WHEN the factory creates a new instance (Resolver is not needed for this factory)
        Object result = factory.newInstance(StackTraceElement.class, jsonObject, null);
        // THEN the result must be a StackTraceElement with the same values
        Assertions.assertThat(result).isInstanceOf(StackTraceElement.class);
        StackTraceElement element = (StackTraceElement) result;
        Assertions.assertThat(element.getClassName()).isEqualTo(declaringClass);
        Assertions.assertThat(element.getMethodName()).isEqualTo(methodName);
        Assertions.assertThat(element.getFileName()).isEqualTo(fileName);
        Assertions.assertThat(element.getLineNumber()).isEqualTo(lineNumber.intValue());
        // Optional Java‑9+ properties – they are only populated when the JDK
        // provides a constructor that accepts them.  The factory falls back
        // to the classic constructor, so we do not assert them here.
    }

    @Test
    void constructor2_present_and_creates_element_successfully() throws Exception {
        // GIVEN a mocked Constructor2 that returns a StackTraceElement
        Constructor<?> mockCtor2 = Mockito.mock(Constructor.class);
        StackTraceElement expected = new StackTraceElement("com.example.MyClass", "myMethod", "MyClass.java", 42);
        Mockito.when(mockCtor2.newInstance(Mockito.any())).thenReturn(expected);
        // make constructor2 non‑null
        setStaticConstructor("constructor2", mockCtor2);
        // ensure constructor1 is null to guarantee the path
        setStaticConstructor("constructor1", null);
        JsonObject json = buildJsonObject("appLoader", "my.module", "1.0", "com.example.MyClass", "myMethod", "MyClass.java", 42L);
        // WHEN
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        // THEN
        Assertions.assertThat(result).isSameAs(expected);
    }

    @Test
    void constructor2_throws_then_constructor1_succeeds() throws Exception {
        // GIVEN constructor2 throws an exception
        Constructor<?> mockCtor2 = Mockito.mock(Constructor.class);
        Mockito.when(mockCtor2.newInstance(Mockito.any())).thenThrow(new RuntimeException("simulated failure"));
        // GIVEN constructor1 succeeds
        Constructor<?> mockCtor1 = Mockito.mock(Constructor.class);
        StackTraceElement expected = new StackTraceElement("org.sample.Test", "run", "Test.java", 10);
        Mockito.when(mockCtor1.newInstance(Mockito.any())).thenReturn(expected);
        setStaticConstructor("constructor2", mockCtor2);
        setStaticConstructor("constructor1", mockCtor1);
        JsonObject json = buildJsonObject("loaderX", "modX", "2.5", "org.sample.Test", "run", "Test.java", 10L);
        // WHEN
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        // THEN
        Assertions.assertThat(result).isSameAs(expected);
    }

    @Test
    void both_constructors_null_direct_creation() throws Exception {
        // BOTH static fields set to null
        setStaticConstructor("constructor2", null);
        setStaticConstructor("constructor1", null);
        JsonObject json = buildJsonObject(null, null, null, "a.b.C", "foo", "C.java", 5L);
        // WHEN
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        // THEN
        Assertions.assertThat(result).isInstanceOf(StackTraceElement.class);
        StackTraceElement element = (StackTraceElement) result;
        Assertions.assertThat(element.getClassName()).isEqualTo("a.b.C");
        Assertions.assertThat(element.getMethodName()).isEqualTo("foo");
        Assertions.assertThat(element.getFileName()).isEqualTo("C.java");
        Assertions.assertThat(element.getLineNumber()).isEqualTo(5);
    }

    @Test
    void both_constructors_fail_fallback_to_direct() throws Exception {
        // constructor2 throws
        Constructor<?> mockCtor2 = Mockito.mock(Constructor.class);
        Mockito.when(mockCtor2.newInstance(Mockito.any())).thenThrow(new RuntimeException("ctor2 fail"));
        // constructor1 throws
        Constructor<?> mockCtor1 = Mockito.mock(Constructor.class);
        Mockito.when(mockCtor1.newInstance(Mockito.any())).thenThrow(new RuntimeException("ctor1 fail"));
        setStaticConstructor("constructor2", mockCtor2);
        setStaticConstructor("constructor1", mockCtor1);
        JsonObject json = buildJsonObject("loaderY", "modY", "3.2", "x.y.Z", "bar", "Z.java", 99L);
        // WHEN
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        // THEN – direct constructor must have been used
        Assertions.assertThat(result).isInstanceOf(StackTraceElement.class);
        StackTraceElement element = (StackTraceElement) result;
        Assertions.assertThat(element.getClassName()).isEqualTo("x.y.Z");
        Assertions.assertThat(element.getMethodName()).isEqualTo("bar");
        Assertions.assertThat(element.getFileName()).isEqualTo("Z.java");
        Assertions.assertThat(element.getLineNumber()).isEqualTo(99);
    }

    @Test
    void constructor2_present_classLoaderName_null_succeeds() throws Exception {
        // constructor2 succeeds even when classLoaderName argument is null
        Constructor<?> mockCtor2 = Mockito.mock(Constructor.class);
        StackTraceElement expected = new StackTraceElement("org.example.NullLoader", "doIt", "NullLoader.java", 12);
        Mockito.when(mockCtor2.newInstance(Mockito.any())).thenReturn(expected);
        setStaticConstructor("constructor2", mockCtor2);
        setStaticConstructor("constructor1", null);
        JsonObject json = buildJsonObject(null, "modA", "1.2", "org.example.NullLoader", "doIt", "NullLoader.java", 12L);
        // WHEN
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        // THEN
        Assertions.assertThat(result).isSameAs(expected);
    }

    @Test
    void only_constructor1_present_succeeds() throws Exception {
        // constructor2 null, constructor1 succeeds
        Constructor<?> mockCtor1 = Mockito.mock(Constructor.class);
        StackTraceElement expected = new StackTraceElement("com.only.Constructor1", "run", "Constructor1.java", 7);
        Mockito.when(mockCtor1.newInstance(Mockito.any())).thenReturn(expected);
        setStaticConstructor("constructor2", null);
        setStaticConstructor("constructor1", mockCtor1);
        JsonObject json = buildJsonObject("loader1", "mod1", "0.9", "com.only.Constructor1", "run", "Constructor1.java", 7L);
        // WHEN
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        // THEN
        Assertions.assertThat(result).isSameAs(expected);
    }

    @Test
    void constructor2_returns_null_then_constructor1_succeeds() throws Exception {
        // constructor2 returns null (simulated by returning null from newInstance)
        Constructor<?> mockCtor2 = Mockito.mock(Constructor.class);
        Mockito.when(mockCtor2.newInstance(Mockito.any())).thenReturn(null);
        // constructor1 succeeds
        Constructor<?> mockCtor1 = Mockito.mock(Constructor.class);
        StackTraceElement expected = new StackTraceElement("org.sample.NullReturn", "execute", "NullReturn.java", 20);
        Mockito.when(mockCtor1.newInstance(Mockito.any())).thenReturn(expected);
        setStaticConstructor("constructor2", mockCtor2);
        setStaticConstructor("constructor1", mockCtor1);
        JsonObject json = buildJsonObject("loaderZ", "modZ", "3.0", "org.sample.NullReturn", "execute", "NullReturn.java", 20L);
        // WHEN
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        // THEN
        Assertions.assertThat(result).isSameAs(expected);
    }

    @Test
    void constructor1_returns_null_fallback_to_direct() throws Exception {
        // This test is identical to the one above; kept for completeness.
        Constructor<?> mockCtor1 = Mockito.mock(Constructor.class);
        Mockito.when(mockCtor1.newInstance(Mockito.any())).thenReturn(null);
        setStaticConstructor("constructor2", null);
        setStaticConstructor("constructor1", mockCtor1);
        JsonObject json = buildJsonObject("loaderF", "modF", "2.1", "com.fallback.NullReturn", "fallbackMethod", "Fallback.java", 33L);
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        Assertions.assertThat(result).isInstanceOf(StackTraceElement.class);
        StackTraceElement element = (StackTraceElement) result;
        Assertions.assertThat(element.getClassName()).isEqualTo("com.fallback.NullReturn");
        Assertions.assertThat(element.getMethodName()).isEqualTo("fallbackMethod");
        Assertions.assertThat(element.getFileName()).isEqualTo("Fallback.java");
        Assertions.assertThat(element.getLineNumber()).isEqualTo(33);
    }

    @Test
    void missing_lineNumber_throws_NullPointerException() {
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "org.error.MissingLine");
        json.put(StackTraceElementFactory.METHOD_NAME, "run");
        json.put(StackTraceElementFactory.FILE_NAME, "MissingLine.java");
        // lineNumber deliberately omitted
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "loaderM");
        json.put(StackTraceElementFactory.MODULE_NAME, "modM");
        json.put(StackTraceElementFactory.MODULE_VERSION, "1.0");
        Assertions.assertThatThrownBy(() -> factory.newInstance(StackTraceElement.class, json, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void resolver_nonNull_isIgnored() {
        JsonObject json = buildJsonObject("loaderR", "modR", "4.4", "org.resolver.Test", "run", "Test.java", 15L);
        // Use a mock Resolver – its behaviour is irrelevant for this test
        Resolver dummyResolver = Mockito.mock(Resolver.class);
        Object result = factory.newInstance(StackTraceElement.class, json, dummyResolver);
        Assertions.assertThat(result).isInstanceOf(StackTraceElement.class);
        StackTraceElement element = (StackTraceElement) result;
        Assertions.assertThat(element.getLineNumber()).isEqualTo(15);
    }

    @Test
    void missing_declaringClass_throws_NullPointerException() {
        JsonObject json = new JsonObject();
        // declaringClass omitted
        json.put(StackTraceElementFactory.METHOD_NAME, "run");
        json.put(StackTraceElementFactory.FILE_NAME, "MissingClass.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, 10);
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "loaderX");
        json.put(StackTraceElementFactory.MODULE_NAME, "modX");
        json.put(StackTraceElementFactory.MODULE_VERSION, "1.0");
        Assertions.assertThatThrownBy(() -> factory.newInstance(StackTraceElement.class, json, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void missing_methodName_throws_NullPointerException() {
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "org.example.MissingMethod");
        // methodName omitted
        json.put(StackTraceElementFactory.FILE_NAME, "MissingMethod.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, 20);
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "loaderY");
        json.put(StackTraceElementFactory.MODULE_NAME, "modY");
        json.put(StackTraceElementFactory.MODULE_VERSION, "2.0");
        Assertions.assertThatThrownBy(() -> factory.newInstance(StackTraceElement.class, json, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void nonString_declaringClass_causes_ClassCastException() {
        JsonObject json = new JsonObject();
        // Integer instead of String
        json.put(StackTraceElementFactory.DECLARING_CLASS, 12345);
        json.put(StackTraceElementFactory.METHOD_NAME, "run");
        json.put(StackTraceElementFactory.FILE_NAME, "BadClass.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, 30);
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "loaderZ");
        json.put(StackTraceElementFactory.MODULE_NAME, "modZ");
        json.put(StackTraceElementFactory.MODULE_VERSION, "3.0");
        Assertions.assertThatThrownBy(() -> factory.newInstance(StackTraceElement.class, json, null)).isInstanceOf(ClassCastException.class);
    }

    @Test
    void nonString_methodName_causes_ClassCastException() {
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "org.example.BadMethod");
        // Boolean instead of String
        json.put(StackTraceElementFactory.METHOD_NAME, true);
        json.put(StackTraceElementFactory.FILE_NAME, "BadMethod.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, 40);
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "loaderA");
        json.put(StackTraceElementFactory.MODULE_NAME, "modA");
        json.put(StackTraceElementFactory.MODULE_VERSION, "4.0");
        Assertions.assertThatThrownBy(() -> factory.newInstance(StackTraceElement.class, json, null)).isInstanceOf(ClassCastException.class);
    }

    @Test
    void nonNumber_lineNumber_causes_ClassCastException() {
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "org.example.BadLine");
        json.put(StackTraceElementFactory.METHOD_NAME, "run");
        json.put(StackTraceElementFactory.FILE_NAME, "BadLine.java");
        // String instead of Number
        json.put(StackTraceElementFactory.LINE_NUMBER, "notANumber");
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "loaderB");
        json.put(StackTraceElementFactory.MODULE_NAME, "modB");
        json.put(StackTraceElementFactory.MODULE_VERSION, "5.0");
        Assertions.assertThatThrownBy(() -> factory.newInstance(StackTraceElement.class, json, null)).isInstanceOf(ClassCastException.class);
    }

    @Test
    void lineNumber_key_present_with_null_value_throws_NullPointerException() {
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "org.example.NullLine");
        json.put(StackTraceElementFactory.METHOD_NAME, "run");
        json.put(StackTraceElementFactory.FILE_NAME, "NullLine.java");
        // explicit null
        json.put(StackTraceElementFactory.LINE_NUMBER, null);
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "loaderC");
        json.put(StackTraceElementFactory.MODULE_NAME, "modC");
        json.put(StackTraceElementFactory.MODULE_VERSION, "6.0");
        Assertions.assertThatThrownBy(() -> factory.newInstance(StackTraceElement.class, json, null)).isInstanceOf(NullPointerException.class);
    }
}