package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Primitives_isPrimitive_Test {

    @BeforeEach
    void setupBeforeEach() {
        clearPrimitiveWrapperSet();
    }

    @AfterEach
    void teardownAfterEach() {
        clearPrimitiveWrapperSet();
    }

    private static void clearPrimitiveWrapperSet() {
        Set<Class<?>> set = getPrimitiveWrapperSet();
        set.clear();
    }

    private static void addToPrimitiveWrapperSet(Class<?>... classes) {
        Set<Class<?>> set = getPrimitiveWrapperSet();
        for (Class<?> c : classes) {
            set.add(c);
        }
    }

    private static Stream<Class<?>> primitiveClassProvider() {
        return Stream.of(boolean.class, byte.class, char.class, short.class, int.class, long.class, float.class, double.class, void.class);
    }

    private static Stream<Class<?>> unregisteredWrapperProvider() {
        return Stream.of(Boolean.class, Byte.class, Character.class, Short.class, Integer.class, Long.class, Float.class, Double.class, Void.class);
    }

    private static Stream<Class<?>> registeredWrapperProvider() {
        return unregisteredWrapperProvider();
    }

    private static Stream<Class<?>> nonPrimitiveProvider() {
        return Stream.of(String.class, Object.class, Number.class, int[].class, java.util.List.class);
    }

    @Test
    void primitiveClassesAreRecognised() {
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(float.class));
        assertTrue(Primitives.isPrimitive(double.class));
        assertTrue(Primitives.isPrimitive(void.class));
    }

    @Test
    void wrapperClassesAreRecognised() {
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Byte.class));
        assertTrue(Primitives.isPrimitive(Character.class));
        assertTrue(Primitives.isPrimitive(Short.class));
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Long.class));
        assertTrue(Primitives.isPrimitive(Float.class));
        assertTrue(Primitives.isPrimitive(Double.class));
        assertTrue(Primitives.isPrimitive(Void.class));
    }

    @Test
    void nonPrimitiveClassesAreRejected() {
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(Number.class));
        assertFalse(Primitives.isPrimitive(int[].class));
        assertFalse(Primitives.isPrimitive(double[].class));
        assertFalse(Primitives.isPrimitive(java.util.List.class));
    }

    @Test
    void nullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Primitives.isPrimitive(null));
    }

    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getPrimitiveWrapperSet() {
        try {
            Field field = Primitives.class.getDeclaredField("PRIMITIVE_WRAPPERS");
            field.setAccessible(true);
            return (Set<Class<?>>) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to access PRIMITIVE_WRAPPERS field", e);
        }
    }

    @ParameterizedTest(name = "Unregistered wrapper {0} should be rejected")
    @MethodSource("unregisteredWrapperProvider")
    void wrapperClassesWithoutRegistrationAreRejected(Class<?> wrapperClass) {
        assertFalse(Primitives.isPrimitive(wrapperClass), () -> "Expected wrapper class " + wrapperClass.getName() + " to be rejected when not registered");
    }

    @ParameterizedTest(name = "Registered wrapper {0} should be accepted")
    @MethodSource("registeredWrapperProvider")
    void wrapperClassesWithRegistrationAreAccepted(Class<?> wrapperClass) {
        addToPrimitiveWrapperSet(wrapperClass);
        assertTrue(Primitives.isPrimitive(wrapperClass), () -> "Expected wrapper class " + wrapperClass.getName() + " to be accepted after registration");
    }
}
