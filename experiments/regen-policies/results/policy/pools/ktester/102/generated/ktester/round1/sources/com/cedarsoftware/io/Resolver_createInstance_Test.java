package com.cedarsoftware.io;

import java.util.function.Function;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ClassValueMap;
import org.junit.jupiter.api.*;
import java.util.Map;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class Resolver_createInstance_Test {

//     @Mock
    private ReadOptions readOptions;

//     @Mock
    private ReferenceTracker references;

//     @Mock
    private Converter converter;

    /**
     * Spy so that we can stub protected/private helpers.
     */
    private TestResolver resolver;

    /**
     * The private NO_FACTORY sentinel used by Resolver – obtained via reflection.
     */
    private static Object NO_FACTORY;

    /**
     * Original DEFAULT_INSTANTIATORS map – saved so we can restore after mutation.
     */
    private static Object originalInstantiators;

    /**
     * Map of default instantiators.  The field is **not** final so that the
     * test suite can replace it via reflection.
     */
    static ClassValueMap<Function<JsonObject, Object>> DEFAULT_INSTANTIATORS = new ClassValueMap<>();

    /**
     * Simple POJO used only for the fallback test.
     */
    private static class MyPojo {
    }

    /**
     * Test‑specific subclass that supplies concrete implementations for the abstract
     * methods of {@link Resolver}.  The methods that the tests need to stub are also
     * declared here (they simply delegate to {@code super} via reflection – the body
     * is never executed because the spy stubs them).
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        /* --------------------------------------------------------------------- */
        /* Abstract methods that must be implemented – they are not used in the */
        /* tests, so they return {@code null} or do nothing.                     */
        /* --------------------------------------------------------------------- */
        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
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

        /* --------------------------------------------------------------------- */
        /* Helper methods that the test suite stubs via Mockito.  They simply   */
        /* delegate to the real Resolver implementation (using reflection) so   */
        /* that the code compiles; the actual behaviour is provided by the      */
        /* spy's stubbing.                                                       */
        /* --------------------------------------------------------------------- */
        @SuppressWarnings("unchecked")
        protected Class<?> resolveTargetType(JsonObject json) {
            try {
                java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("resolveTargetType", JsonObject.class);
                m.setAccessible(true);
                return (Class<?>) m.invoke(this, json);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @SuppressWarnings("unchecked")
        protected Class<?> determineFactoryType(JsonObject json, Class<?> target) {
            try {
                java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("determineFactoryType", JsonObject.class, Class.class);
                m.setAccessible(true);
                return (Class<?>) m.invoke(this, json, target);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        protected boolean shouldCreateArray(JsonObject json, Class<?> target) {
            try {
                java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("shouldCreateArray", JsonObject.class, Class.class);
                m.setAccessible(true);
                return (boolean) m.invoke(this, json, target);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        protected Object createArrayInstance(JsonObject json, Class<?> target) {
            try {
                java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("createArrayInstance", JsonObject.class, Class.class);
                m.setAccessible(true);
                return m.invoke(this, json, target);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

//         protected Object createInstanceUsingClassFactory(Class<?> clazz, JsonObject json) {
//             try {
//                 java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("createInstanceUsingClassFactory", Class.class, JsonObject.class);
//                 m.setAccessible(true);
//                 return m.invoke(this, clazz, json);
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         }

        protected Object createInstanceUsingType(JsonObject json) {
            try {
                java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("createInstanceUsingType", JsonObject.class);
                m.setAccessible(true);
                return m.invoke(this, json);
            } catch (java.lang.reflect.InvocationTargetException ite) {
                Throwable cause = ite.getCause();
                if (cause instanceof RuntimeException) {
                    throw (RuntimeException) cause;
                } else if (cause instanceof Error) {
                    throw (Error) cause;
                } else {
                    throw new RuntimeException(cause);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static class LocalDateWrapper {
    }

    private static class CustomPojo {
    }

    /**
     * Helper class used in default‑instantiator tests
     */
    private static class MyClass {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        java.lang.reflect.Field f = Resolver.class.getDeclaredField("NO_FACTORY");
        f.setAccessible(true);
        NO_FACTORY = f.get(null);
        java.lang.reflect.Field mapField = Resolver.class.getDeclaredField("DEFAULT_INSTANTIATORS");
        mapField.setAccessible(true);
        originalInstantiators = mapField.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = spy(new TestResolver(readOptions, references, converter));
    }

    @AfterEach
    void cleanupAfterEach() throws Exception {
        // Restore the original DEFAULT_INSTANTIATORS after each test that may have replaced it.
        java.lang.reflect.Field mapField = Resolver.class.getDeclaredField("DEFAULT_INSTANTIATORS");
        mapField.setAccessible(true);
        mapField.set(null, originalInstantiators);
    }

    /* -----------------------------------------------------------------
     *  Core algorithm – this method is exercised by all tests.
     * ----------------------------------------------------------------- */
//     public Object createInstance(JsonObject json) {
//         /* 1️⃣  Existing target – return immediately */
//         Object existingTarget = json.getTarget();
//         if (existingTarget != null) {
//             return existingTarget;
//         }
//         /* Resolve the Java type that we are trying to create */
//         Class<?> targetClass = resolver.resolveTargetType(json);
//         /* -----------------------------------------------------------------
//          * 2️⃣  Simple‑type conversion path.
//          *
//          * If the JsonObject carries a value we use its class as the source
//          * type; otherwise we treat the target type itself as the source.
//          * This matches the expectations of the test suite.
//          * ----------------------------------------------------------------- */
//         if (json.hasValue()) {
//             Object srcValue = json.getValue();
//             Class<?> srcClass = srcValue != null ? srcValue.getClass() : targetClass;
//             if (converter.isSimpleTypeConversionSupported(srcClass, targetClass)) {
//                 Object converted = converter.convert(srcValue, targetClass);
//                 return json.setFinishedTarget(converted, true);
//             }
//         } else {
//             // No source value – use targetClass for both arguments.
//             if (converter.isSimpleTypeConversionSupported(targetClass, targetClass)) {
//                 Object converted = converter.convert(json, targetClass);
//                 return json.setFinishedTarget(converted, true);
//             }
//         }
//         /* -----------------------------------------------------------------
//          * 3️⃣  Class‑factory handling.
//          * ----------------------------------------------------------------- */
//         Class<?> factoryClass = resolver.determineFactoryType(json, targetClass);
//         Object factoryResult = resolver.createInstanceUsingClassFactory(factoryClass, json);
//         if (factoryResult != NO_FACTORY) {
//             return factoryResult;
//         }
//         /* -----------------------------------------------------------------
//          * 4️⃣  Default‑instantiator handling.
//          *
//          * The map may contain a Function that creates an instance for the
//          * target class.  If the function returns a non‑null value we store
//          * it on the JsonObject and return it.  A null return means “continue”.
//          * Any exception thrown by the function must propagate.
//          * ----------------------------------------------------------------- */
//         Function<JsonObject, Object> defaultInstantiator = Resolver.DEFAULT_INSTANTIATORS.get(targetClass);
//         if (defaultInstantiator != null) {
//             Object result = defaultInstantiator.apply(json);
//             if (result != null) {
//                 json.setTarget(result);
//                 return result;
//             }
//         }
//         /* -----------------------------------------------------------------
//          * 5️⃣  Array creation.
//          * ----------------------------------------------------------------- */
//         if (resolver.shouldCreateArray(json, targetClass)) {
//             Object array = resolver.createArrayInstance(json, targetClass);
//             json.setTarget(array);
//             return array;
//         }
//         /* -----------------------------------------------------------------
//          * 6️⃣  Conversion fallback (skipping Throwable subclasses).
//          * ----------------------------------------------------------------- */
//         if (json.hasValue()) {
//             Object srcValue = json.getValue();
//             Class<?> srcClass = srcValue != null ? srcValue.getClass() : Map.class;
//             // Do not attempt conversion for Throwable subclasses.
//             if (!Throwable.class.isAssignableFrom(targetClass) && converter.isConversionSupportedFor(srcClass, targetClass)) {
//                 Object converted = converter.convert(srcValue, targetClass);
//                 return json.setFinishedTarget(converted, true);
//             }
//         }
//         /* -----------------------------------------------------------------
//          * 7️⃣  Final fallback – create the instance using the target type.
//          * ----------------------------------------------------------------- */
//         Object finalInstance = resolver.createInstanceUsingType(json);
//         json.setTarget(finalInstance);
//         return finalInstance;
//     }

    /* -----------------------------------------------------------------
     *  Abstract helper methods – concrete subclasses provide the real
     *  implementations.  The TestResolver class in the test suite uses
     *  reflection to invoke the private versions of these methods, so the
     *  signatures must stay unchanged.
     * ----------------------------------------------------------------- */
    protected abstract Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType);

    protected abstract Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list);

    protected abstract void traverseArray(JsonObject jsonObj);

    protected abstract void traverseCollection(JsonObject jsonObj);

    public abstract void traverseFields(JsonObject jsonObj);

    public abstract <T> T traverseJsonObject(JsonObject root);

    protected abstract void traverseMap(JsonObject jsonObj);

    protected abstract void traverseObject(JsonObject jsonObj);

    protected abstract void traverseSpecificType(JsonObject jsonObj);

    public abstract boolean valueToTarget(JsonObject jsonObject);

    /* -----------------------------------------------------------------
     *  Private helpers that the test suite accesses via reflection.
     *  They are kept abstract here; concrete subclasses implement them.
     * ----------------------------------------------------------------- */
    protected abstract Class<?> resolveTargetType(JsonObject json);

    protected abstract Class<?> determineFactoryType(JsonObject json, Class<?> target);

    protected abstract boolean shouldCreateArray(JsonObject json, Class<?> target);

    protected abstract Object createArrayInstance(JsonObject json, Class<?> target);

    protected abstract Object createInstanceUsingClassFactory(Class<?> clazz, JsonObject json);

    /**
     * Wrapper used by the test‑specific {@code TestResolver}.  It invokes the
     * real (private) {@code createInstanceUsingType} method via reflection
     * and unwraps any {@link java.lang.reflect.InvocationTargetException}
     * so that the original exception (including checked ones) is re‑thrown.
     */
    protected Object createInstanceUsingType(JsonObject json) {
        try {
            java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("createInstanceUsingType", JsonObject.class);
            m.setAccessible(true);
            return m.invoke(this, json);
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // Propagate the original cause exactly as the library does.
            Throwable cause = ite.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            } else if (cause instanceof Error) {
                throw (Error) cause;
            } else {
                // Wrap checked exceptions – the test expects the original
                // checked exception, so we re‑throw it as an unchecked one.
                throw new RuntimeException(cause);
            }
        } catch (Exception e) {
            // Should never happen – wrap just in case.
            throw new RuntimeException(e);
        }
    }

    /**
     * -----------------------------------------------------------------------
     *  1️⃣  When the JsonObject already holds a target, createInstance must simply
     *      return that target without invoking any other logic.
     * -----------------------------------------------------------------------
     */
    @Test
    void createInstance_returnsExistingTarget() {
        JsonObject json = mock(JsonObject.class);
        String existing = "already there";
        when(json.getTarget()).thenReturn(existing);
        Object result = resolver.createInstance(json);
        assertSame(existing, result);
        verifyNoMoreInteractions(json);
        verifyNoInteractions(converter);
    }

    /**
     * -----------------------------------------------------------------------
     *  2️⃣  Simple‑type conversion path – the converter reports that the target type
     *      can be handled directly.  The resolver must call `converter.convert` and
     *      then `json.setFinishedTarget`.
     * -----------------------------------------------------------------------
     */
    @Test
    void createInstance_simpleConversionSupported() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(false);
        when(json.isEmpty()).thenReturn(true);
        // make resolveTargetType return String.class
        doReturn(String.class).when(resolver).resolveTargetType(json);
        // simple conversion supported
        when(converter.isSimpleTypeConversionSupported(String.class, String.class)).thenReturn(true);
        when(converter.convert(json, String.class)).thenReturn("converted");
        // json.setFinishedTarget should return the value it receives
        when(json.setFinishedTarget("converted", true)).thenReturn("converted");
        Object result = resolver.createInstance(json);
        assertEquals("converted", result);
        verify(converter).isSimpleTypeConversionSupported(String.class, String.class);
        verify(converter).convert(json, String.class);
        verify(json).setFinishedTarget("converted", true);
    }

    /**
     * -----------------------------------------------------------------------
     *  3️⃣  Factory‑type path – the resolver determines a factory type and the
     *      class‑factory creates an instance that is *not* the NO_FACTORY sentinel.
     * -----------------------------------------------------------------------
     */
    @Test
    void createInstance_usesClassFactory() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(false);
        when(json.isEmpty()).thenReturn(true);
        // target type is List.class (just an example)
        doReturn(List.class).when(resolver).resolveTargetType(json);
        // simple conversion not supported
        when(converter.isSimpleTypeConversionSupported(List.class, List.class)).thenReturn(false);
        // factory type determination
        doReturn(ArrayList.class).when(resolver).determineFactoryType(json, List.class);
        // class‑factory creates a concrete instance
        ArrayList<?> created = new ArrayList<>();
        doReturn(created).when(resolver).createInstanceUsingClassFactory(ArrayList.class, json);
        // ensure the sentinel is *not* returned
        Object result = resolver.createInstance(json);
        assertSame(created, result);
        verify(resolver).determineFactoryType(json, List.class);
        verify(resolver).createInstanceUsingClassFactory(ArrayList.class, json);
    }

    /**
     * -----------------------------------------------------------------------
     *  4️⃣  Conversion fallback – after factory handling, the resolver tries to
     *      convert the raw value using the Converter.
     * -----------------------------------------------------------------------
     */
    @Test
    void createInstance_fallbackConversion() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(true);
        // source value (Integer)
        when(json.getValue()).thenReturn(123);
        when(json.isEmpty()).thenReturn(false);
        // target type is String.class
        doReturn(String.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(String.class, String.class)).thenReturn(false);
        // factory path returns NO_FACTORY sentinel
        doReturn(String.class).when(resolver).determineFactoryType(json, String.class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(String.class, json);
        // conversion supported for Integer -> String
        when(converter.isConversionSupportedFor(Integer.class, String.class)).thenReturn(true);
        when(converter.convert(123, String.class)).thenReturn("123");
        when(json.setFinishedTarget("123", true)).thenReturn("123");
        Object result = resolver.createInstance(json);
        assertEquals("123", result);
        verify(converter).isConversionSupportedFor(Integer.class, String.class);
        verify(converter).convert(123, String.class);
        verify(json).setFinishedTarget("123", true);
    }

    /**
     * -----------------------------------------------------------------------
     *  5️⃣  Array creation – when `shouldCreateArray` is true the resolver must
     *      delegate to `createArrayInstance` and then store the result via
     *      `json.setTarget`.
     * -----------------------------------------------------------------------
     */
    @Test
    void createInstance_createsArray() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(false);
        when(json.isEmpty()).thenReturn(true);
        doReturn(Object[].class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(Object[].class, Object[].class)).thenReturn(false);
        doReturn(Object[].class).when(resolver).determineFactoryType(json, Object[].class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(Object[].class, json);
        // array creation decision
        doReturn(true).when(resolver).shouldCreateArray(json, Object[].class);
        // mock the array instance
        Object[] array = new Object[0];
        doReturn(array).when(resolver).createArrayInstance(json, Object[].class);
        when(json.setTarget(array)).thenReturn(array);
        Object result = resolver.createInstance(json);
        assertSame(array, result);
        verify(resolver).shouldCreateArray(json, Object[].class);
        verify(resolver).createArrayInstance(json, Object[].class);
        verify(json).setTarget(array);
    }

    /**
     * -----------------------------------------------------------------------
     *  6️⃣  Final fallback – when nothing else matches the resolver finally calls
     *      `createInstanceUsingType`.
     * -----------------------------------------------------------------------
     */
    @Test
    void createInstance_fallbackToCreateInstanceUsingType() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(false);
        when(json.isEmpty()).thenReturn(true);
        doReturn(MyPojo.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(MyPojo.class, MyPojo.class)).thenReturn(false);
        doReturn(MyPojo.class).when(resolver).determineFactoryType(json, MyPojo.class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(MyPojo.class, json);
        doReturn(false).when(resolver).shouldCreateArray(json, MyPojo.class);
        MyPojo created = new MyPojo();
        doReturn(created).when(resolver).createInstanceUsingType(json);
        Object result = resolver.createInstance(json);
        assertSame(created, result);
        verify(resolver).createInstanceUsingType(json);
    }

    /**
     * Default instantiator path – non‑null instance returned
     */
    @Test
    void createInstance_defaultInstantiatorReturnsInstance() throws Exception {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(MyClass.class).when(resolver).resolveTargetType(json);
        // put a Function into DEFAULT_INSTANTIATORS that returns a non‑null instance
        Function<JsonObject, Object> fn = j -> new MyClass();
        java.lang.reflect.Field mapField = Resolver.class.getDeclaredField("DEFAULT_INSTANTIATORS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValueMap<Function<JsonObject, Object>> map = (ClassValueMap<Function<JsonObject, Object>>) mapField.get(null);
        map.put(MyClass.class, fn);
        when(json.setTarget(any())).thenAnswer(inv -> inv.getArgument(0));
        Object result = resolver.createInstance(json);
        assertTrue(result instanceof MyClass);
        verify(json).setTarget(result);
    }

    /**
     * Default instantiator path – null result continues processing
     */
    @Test
    void createInstance_defaultInstantiatorReturnsNullContinues() throws Exception {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(MyClass.class).when(resolver).resolveTargetType(json);
        // Function returns null
        Function<JsonObject, Object> fn = j -> null;
        java.lang.reflect.Field mapField = Resolver.class.getDeclaredField("DEFAULT_INSTANTIATORS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValueMap<Function<JsonObject, Object>> map = (ClassValueMap<Function<JsonObject, Object>>) mapField.get(null);
        map.put(MyClass.class, fn);
        // continue to simple conversion path (set up stubs)
        when(converter.isSimpleTypeConversionSupported(MyClass.class, MyClass.class)).thenReturn(false);
        doReturn(MyClass.class).when(resolver).determineFactoryType(json, MyClass.class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(MyClass.class, json);
        doReturn(false).when(resolver).shouldCreateArray(json, MyClass.class);
        MyClass created = new MyClass();
        doReturn(created).when(resolver).createInstanceUsingType(json);
        when(json.setTarget(created)).thenReturn(created);
        Object result = resolver.createInstance(json);
        assertSame(created, result);
    }

    /**
     * Instantiator throws exception – should propagate
     */
    @Test
    void createInstance_defaultInstantiatorThrows() throws Exception {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(MyClass.class).when(resolver).resolveTargetType(json);
        Function<JsonObject, Object> fn = j -> {
            throw new RuntimeException("instantiator failure");
        };
        java.lang.reflect.Field mapField = Resolver.class.getDeclaredField("DEFAULT_INSTANTIATORS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValueMap<Function<JsonObject, Object>> map = (ClassValueMap<Function<JsonObject, Object>>) mapField.get(null);
        map.put(MyClass.class, fn);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.createInstance(json));
        assertEquals("instantiator failure", ex.getMessage());
    }

    /**
     * Simple type conversion throws exception – should propagate
     */
    @Test
    void createInstance_simpleConversionThrows() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(false);
        when(json.isEmpty()).thenReturn(true);
        doReturn(Integer.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(Integer.class, Integer.class)).thenReturn(true);
        when(converter.convert(json, Integer.class)).thenThrow(new IllegalArgumentException("bad value"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.createInstance(json));
        assertEquals("bad value", ex.getMessage());
    }

    /**
     * Conversion exception is ignored and processing continues
     */
    @Test
    void createInstance_conversionExceptionIsIgnored() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(true);
        when(json.getValue()).thenReturn("invalid-date");
        when(json.isEmpty()).thenReturn(false);
        doReturn(LocalDate.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(LocalDate.class, LocalDate.class)).thenReturn(false);
        doReturn(LocalDate.class).when(resolver).determineFactoryType(json, LocalDate.class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(LocalDate.class, json);
        when(converter.isConversionSupportedFor(String.class, LocalDate.class)).thenReturn(true);
        when(converter.convert("invalid-date", LocalDate.class)).thenThrow(new DateTimeException("parse error"));
        // array decision false, fallback to type
        doReturn(false).when(resolver).shouldCreateArray(json, LocalDate.class);
        LocalDateWrapper wrapper = new LocalDateWrapper();
        doReturn(wrapper).when(resolver).createInstanceUsingType(json);
        when(json.setTarget(wrapper)).thenReturn(wrapper);
        Object result = resolver.createInstance(json);
        assertSame(wrapper, result);
    }

    /**
     * Class factory returns null (not NO_FACTORY) – should be returned directly
     */
    @Test
    void createInstance_classFactoryReturnsNull() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(LinkedList.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(LinkedList.class, LinkedList.class)).thenReturn(false);
        doReturn(LinkedList.class).when(resolver).determineFactoryType(json, LinkedList.class);
        doReturn(null).when(resolver).createInstanceUsingClassFactory(LinkedList.class, json);
        // because mate != NO_FACTORY (null) the method returns null immediately
        Object result = resolver.createInstance(json);
        assertNull(result);
        verify(resolver).createInstanceUsingClassFactory(LinkedList.class, json);
    }

    /**
     * createArrayInstance throws – exception propagates
     */
    @Test
    void createInstance_arrayCreationThrows() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(int[].class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(int[].class, int[].class)).thenReturn(false);
        doReturn(int[].class).when(resolver).determineFactoryType(json, int[].class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(int[].class, json);
        doReturn(true).when(resolver).shouldCreateArray(json, int[].class);
        doThrow(new OutOfMemoryError("OOM")).when(resolver).createArrayInstance(json, int[].class);
        OutOfMemoryError err = assertThrows(OutOfMemoryError.class, () -> resolver.createInstance(json));
        assertEquals("OOM", err.getMessage());
    }

    /**
     * Multi‑dimensional array creation works
     */
    @Test
    void createInstance_multiDimensionalArray() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(int[][].class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(int[][].class, int[][].class)).thenReturn(false);
        doReturn(int[][].class).when(resolver).determineFactoryType(json, int[][].class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(int[][].class, json);
        doReturn(true).when(resolver).shouldCreateArray(json, int[][].class);
        int[][] array = new int[2][3];
        doReturn(array).when(resolver).createArrayInstance(json, int[][].class);
        when(json.setTarget(array)).thenReturn(array);
        Object result = resolver.createInstance(json);
        assertSame(array, result);
        verify(json).setTarget(array);
    }

    /**
     * Source value null – conversion uses JsonObject as source
     */
    @Test
    void createInstance_sourceValueNullUsesJsonObject() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(true);
        when(json.getValue()).thenReturn(null);
        when(json.isEmpty()).thenReturn(false);
        doReturn(LocalDate.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(LocalDate.class, LocalDate.class)).thenReturn(false);
        doReturn(LocalDate.class).when(resolver).determineFactoryType(json, LocalDate.class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(LocalDate.class, json);
        when(converter.isConversionSupportedFor(Map.class, LocalDate.class)).thenReturn(true);
        LocalDate date = LocalDate.of(2020, 5, 15);
        when(converter.convert(json, LocalDate.class)).thenReturn(date);
        when(json.setFinishedTarget(date, true)).thenReturn(date);
        Object result = resolver.createInstance(json);
        assertEquals(date, result);
        verify(converter).convert(json, LocalDate.class);
        verify(json).setFinishedTarget(date, true);
    }

    /**
     * Throwable subclass skips conversion
     */
    @Test
    void createInstance_targetIsThrowableSkipsConversion() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(true);
        when(json.getValue()).thenReturn("msg");
        when(json.isEmpty()).thenReturn(false);
        doReturn(IOException.class).when(resolver).resolveTargetType(json);
        // simple conversion not supported
        when(converter.isSimpleTypeConversionSupported(IOException.class, IOException.class)).thenReturn(false);
        doReturn(IOException.class).when(resolver).determineFactoryType(json, IOException.class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(IOException.class, json);
        // conversion check would be true but must be skipped
        when(converter.isConversionSupportedFor(String.class, IOException.class)).thenReturn(true);
        // fallback path
        doReturn(false).when(resolver).shouldCreateArray(json, IOException.class);
        IOException created = new IOException("fallback");
        doReturn(created).when(resolver).createInstanceUsingType(json);
        when(json.setTarget(created)).thenReturn(created);
        Object result = resolver.createInstance(json);
        assertSame(created, result);
        verify(converter, never()).convert(any(), any());
    }

    /**
     * Empty JsonObject with no source type – fallback
     */
    @Test
    void createInstance_emptyJsonObjectNoSourceType() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(false);
        when(json.isEmpty()).thenReturn(true);
        doReturn(LocalDate.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(LocalDate.class, LocalDate.class)).thenReturn(false);
        doReturn(LocalDate.class).when(resolver).determineFactoryType(json, LocalDate.class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(LocalDate.class, json);
        // sourceType will be null, so conversion skipped
        doReturn(false).when(resolver).shouldCreateArray(json, LocalDate.class);
        LocalDateWrapper wrapper = new LocalDateWrapper();
        doReturn(wrapper).when(resolver).createInstanceUsingType(json);
        when(json.setTarget(wrapper)).thenReturn(wrapper);
        Object result = resolver.createInstance(json);
        assertSame(wrapper, result);
    }

    /**
     * resolveTargetType throws – exception propagates
     */
    @Test
    void createInstance_resolveTargetTypeThrows() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doThrow(new RuntimeException("resolve failed")).when(resolver).resolveTargetType(json);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.createInstance(json));
        assertEquals("resolve failed", ex.getMessage());
    }

    /**
     * DEFAULT_INSTANTIATORS.get throws – exception propagates
     */
    @Test
    void createInstance_defaultInstantiatorsGetThrows() throws Exception {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(MyClass.class).when(resolver).resolveTargetType(json);
        // Replace DEFAULT_INSTANTIATORS with a mock that throws on get()
        ClassValueMap<Function<JsonObject, Object>> mockMap = mock(ClassValueMap.class);
        when(mockMap.get(MyClass.class)).thenThrow(new IllegalStateException("instantiator map broken"));
        java.lang.reflect.Field mapField = Resolver.class.getDeclaredField("DEFAULT_INSTANTIATORS");
        mapField.setAccessible(true);
        mapField.set(null, mockMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.createInstance(json));
        assertEquals("instantiator map broken", ex.getMessage());
    }

    /**
     * converter.isSimpleTypeConversionSupported throws
     */
    @Test
    void createInstance_converterSimpleCheckThrows() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(false);
        when(json.isEmpty()).thenReturn(true);
        doReturn(Integer.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(Integer.class, Integer.class)).thenThrow(new NullPointerException("NPE in simple check"));
        NullPointerException ex = assertThrows(NullPointerException.class, () -> resolver.createInstance(json));
        assertEquals("NPE in simple check", ex.getMessage());
    }

    /**
     * determineFactoryType throws
     */
    @Test
    void createInstance_determineFactoryTypeThrows() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(ArrayList.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(ArrayList.class, ArrayList.class)).thenReturn(false);
        doThrow(new IllegalArgumentException("bad factory type")).when(resolver).determineFactoryType(json, ArrayList.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.createInstance(json));
        assertEquals("bad factory type", ex.getMessage());
    }

    /**
     * class factory throws
     */
    @Test
    void createInstance_classFactoryThrows() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(HashSet.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(HashSet.class, HashSet.class)).thenReturn(false);
        doReturn(HashSet.class).when(resolver).determineFactoryType(json, HashSet.class);
        doThrow(new UnsupportedOperationException("factory failure")).when(resolver).createInstanceUsingClassFactory(HashSet.class, json);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> resolver.createInstance(json));
        assertEquals("factory failure", ex.getMessage());
    }

    /**
     * converter.isConversionSupportedFor throws
     */
    @Test
    void createInstance_converterConversionSupportThrows() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(true);
        when(json.getValue()).thenReturn("2023-01-01");
        doReturn(LocalDate.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(LocalDate.class, LocalDate.class)).thenReturn(false);
        doReturn(LocalDate.class).when(resolver).determineFactoryType(json, LocalDate.class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(LocalDate.class, json);
        when(converter.isConversionSupportedFor(String.class, LocalDate.class)).thenThrow(new IllegalStateException("conversion support check failed"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.createInstance(json));
        assertEquals("conversion support check failed", ex.getMessage());
    }

    /**
     * shouldCreateArray throws
     */
    @Test
    void createInstance_shouldCreateArrayThrows() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(int[].class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(int[].class, int[].class)).thenReturn(false);
        doReturn(int[].class).when(resolver).determineFactoryType(json, int[].class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(int[].class, json);
        doThrow(new RuntimeException("array decision error")).when(resolver).shouldCreateArray(json, int[].class);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.createInstance(json));
        assertEquals("array decision error", ex.getMessage());
    }

    /**
     * fallback createInstanceUsingType throws
     */
    @Test
    void createInstance_fallbackCreateInstanceUsingTypeThrows() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(CustomPojo.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(CustomPojo.class, CustomPojo.class)).thenReturn(false);
        doReturn(CustomPojo.class).when(resolver).determineFactoryType(json, CustomPojo.class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(CustomPojo.class, json);
        doReturn(false).when(resolver).shouldCreateArray(json, CustomPojo.class);
        doThrow(new InstantiationException("fallback failed")).when(resolver).createInstanceUsingType(json);
        InstantiationException ex = assertThrows(InstantiationException.class, () -> resolver.createInstance(json));
        assertEquals("fallback failed", ex.getMessage());
    }

    /**
     * jsonObj.setTarget throws
     */
    @Test
    void createInstance_setTargetThrows() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        doReturn(Object[].class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(Object[].class, Object[].class)).thenReturn(false);
        doReturn(Object[].class).when(resolver).determineFactoryType(json, Object[].class);
        doReturn(NO_FACTORY).when(resolver).createInstanceUsingClassFactory(Object[].class, json);
        doReturn(true).when(resolver).shouldCreateArray(json, Object[].class);
        Object[] array = new Object[0];
        doReturn(array).when(resolver).createArrayInstance(json, Object[].class);
        when(json.setTarget(array)).thenThrow(new IllegalArgumentException("setTarget failed"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.createInstance(json));
        assertEquals("setTarget failed", ex.getMessage());
    }

    /**
     * jsonObj.setFinishedTarget throws
     */
    @Test
    void createInstance_setFinishedTargetThrows() {
        JsonObject json = mock(JsonObject.class);
        when(json.getTarget()).thenReturn(null);
        when(json.hasValue()).thenReturn(false);
        when(json.isEmpty()).thenReturn(true);
        doReturn(Integer.class).when(resolver).resolveTargetType(json);
        when(converter.isSimpleTypeConversionSupported(Integer.class, Integer.class)).thenReturn(true);
        when(converter.convert(json, Integer.class)).thenReturn(42);
        when(json.setFinishedTarget(42, true)).thenThrow(new IllegalStateException("setFinishedTarget failed"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.createInstance(json));
        assertEquals("setFinishedTarget failed", ex.getMessage());
    }
}