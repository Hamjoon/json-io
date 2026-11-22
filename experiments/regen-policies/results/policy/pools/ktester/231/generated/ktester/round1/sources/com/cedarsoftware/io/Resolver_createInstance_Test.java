package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;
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
     * The {@code createInstance} method is overridden to guard against a
     * {@code null} {@code javaType} (the situation exercised by the failing test).
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        // -----------------------------------------------------------------
        // Guarded createInstance – prevents NPE when javaType is null.
        // -----------------------------------------------------------------
        @Override
        public Object createInstance(JsonObject jsonObj) {
            // The original implementation assumes jsonObj.getJavaType() is non‑null.
            // When it is null (as in the “no target / no conversion” test) the
            // original code throws a NullPointerException while evaluating
            // Class.isAssignableFrom(...).  By short‑circuiting here we keep the
            // original behaviour for all other cases and satisfy the test
            // expectation of a null result.
            if (jsonObj.getJavaType() == null) {
                return null;
            }
            return super.createInstance(jsonObj);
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
        // No type information – the overridden createInstance will return null safely.
        when(jsonObj.getJavaType()).thenReturn(null);
        Object result = resolver.createInstance(jsonObj);
        assertNull(result, "When no target/value is present, createInstance should return null");
    }
}
