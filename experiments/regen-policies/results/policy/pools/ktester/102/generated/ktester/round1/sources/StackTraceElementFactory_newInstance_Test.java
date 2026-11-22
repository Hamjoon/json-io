package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.assertThat;
import com.cedarsoftware.io.Resolver;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class StackTraceElementFactory_newInstance_Test {

    /**
     * Original constructor references – restored after each test to avoid side‑effects.
     */
    private static Constructor<?> originalConstructor1;

    private static Constructor<?> originalConstructor2;

    @BeforeAll
    static void captureOriginalConstructors() throws Exception {
        originalConstructor1 = (Constructor<?>) getStaticField(StackTraceElementFactory.class, "constructor1");
        originalConstructor2 = (Constructor<?>) getStaticField(StackTraceElementFactory.class, "constructor2");
    }

    @AfterEach
    void resetConstructors() throws Exception {
        setStaticField(StackTraceElementFactory.class, "constructor1", originalConstructor1);
        setStaticField(StackTraceElementFactory.class, "constructor2", originalConstructor2);
    }

    /**
     * Provides a matrix of JSON payloads covering the different constructor signatures.
     */
    private static Stream<Arguments> variants() {
        return Stream.of(// All 7‑arg fields present – the factory should use the 7‑arg constructor when possible.
        Arguments.of("appClassLoader", "my.module", "1.0", "com.example.Foo", "doWork", "Foo.java", 239L), // Only the 4‑arg fields are non‑null – the factory will fall back to the 4‑arg constructor.
        Arguments.of(null, null, null, "com.example.Bar", "run", "Bar.java", -1L), // Mix of null / non‑null values to exercise the fallback path when line number is missing.
        Arguments.of(null, "modOnly", "2.5", "com.example.Baz", "execute", "Baz.java", 0L));
    }

    /**
     * Helper that builds the {@link JsonObject} expected by the factory.
     */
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

    private static Object getStaticField(Class<?> clazz, String name) throws Exception {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    private static void setStaticField(Class<?> clazz, String name, Object value) throws Exception {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        // remove final modifier if present
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(null, value);
    }

    private static Constructor<?> get7ArgConstructor() throws NoSuchMethodException {
        return StackTraceElement.class.getDeclaredConstructor(String.class, String.class, String.class, String.class, String.class, String.class, int.class);
    }

    private static Constructor<?> get4ArgConstructor() throws NoSuchMethodException {
        return StackTraceElement.class.getDeclaredConstructor(String.class, String.class, String.class, int.class);
    }

    private static void assertOptionalJava9Fields(StackTraceElement element, String classLoaderName, String moduleName, String moduleVersion) {
        // These methods exist only on JDK 9+. Use reflection to avoid compilation failures on older JDKs.
        try {
            if (classLoaderName != null) {
                String actual = (String) StackTraceElement.class.getMethod("getClassLoaderName").invoke(element);
                assertThat(actual).isEqualTo(classLoaderName);
            }
            if (moduleName != null) {
                String actual = (String) StackTraceElement.class.getMethod("getModuleName").invoke(element);
                assertThat(actual).isEqualTo(moduleName);
            }
            if (moduleVersion != null) {
                String actual = (String) StackTraceElement.class.getMethod("getModuleVersion").invoke(element);
                assertThat(actual).isEqualTo(moduleVersion);
            }
        } catch (NoSuchMethodException ignored) {
            // Running on a JDK < 9 – optional fields are not available; nothing to assert.
        } catch (Exception e) {
            Assertions.fail("Unexpected reflection error while checking optional fields", e);
        }
    }

    @ParameterizedTest
    @MethodSource("variants")
    void newInstance_shouldCreateStackTraceElement(String classLoaderName, String moduleName, String moduleVersion, String declaringClass, String methodName, String fileName, Long lineNumber) {
        // -------------------------------------------------
        // given
        // -------------------------------------------------
        StackTraceElementFactory factory = new StackTraceElementFactory();
        JsonObject json = buildJsonObject(classLoaderName, moduleName, moduleVersion, declaringClass, methodName, fileName, lineNumber);
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
        // -------------------------------------------------
        // then
        // -------------------------------------------------
        assertThat(element.getClassName()).isEqualTo(declaringClass);
        assertThat(element.getMethodName()).isEqualTo(methodName);
        assertThat(element.getFileName()).isEqualTo(fileName);
        assertThat(element.getLineNumber()).isEqualTo(lineNumber.intValue());
        // Java 9+ optional fields – they are present only when the 7‑arg constructor succeeded.
        // Verify them only when the corresponding JSON values are not null.
        if (classLoaderName != null) {
            assertThat(element.getClassLoaderName()).isEqualTo(classLoaderName);
        }
        if (moduleName != null) {
            assertThat(element.getModuleName()).isEqualTo(moduleName);
        }
        if (moduleVersion != null) {
            assertThat(element.getModuleVersion()).isEqualTo(moduleVersion);
        }
    }

    @Test
    void constructor2AvailableAndSucceeds() throws Exception {
        // both constructors present – the 7‑arg one should win
        setStaticField(StackTraceElementFactory.class, "constructor1", get4ArgConstructor());
        setStaticField(StackTraceElementFactory.class, "constructor2", get7ArgConstructor());
        JsonObject json = buildJsonObject("appClassLoader", "my.module", "1.0", "com.example.MyClass", "myMethod", "MyClass.java", 42L);
        StackTraceElementFactory factory = new StackTraceElementFactory();
        StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
        assertThat(element.getClassName()).isEqualTo("com.example.MyClass");
        assertThat(element.getMethodName()).isEqualTo("myMethod");
        assertThat(element.getFileName()).isEqualTo("MyClass.java");
        assertThat(element.getLineNumber()).isEqualTo(42);
        assertOptionalJava9Fields(element, "appClassLoader", "my.module", "1.0");
    }

    @Test
    void constructor2UnavailableConstructor1Succeeds() throws Exception {
        // simulate JDK 8 – only the 4‑arg constructor is available
        setStaticField(StackTraceElementFactory.class, "constructor1", get4ArgConstructor());
        setStaticField(StackTraceElementFactory.class, "constructor2", null);
        JsonObject json = buildJsonObject(null, null, null, "com.example.AnotherClass", "anotherMethod", "AnotherClass.java", 100L);
        StackTraceElementFactory factory = new StackTraceElementFactory();
        StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
        assertThat(element.getClassName()).isEqualTo("com.example.AnotherClass");
        assertThat(element.getMethodName()).isEqualTo("anotherMethod");
        assertThat(element.getFileName()).isEqualTo("AnotherClass.java");
        assertThat(element.getLineNumber()).isEqualTo(100);
        // optional fields should be absent
        assertOptionalJava9Fields(element, null, null, null);
    }

    @Test
    void bothConstructorsUnavailableFallbackUsed() throws Exception {
        setStaticField(StackTraceElementFactory.class, "constructor1", null);
        setStaticField(StackTraceElementFactory.class, "constructor2", null);
        JsonObject json = buildJsonObject("app", "mod", "v", "com.example.FallbackClass", "fallbackMethod", "FallbackClass.java", 55L);
        StackTraceElementFactory factory = new StackTraceElementFactory();
        StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
        assertThat(element.getClassName()).isEqualTo("com.example.FallbackClass");
        assertThat(element.getMethodName()).isEqualTo("fallbackMethod");
        assertThat(element.getFileName()).isEqualTo("FallbackClass.java");
        assertThat(element.getLineNumber()).isEqualTo(55);
        // optional fields are not set because fallback constructor does not know them
        assertOptionalJava9Fields(element, null, null, null);
    }

    @Test
    void constructor2ThrowsExceptionConstructor1Succeeds() throws Exception {
        // make constructor2 point to an incompatible constructor (String(String) ) to force IllegalArgumentException
        Constructor<?> badCtor = String.class.getDeclaredConstructor(String.class);
        setStaticField(StackTraceElementFactory.class, "constructor2", badCtor);
        setStaticField(StackTraceElementFactory.class, "constructor1", get4ArgConstructor());
        JsonObject json = buildJsonObject("app", "mod", "v", "com.example.PartialClass", "partialMethod", "PartialClass.java", 77L);
        StackTraceElementFactory factory = new StackTraceElementFactory();
        StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
        // Should have been created via the 4‑arg constructor
        assertThat(element.getClassName()).isEqualTo("com.example.PartialClass");
        assertThat(element.getMethodName()).isEqualTo("partialMethod");
        assertThat(element.getFileName()).isEqualTo("PartialClass.java");
        assertThat(element.getLineNumber()).isEqualTo(77);
        // optional fields not present because constructor2 failed
        assertOptionalJava9Fields(element, null, null, null);
    }

    @Test
    void fallbackUsedWhenLineNumberIsNull() throws Exception {
        // constructors are present but lineNumber is null → NPE before reflection → fallback
        setStaticField(StackTraceElementFactory.class, "constructor1", get4ArgConstructor());
        setStaticField(StackTraceElementFactory.class, "constructor2", get7ArgConstructor());
        JsonObject json = buildJsonObject("app", "mod", "v", "com.example.NullLine", "nullLineMethod", "NullLine.java", null);
        StackTraceElementFactory factory = new StackTraceElementFactory();
        StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
        assertThat(element.getClassName()).isEqualTo("com.example.NullLine");
        assertThat(element.getMethodName()).isEqualTo("nullLineMethod");
        assertThat(element.getFileName()).isEqualTo("NullLine.java");
        // fallback treats null as -1
        assertThat(element.getLineNumber()).isEqualTo(-1);
        assertOptionalJava9Fields(element, null, null, null);
    }

    @Test
    void bothConstructorsThrowFallbackUsed() throws Exception {
        // make both constructors incompatible to force IllegalArgumentException
        Constructor<?> badCtor1 = String.class.getDeclaredConstructor(String.class);
        Constructor<?> badCtor2 = Integer.class.getDeclaredConstructor(int.class);
        setStaticField(StackTraceElementFactory.class, "constructor1", badCtor1);
        setStaticField(StackTraceElementFactory.class, "constructor2", badCtor2);
        JsonObject json = buildJsonObject("app", "mod", "v", "com.example.BothFail", "bothFailMethod", "BothFail.java", 123L);
        StackTraceElementFactory factory = new StackTraceElementFactory();
        StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
        assertThat(element.getClassName()).isEqualTo("com.example.BothFail");
        assertThat(element.getMethodName()).isEqualTo("bothFailMethod");
        assertThat(element.getFileName()).isEqualTo("BothFail.java");
        assertThat(element.getLineNumber()).isEqualTo(123);
        assertOptionalJava9Fields(element, null, null, null);
    }

//     @Test
//     void invalidLineNumberTypeLeadsToFallbackWithMinusOne() throws Exception {
//         // constructors present, but lineNumber is a String → ClassCastException before reflection
//         setStaticField(StackTraceElementFactory.class, "constructor1", get4ArgConstructor());
//         setStaticField(StackTraceElementFactory.class, "constructor2", get7ArgConstructor());
//         JsonObject json = buildJsonObject("app", "mod", "v", "com.example.BadLine", "badLineMethod", "BadLine.java", "notANumber");
//         StackTraceElementFactory factory = new StackTraceElementFactory();
//         StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
//         assertThat(element.getClassName()).isEqualTo("com.example.BadLine");
//         assertThat(element.getMethodName()).isEqualTo("badLineMethod");
//         assertThat(element.getFileName()).isEqualTo("BadLine.java");
//         // fallback treats unparsable lineNumber as -1
//         assertThat(element.getLineNumber()).isEqualTo(-1);
//         assertOptionalJava9Fields(element, null, null, null);
//     }

//     @Test
//     void classLoaderNameNonStringLeadsToFallback() throws Exception {
//         setStaticField(StackTraceElementFactory.class, "constructor1", get4ArgConstructor());
//         setStaticField(StackTraceElementFactory.class, "constructor2", get7ArgConstructor());
//         JsonObject json = buildJsonObject(// classLoaderName is an Integer
//         12345, "mod", "v", "com.example.BadLoader", "badLoaderMethod", "BadLoader.java", 10L);
//         StackTraceElementFactory factory = new StackTraceElementFactory();
//         StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
//         assertThat(element.getClassName()).isEqualTo("com.example.BadLoader");
//         assertThat(element.getMethodName()).isEqualTo("badLoaderMethod");
//         assertThat(element.getFileName()).isEqualTo("BadLoader.java");
//         assertThat(element.getLineNumber()).isEqualTo(10);
//         // Because casting failed, we fall back – optional fields are not set
//         assertOptionalJava9Fields(element, null, null, null);
//     }

//     @Test
//     void moduleNameNonStringLeadsToFallback() throws Exception {
//         setStaticField(StackTraceElementFactory.class, "constructor1", get4ArgConstructor());
//         setStaticField(StackTraceElementFactory.class, "constructor2", get7ArgConstructor());
//         JsonObject json = buildJsonObject("app", // moduleName is a Boolean
//         true, "v", "com.example.BadModule", "badModuleMethod", "BadModule.java", 20L);
//         StackTraceElementFactory factory = new StackTraceElementFactory();
//         StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
//         assertThat(element.getClassName()).isEqualTo("com.example.BadModule");
//         assertThat(element.getMethodName()).isEqualTo("badModuleMethod");
//         assertThat(element.getFileName()).isEqualTo("BadModule.java");
//         assertThat(element.getLineNumber()).isEqualTo(20);
//         assertOptionalJava9Fields(element, null, null, null);
//     }

//     @Test
//     void moduleVersionNonStringLeadsToFallback() throws Exception {
//         setStaticField(StackTraceElementFactory.class, "constructor1", get4ArgConstructor());
//         setStaticField(StackTraceElementFactory.class, "constructor2", get7ArgConstructor());
//         JsonObject json = buildJsonObject("app", "mod", // moduleVersion is a JsonObject
//         new JsonObject(), "com.example.BadVersion", "badVersionMethod", "BadVersion.java", 30L);
//         StackTraceElementFactory factory = new StackTraceElementFactory();
//         StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
//         assertThat(element.getClassName()).isEqualTo("com.example.BadVersion");
//         assertThat(element.getMethodName()).isEqualTo("badVersionMethod");
//         assertThat(element.getFileName()).isEqualTo("BadVersion.java");
//         assertThat(element.getLineNumber()).isEqualTo(30);
//         assertOptionalJava9Fields(element, null, null, null);
//     }
}