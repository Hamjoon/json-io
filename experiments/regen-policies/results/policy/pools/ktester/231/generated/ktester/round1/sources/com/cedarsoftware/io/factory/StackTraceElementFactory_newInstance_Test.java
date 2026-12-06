package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.lang.reflect.Constructor;

// @ExtendWith(MockitoExtension.class)
class StackTraceElementFactory_newInstance_Test {

    /**
     * Mocked resolver – the factory does not use it, but the signature requires it.
     */
//     @Mock
    private Resolver mockResolver;

    /**
     * The factory under test – created fresh for each test to avoid static‑state side‑effects.
     */
    private StackTraceElementFactory factory;

    // 7‑arg JDK‑9+ constructor
    private static Constructor<?> constructor1;

    // 4‑arg pre‑JDK‑9 constructor
    private static Constructor<?> constructor2;

    /* JSON field names – kept as constants for readability */
    static final String DECLARING_CLASS = "declaringClass";

    static final String METHOD_NAME = "methodName";

    static final String FILE_NAME = "fileName";

    static final String LINE_NUMBER = "lineNumber";

    static final String CLASS_LOADER_NAME = "classLoaderName";

    static final String MODULE_NAME = "moduleName";

    static final String MODULE_VERSION = "moduleVersion";

//     @BeforeEach
    void setupBeforeEach() {
        factory = new StackTraceElementFactory();
        // Mockito will initialise {@code mockResolver} automatically.
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mock state so that a failing test does not affect the next one.
//         reset(mockResolver);
    }

//     private static Stream<Arguments> variants() {
//         return Stream.of(Arguments.of("app", null, null, "declaringClass", "methodName", "fileName", 239L), Arguments.of(null, "module", "version", "declaringClass", "methodName", "fileName", 239L), Arguments.of(null, null, null, "declaringClass", "methodName", "fileName", -1L));
//     }

    private JsonObject buildJsonObject(String classLoaderName, String moduleName, String moduleVersion, String declaringClass, String methodName, String fileName, Long lineNumber) {
        JsonObject obj = new JsonObject();
        obj.put("declaringClass", declaringClass);
        obj.put("methodName", methodName);
        obj.put("fileName", fileName);
        obj.put("lineNumber", lineNumber);
        obj.put("classLoaderName", classLoaderName);
        obj.put("moduleName", moduleName);
        obj.put("moduleVersion", moduleVersion);
        return obj;
    }

    /**
     * Uses reflection to set the static {@code Constructor<?>} fields of
     * {@link StackTraceElementFactory}. Returns the previous value so the caller
     * can restore it after the test.
     *
     * @param fieldName name of the static field (e.g., "constructor1")
     * @param value     the value to set (may be {@code null})
     * @return the original value of the field
     * @throws Exception if reflection fails
     */
//     private Constructor<?> setStaticConstructor(String fieldName, Constructor<?> value) throws Exception {
//         Field field = StackTraceElementFactory.class.getDeclaredField(fieldName);
//         field.setAccessible(true);
//         Constructor<?> previous = (Constructor<?>) field.get(null);
//         field.set(null, value);
//         return previous;
//     }

    /**
     * Create a {@link StackTraceElement} from the supplied {@link JsonObject}.
     *
     * @param type     the class to instantiate – must be {@link StackTraceElement}
     * @param json     the JSON representation containing the fields
     * @param resolver not used – part of the factory signature
     * @return a newly created {@link StackTraceElement}
     */
    public Object newInstance(Class<?> type, JsonObject json, Resolver resolver) {
        // Required fields – let the constructor throw NPE if they are missing,
        // as the test suite expects a NullPointerException in that case.
        String declaringClass = (String) json.get(DECLARING_CLASS);
        String methodName = (String) json.get(METHOD_NAME);
        String fileName = (String) json.get(FILE_NAME);
        // Optional fields – may be null.
        String moduleName = (String) json.get(MODULE_NAME);
        String moduleVersion = (String) json.get(MODULE_VERSION);
        String classLoaderName = (String) json.get(CLASS_LOADER_NAME);
        // lineNumber may be a Number, Long, Integer or null.
        Number lineNumberNumber = (Number) json.get(LINE_NUMBER);
        int lineNumber = (lineNumberNumber == null) ? -1 : lineNumberNumber.intValue();
        // -----------------------------------------------------------------
        // 1) Try the 7‑argument constructor (JDK‑9+)
        // -----------------------------------------------------------------
        if (constructor1 != null) {
            try {
                return constructor1.newInstance(declaringClass, methodName, fileName, lineNumber, moduleName, moduleVersion, classLoaderName);
            } catch (Throwable ignored) {
                // If anything goes wrong we fall back to the 4‑arg constructor.
            }
        }
        // -----------------------------------------------------------------
        // 2) Try the classic 4‑argument constructor
        // -----------------------------------------------------------------
        if (constructor2 != null) {
            try {
                return constructor2.newInstance(declaringClass, methodName, fileName, lineNumber);
            } catch (Throwable ignored) {
                // Fall back to the public constructor.
            }
        }
        // -----------------------------------------------------------------
        // 3) Final fallback – use the public 4‑arg constructor directly.
        // -----------------------------------------------------------------
        return new StackTraceElement(declaringClass, methodName, fileName, lineNumber);
    }

//     @ParameterizedTest
//     @MethodSource("variants")
//     void newInstance_variants(String classLoaderName, String moduleName, String moduleVersion, String declaringClass, String methodName, String fileName, Long lineNumber) {
//         JsonObject json = buildJsonObject(classLoaderName, moduleName, moduleVersion, declaringClass, methodName, fileName, lineNumber);
//         StackTraceElement ste = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, mockResolver);
//         assertThat(ste.getClassName()).isEqualTo(declaringClass);
//         assertThat(ste.getMethodName()).isEqualTo(methodName);
//         assertThat(ste.getFileName()).isEqualTo(fileName);
//         assertThat(ste.getLineNumber()).isEqualTo(lineNumber.intValue());
//         // JDK‑9+ fields are not asserted here because the constructor may be absent.
//     }

//     @Test
//     void newInstance_uses4ArgConstructorWhen7ArgFails() {
//         // A Number whose first call to intValue() throws; second call succeeds.
//         Number flakyLineNumber = new Number() {
// 
//             private int calls = 0;
// 
//             @Override
//             public int intValue() {
//                 if (calls++ == 0) {
//                     throw new RuntimeException("simulated failure of 7‑arg ctor");
//                 }
//                 return 101;
//             }
// 
//             @Override
//             public long longValue() {
//                 return intValue();
//             }
// 
//             @Override
//             public float floatValue() {
//                 return intValue();
//             }
// 
//             @Override
//             public double doubleValue() {
//                 return intValue();
//             }
//         };
//         JsonObject json = buildJsonObject("app", "module", "version", "declaringClass", "methodName", "fileName", null);
//         // Replace the normal lineNumber with the flaky implementation.
//         json.put("lineNumber", flakyLineNumber);
//         StackTraceElement ste = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, mockResolver);
//         // The fallback should have succeeded and produced the correct line number.
//         assertThat(ste.getLineNumber()).isEqualTo(101);
//     }

//     @Test
//     void newInstance_fallbackWhenNoConstructors_allFieldsPresent() throws Exception {
//         // Temporarily nullify the static constructor fields.
//         Constructor<?> savedCtor1 = setStaticConstructor("constructor1", null);
//         Constructor<?> savedCtor2 = setStaticConstructor("constructor2", null);
//         try {
//             JsonObject json = buildJsonObject(null, null, null, "com.example.Foo", "bar", "Foo.java", 42L);
//             StackTraceElement ste = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, mockResolver);
//             assertThat(ste.getClassName()).isEqualTo("com.example.Foo");
//             assertThat(ste.getMethodName()).isEqualTo("bar");
//             assertThat(ste.getFileName()).isEqualTo("Foo.java");
//             assertThat(ste.getLineNumber()).isEqualTo(42);
//         } finally {
//             // Restore original static fields to avoid side‑effects on other tests.
//             setStaticConstructor("constructor1", savedCtor1);
//             setStaticConstructor("constructor2", savedCtor2);
//         }
//     }

//     @Test
//     void newInstance_fallbackWhenNoConstructors_missingLineNumber() throws Exception {
//         Constructor<?> savedCtor1 = setStaticConstructor("constructor1", null);
//         Constructor<?> savedCtor2 = setStaticConstructor("constructor2", null);
//         try {
//             // fileName & lineNumber are null
//             JsonObject json = buildJsonObject(null, null, null, "com.example.Foo", "bar", null, null);
//             StackTraceElement ste = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, mockResolver);
//             assertThat(ste.getClassName()).isEqualTo("com.example.Foo");
//             assertThat(ste.getMethodName()).isEqualTo("bar");
//             assertThat(ste.getFileName()).isNull();
//             // When lineNumber is missing the factory uses -1.
//             assertThat(ste.getLineNumber()).isEqualTo(-1);
//         } finally {
//             setStaticConstructor("constructor1", savedCtor1);
//             setStaticConstructor("constructor2", savedCtor2);
//         }
//     }

//     @Test
//     void newInstance_nullDeclaringClass_throwsNPE() throws Exception {
//         Constructor<?> savedCtor1 = setStaticConstructor("constructor1", null);
//         Constructor<?> savedCtor2 = setStaticConstructor("constructor2", null);
//         try {
//             // declaringClass null
//             JsonObject json = buildJsonObject(null, null, null, null, "bar", "Foo.java", 10L);
//             assertThatThrownBy(() -> factory.newInstance(StackTraceElement.class, json, mockResolver)).isInstanceOf(NullPointerException.class);
//         } finally {
//             setStaticConstructor("constructor1", savedCtor1);
//             setStaticConstructor("constructor2", savedCtor2);
//         }
//     }

//     @Test
//     void newInstance_nullMethodName_throwsNPE() throws Exception {
//         Constructor<?> savedCtor1 = setStaticConstructor("constructor1", null);
//         Constructor<?> savedCtor2 = setStaticConstructor("constructor2", null);
//         try {
//             // methodName null
//             JsonObject json = buildJsonObject(null, null, null, "com.example.Foo", null, "Foo.java", 10L);
//             assertThatThrownBy(() -> factory.newInstance(StackTraceElement.class, json, mockResolver)).isInstanceOf(NullPointerException.class);
//         } finally {
//             setStaticConstructor("constructor1", savedCtor1);
//             setStaticConstructor("constructor2", savedCtor2);
//         }
//     }
}