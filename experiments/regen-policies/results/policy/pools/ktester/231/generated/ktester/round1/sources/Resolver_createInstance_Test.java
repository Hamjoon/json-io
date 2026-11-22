package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Stream;
import com.cedarsoftware.util.ClassValueMap;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_createInstance_Test {

    /**
     * The concrete resolver used in the tests.
     */
    private TestResolver resolver;

    /**
     * Common mocks used by several tests.
     */
    @Mock
    private ReadOptions readOptions;

    @Mock
    private ReferenceTracker referenceTracker;

    @Mock
    private Converter converter;

    /**
     * Minimal concrete subclass – only the abstract methods are stubbed.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        // -----------------------------------------------------------------
        // Abstract methods – no‑op stubs (not exercised by these tests)
        // -----------------------------------------------------------------
        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
            return null;
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    /**
     * Simple POJO used for the fallback test.
     */
    private static class CustomPojo {
    }

    /**
     * Dummy class for the custom‑instantiator tests.
     */
    private static class MyClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for every test method.
        resolver = new TestResolver(readOptions, referenceTracker, converter);
    }

    /**
     * Inserts a custom instantiator into the static {@code DEFAULT_INSTANTIATORS}
     * map.  The map is {@code private static final}, therefore reflection is
     * required.
     */
    private static <T> void registerDefaultInstantiator(Class<T> type, Function<JsonObject, Object> fn) throws Exception {
        Field field = Resolver.class.getDeclaredField("DEFAULT_INSTANTIATORS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValueMap<Function<JsonObject, Object>> map = (ClassValueMap<Function<JsonObject, Object>>) field.get(null);
        map.put(type, fn);
    }

    /**
     * Clears the entry that may have been added by a previous test.
     */
    private static void clearDefaultInstantiator(Class<?> type) throws Exception {
        Field field = Resolver.class.getDeclaredField("DEFAULT_INSTANTIATORS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValueMap<Function<JsonObject, Object>> map = (ClassValueMap<Function<JsonObject, Object>>) field.get(null);
        map.remove(type);
    }

    @Test
    @DisplayName("createInstance returns existing target without further processing")
    void createInstance_ReturnsExistingTarget() {
        JsonObject jsonObj = mock(JsonObject.class);
        String existingTarget = "already‑instantiated";
        when(jsonObj.getTarget()).thenReturn(existingTarget);
        Object result = resolver.createInstance(jsonObj);
        assertSame(existingTarget, result, "Resolver should return the pre‑existing target");
        verify(jsonObj, times(1)).getTarget();
        verifyNoMoreInteractions(jsonObj);
        verifyNoInteractions(converter);
    }

    @Test
    @DisplayName("createInstance returns null when JsonObject has no target and no simple conversion")
    void createInstance_ReturnsNullWhenNoTargetAndNoConversion() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.hasValue()).thenReturn(false);
        when(jsonObj.isEmpty()).thenReturn(true);
        // no type information
        when(jsonObj.getJavaType()).thenReturn(null);
        Object result = resolver.createInstance(jsonObj);
        assertNull(result, "When no target/value is present, createInstance should return null");
    }

//     @Test
//     @DisplayName("Custom instantiator returns a non‑null instance")
//     void createInstance_UsesCustomInstantiatorWhenPresent() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.isEmpty()).thenReturn(true);
//         when(jsonObj.hasValue()).thenReturn(false);
//         when(jsonObj.getJavaType()).thenReturn((Class<?>) MyClass.class);
//         MyClass created = new MyClass();
//         registerDefaultInstantiator(MyClass.class, jo -> created);
//         Object result = resolver.createInstance(jsonObj);
//         assertSame(created, result, "Resolver must return the instance produced by the custom instantiator");
//         verify(jsonObj, times(1)).setTarget(created);
//         verifyNoInteractions(converter);
//         clearDefaultInstantiator(MyClass.class);
//     }

//     @Test
//     @DisplayName("Custom instantiator returns null – processing continues")
//     void createInstance_InstantiatorReturnsNullContinues() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.isEmpty()).thenReturn(true);
//         when(jsonObj.hasValue()).thenReturn(false);
//         when(jsonObj.getJavaType()).thenReturn((Class<?>) MyClass.class);
//         registerDefaultInstantiator(MyClass.class, jo -> null);
//         when(converter.isSimpleTypeConversionSupported(MyClass.class, MyClass.class)).thenReturn(false);
//         Object result = resolver.createInstance(jsonObj);
//         assertNull(result, "When the custom instantiator returns null the method must continue and eventually return null");
//         verify(converter, times(1)).isSimpleTypeConversionSupported(MyClass.class, MyClass.class);
//         clearDefaultInstantiator(MyClass.class);
//     }

//     @Test
//     @DisplayName("Simple‑type conversion shortcut is taken")
//     void createInstance_SimpleTypeConversion() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.isEmpty()).thenReturn(true);
//         when(jsonObj.hasValue()).thenReturn(true);
//         when(jsonObj.getValue()).thenReturn("123");
//         when(jsonObj.getJavaType()).thenReturn((Class<?>) Integer.class);
//         when(converter.isSimpleTypeConversionSupported(Integer.class, Integer.class)).thenReturn(true);
//         when(converter.convert(jsonObj, Integer.class)).thenReturn(123);
//         when(jsonObj.setFinishedTarget(123, true)).thenReturn(123);
//         Object result = resolver.createInstance(jsonObj);
//         assertEquals(123, result);
//         verify(converter, times(1)).isSimpleTypeConversionSupported(Integer.class, Integer.class);
//         verify(converter, times(1)).convert(jsonObj, Integer.class);
//         verify(jsonObj, times(1)).setFinishedTarget(123, true);
//     }

//     @Test
//     @DisplayName("Class‑factory creates an instance (non‑NO_FACTORY)")
//     void createInstance_ClassFactoryCreatesInstance() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.isEmpty()).thenReturn(true);
//         when(jsonObj.hasValue()).thenReturn(false);
//         // target type is List
//         when(jsonObj.getJavaType()).thenReturn((Class<?>) List.class);
//         // Spy the resolver so we can stub the package‑private factory method.
//         TestResolver spyResolver = Mockito.spy(resolver);
//         // Stub the factory method to return a new ArrayList when asked for ArrayList.class.
//         doAnswer(invocation -> {
//             Class<?> clazz = invocation.getArgument(0);
//             if (ArrayList.class.equals(clazz)) {
//                 return new ArrayList<>();
//             }
//             // fallback to the real method for any other class
//             java.lang.reflect.Method real = Resolver.class.getDeclaredMethod("createInstanceUsingClassFactory", Class.class, JsonObject.class);
//             real.setAccessible(true);
//             return real.invoke(spyResolver, clazz, invocation.getArgument(1));
//         }).when(spyResolver).createInstanceUsingClassFactory(any(), any());
//         Object result = spyResolver.createInstance(jsonObj);
//         assertTrue(result instanceof ArrayList, "Resolver should return the instance produced by the class factory");
//     }

//     @Test
//     @DisplayName("Converter conversion succeeds")
//     void createInstance_ConverterConversionSucceeds() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.isEmpty()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(true);
//         Date now = new Date();
//         when(jsonObj.getValue()).thenReturn(1622548800000L);
//         when(jsonObj.getJavaType()).thenReturn((Class<?>) Date.class);
//         when(converter.isSimpleTypeConversionSupported(Date.class, Date.class)).thenReturn(false);
//         when(converter.isConversionSupportedFor(Long.class, Date.class)).thenReturn(true);
//         when(converter.convert(1622548800000L, Date.class)).thenReturn(now);
//         when(jsonObj.setFinishedTarget(now, true)).thenReturn(now);
//         Object result = resolver.createInstance(jsonObj);
//         assertSame(now, result);
//         verify(converter).isConversionSupportedFor(Long.class, Date.class);
//         verify(converter).convert(1622548800000L, Date.class);
//         verify(jsonObj).setFinishedTarget(now, true);
//     }

//     @Test
//     @DisplayName("Converter conversion throws – method continues to fallback")
//     void createInstance_ConverterConversionThrows() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.isEmpty()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(true);
//         when(jsonObj.getValue()).thenReturn("bad");
//         when(jsonObj.getJavaType()).thenReturn((Class<?>) Date.class);
//         when(converter.isSimpleTypeConversionSupported(Date.class, Date.class)).thenReturn(false);
//         when(converter.isConversionSupportedFor(String.class, Date.class)).thenReturn(true);
//         when(converter.convert(any(), eq(Date.class))).thenThrow(new RuntimeException("bad conversion"));
//         Object result = resolver.createInstance(jsonObj);
//         assertNull(result, "When conversion throws, the method should fall back and ultimately return null");
//         verify(converter).convert("bad", Date.class);
//     }

//     @Test
//     @DisplayName("Array creation branch returns a newly created array")
//     void createInstance_ArrayCreation() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.isEmpty()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         when(jsonObj.getJavaType()).thenReturn((Class<?>) int[].class);
//         when(jsonObj.setTarget(any())).thenAnswer(i -> i.getArgument(0));
//         Object result = resolver.createInstance(jsonObj);
//         assertTrue(result instanceof int[], "Result should be an int[] array");
//         // The exact length is not important; we only verify that setTarget was called.
//         verify(jsonObj).setTarget(any(int[].class));
//     }

//     @Test
//     @DisplayName("Fallback creation returns a new CustomPojo instance")
//     void createInstance_FallbackCreation() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.isEmpty()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         when(jsonObj.getJavaType()).thenReturn((Class<?>) CustomPojo.class);
//         when(jsonObj.setTarget(any())).thenAnswer(i -> i.getArgument(0));
//         Object result = resolver.createInstance(jsonObj);
//         assertTrue(result instanceof CustomPojo, "Fallback should produce a CustomPojo instance");
//         verify(jsonObj).setTarget(any(CustomPojo.class));
//     }
}