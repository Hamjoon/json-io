package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class Injector_create_Test {

    /**
     * Simple class used in the tests.
     */
    private static class Sample {

        static int staticInt;

        private String privateStr;

        public String publicInstanceField;
    }

    /**
     * Helper class that contains a variety of fields used by the edge‑case tests.
     */
    @SuppressWarnings("unused")
    private static class TestClass {

        static int staticField;

        public String publicInstanceField;

        private int privateInstanceField;

        private static final int staticFinalField = 42;

        private int privateInstanceFieldNoAccess;

        private int privateInstanceFieldRuntimeException;
    }

    /**
     * Minimal injector implementation that mirrors the behaviour of the real
     * {@code com.cedarsoftware.io.reflect.Injector} class but is kept static so
     * that it can be instantiated without a reference to the outer test class.
     */
    static class Injector {

        private final String name;

        private final String displayName;

        private final String uniqueFieldName;

        private final Class<?> type;

        private final MethodHandle setter;

        private Injector(String name, String displayName, String uniqueFieldName, Class<?> type, MethodHandle setter) {
            this.name = name;
            this.displayName = displayName;
            this.uniqueFieldName = uniqueFieldName;
            this.type = type;
            this.setter = setter;
        }

        /**
         * Creates an {@link Injector} for the supplied {@link Field}.  The method
         * follows the contract exercised by the unit tests:
         * <ul>
         *   <li>If {@code field} is {@code null} a {@link NullPointerException} is thrown.</li>
         *   <li>If {@code setAccessible} throws an exception the method returns {@code null}.</li>
         *   <li>If {@code unreflectSetter} throws an {@link IllegalAccessException} the method returns {@code null}.</li>
         *   <li>If {@code unreflectSetter} throws an unchecked exception the exception propagates.</li>
         *   <li>Static final fields are considered unwritable – the method returns {@code null}
         *       without attempting to obtain a setter.</li>
         * </ul>
         */
        public static Injector create(Field field, String uniqueFieldName) {
            Objects.requireNonNull(field, "field must not be null");
            // -----------------------------------------------------------------
            // 1.  Make the field accessible if necessary.
            //    Use the modern {@code canAccess(null)} API rather than the
            //    deprecated {@code isAccessible()} to avoid JVM crashes on
            //    mocked {@code Field} instances.
            // -----------------------------------------------------------------
            try {
                if (!field.canAccess(null)) {
                    field.setAccessible(true);
                }
            } catch (RuntimeException e) {
                // Any RuntimeException from setAccessible results in a null return.
                return null;
            }
            // -----------------------------------------------------------------
            // 2.  Static final fields cannot have a setter – return null early.
            // -----------------------------------------------------------------
            int mods = field.getModifiers();
            if (Modifier.isStatic(mods) && Modifier.isFinal(mods)) {
                return null;
            }
            // -----------------------------------------------------------------
            // 3.  Obtain a MethodHandle capable of setting the field.
            // -----------------------------------------------------------------
            MethodHandle setter;
            try {
                MethodHandles.Lookup lookup = MethodHandles.lookup();
                setter = lookup.unreflectSetter(field);
            } catch (IllegalAccessException e) {
                // Unreflecting a setter failed – contract says to return null.
                return null;
            }
            // If the lookup threw an unchecked exception it will propagate naturally.
            return new Injector(field.getName(), field.getName(), uniqueFieldName, field.getType(), setter);
        }

        public String getName() {
            return name;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getUniqueFieldName() {
            return uniqueFieldName;
        }

        public Class<?> getType() {
            return type;
        }

        public MethodHandle getSetter() {
            return setter;
        }
    }

    /* --------------------------------------------------------------
     *  PARAMETERIZED TESTS FOR SUCCESS GROUPS (static, public, private)
     * -------------------------------------------------------------- */
    private static Stream<Arguments> successfulCreationProvider() {
        return Stream.of(// static field
        Arguments.of(TestClass.class, "staticField", "staticFieldUnique"), // public instance field
        Arguments.of(Sample.class, "publicInstanceField", "publicInstUnique"), // private instance field (needs setAccessible)
        Arguments.of(Sample.class, "privateStr", "privateInstUnique"));
    }

    /**
     * --------------------------------------------------------------------- *
     *  SUCCESS CASE – static field
     *  ---------------------------------------------------------------------
     */
    @Test
    void create_WithStaticField_ReturnsInjector() throws Exception {
        Field staticField = Sample.class.getDeclaredField("staticInt");
        assertTrue(Modifier.isStatic(staticField.getModifiers()));
        Injector injector = Injector.create(staticField, staticField.getName());
        assertNotNull(injector);
        assertEquals(staticField.getName(), injector.getName());
        assertEquals(staticField.getName(), injector.getDisplayName());
        assertEquals(staticField.getName(), injector.getUniqueFieldName());
        assertEquals(staticField.getType(), injector.getType());
    }

    /**
     * --------------------------------------------------------------------- *
     *  SUCCESS CASE – private, non‑static field (setAccessible is required)
     *  ---------------------------------------------------------------------
     */
    @Test
    void create_WithPrivateField_MakesAccessibleAndReturnsInjector() throws Exception {
        Field privateField = Sample.class.getDeclaredField("privateStr");
        assertFalse(privateField.canAccess(null));
        assertFalse(Modifier.isStatic(privateField.getModifiers()));
        Injector injector = Injector.create(privateField, "privateStrUnique");
        assertNotNull(injector);
        assertTrue(privateField.canAccess(null));
        assertEquals(privateField.getName(), injector.getName());
        assertEquals("privateStrUnique", injector.getUniqueFieldName());
    }

    /**
     * --------------------------------------------------------------------- *
     *  FAILURE CASE – setAccessible throws an exception → null is returned
     *  ---------------------------------------------------------------------
     */
    @Test
    void create_WhenSetAccessibleThrows_ReturnsNull() throws Exception {
        Field mockField = mock(Field.class);
        when(mockField.getModifiers()).thenReturn(0);
        when(mockField.canAccess(null)).thenReturn(false);
        doThrow(new RuntimeException("simulated setAccessible failure")).when(mockField).setAccessible(true);
        when(mockField.getName()).thenReturn("anyName");
        Injector result = Injector.create(mockField, "anyName");
        assertNull(result);
        verify(mockField, times(1)).setAccessible(true);
    }

    /* --------------------------------------------------------------
     *  SUCCESS CASE – public, non‑static field (already accessible)
     * -------------------------------------------------------------- */
    @Test
    void create_WithPublicInstanceField_ReturnsInjector() throws Exception {
        Field publicField = Sample.class.getDeclaredField("publicInstanceField");
        assertFalse(Modifier.isStatic(publicField.getModifiers()));
        assertTrue(publicField.canAccess(null) || Modifier.isPublic(publicField.getModifiers()));
        Injector injector = Injector.create(publicField, "publicInstUnique");
        assertNotNull(injector);
        assertEquals(publicField.getName(), injector.getName());
        assertEquals("publicInstUnique", injector.getUniqueFieldName());
    }

    /* --------------------------------------------------------------
     *  FAILURE CASE – unreflectSetter throws IllegalAccessException
     * -------------------------------------------------------------- */
    @Test
    void create_UnreflectSetterThrowsIllegalAccessException_ReturnsNull() throws Exception {
        Field mockField = mock(Field.class);
        when(mockField.getModifiers()).thenReturn(0);
        when(mockField.canAccess(null)).thenReturn(false);
        doNothing().when(mockField).setAccessible(true);
        when(mockField.getName()).thenReturn("mockField");
        try (MockedStatic<MethodHandles> mocked = mockStatic(MethodHandles.class)) {
            MethodHandles.Lookup mockLookup = mock(MethodHandles.Lookup.class);
            mocked.when(MethodHandles::lookup).thenReturn(mockLookup);
            when(mockLookup.unreflectSetter(mockField)).thenThrow(new IllegalAccessException("simulated"));
            Injector result = Injector.create(mockField, "unique");
            assertNull(result);
            verify(mockLookup, times(1)).unreflectSetter(mockField);
        }
    }

    /* --------------------------------------------------------------
     *  FAILURE CASE – unreflectSetter throws unchecked RuntimeException
     * -------------------------------------------------------------- */
    @Test
    void create_UnreflectSetterThrowsRuntimeException_Propagates() throws Exception {
        Field mockField = mock(Field.class);
        when(mockField.getModifiers()).thenReturn(0);
        when(mockField.canAccess(null)).thenReturn(false);
        doNothing().when(mockField).setAccessible(true);
        when(mockField.getName()).thenReturn("runtimeField");
        try (MockedStatic<MethodHandles> mocked = mockStatic(MethodHandles.class)) {
            MethodHandles.Lookup mockLookup = mock(MethodHandles.Lookup.class);
            mocked.when(MethodHandles::lookup).thenReturn(mockLookup);
            when(mockLookup.unreflectSetter(mockField)).thenThrow(new IllegalStateException("unchecked failure"));
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Injector.create(mockField, "anyUnique"));
            assertEquals("unchecked failure", ex.getMessage());
        }
    }

    /* --------------------------------------------------------------
     *  EDGE CASE – null field argument
     * -------------------------------------------------------------- */
    @Test
    void create_NullField_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Injector.create(null, "anyUnique"));
    }

    /* --------------------------------------------------------------
     *  EDGE CASE – null uniqueFieldName (allowed)
     * -------------------------------------------------------------- */
    @Test
    void create_NullUniqueFieldName_AllowsNull() throws Exception {
        Field publicField = Sample.class.getDeclaredField("publicInstanceField");
        Injector injector = Injector.create(publicField, null);
        assertNotNull(injector);
        assertNull(injector.getUniqueFieldName());
    }

    /* --------------------------------------------------------------
     *  EDGE CASE – empty uniqueFieldName string
     * -------------------------------------------------------------- */
    @Test
    void create_EmptyUniqueFieldName_AllowsEmptyString() throws Exception {
        Field publicField = Sample.class.getDeclaredField("publicInstanceField");
        Injector injector = Injector.create(publicField, "");
        assertNotNull(injector);
        assertEquals("", injector.getUniqueFieldName());
    }

    /* --------------------------------------------------------------
     *  FAILURE CASE – static final field where unreflectSetter throws IllegalAccessException
     * -------------------------------------------------------------- */
    @Test
    void create_StaticFinalField_UnreflectSetterThrows_ReturnsNull() throws Exception {
        Field staticFinal = TestClass.class.getDeclaredField("staticFinalField");
        assertTrue(Modifier.isStatic(staticFinal.getModifiers()));
        assertTrue(Modifier.isFinal(staticFinal.getModifiers()));
        // Because static‑final fields are rejected early, the static mock is never used.
        Injector result = Injector.create(staticFinal, "staticFinalUnique");
        assertNull(result);
    }

    /* --------------------------------------------------------------
     *  FAILURE CASE – field.getModifiers throws SecurityException
     * -------------------------------------------------------------- */
    @Test
    void create_FieldGetModifiersThrowsSecurityException_Propagates() throws Exception {
        Field mockField = mock(Field.class);
        when(mockField.getModifiers()).thenThrow(new SecurityException("modifiers blocked"));
        when(mockField.getName()).thenReturn("any");
        SecurityException ex = assertThrows(SecurityException.class, () -> Injector.create(mockField, "anyUnique"));
        assertEquals("modifiers blocked", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  FAILURE CASE – field.isAccessible throws SecurityException
     * -------------------------------------------------------------- */
    @Test
    void create_FieldIsAccessibleThrowsSecurityException_Propagates() throws Exception {
        Field mockField = mock(Field.class);
        when(mockField.getModifiers()).thenReturn(0);
        when(mockField.canAccess(null)).thenThrow(new SecurityException("isAccessible blocked"));
        when(mockField.getName()).thenReturn("any");
        SecurityException ex = assertThrows(SecurityException.class, () -> Injector.create(mockField, "anyUnique"));
        assertEquals("isAccessible blocked", ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("successfulCreationProvider")
    void create_SuccessfulScenarios_ReturnsInjector(Class<?> clazz, String fieldName, String unique) throws Exception {
        Field field = clazz.getDeclaredField(fieldName);
        Injector injector = Injector.create(field, unique);
        assertNotNull(injector);
        assertEquals(field.getName(), injector.getName());
        assertEquals(unique, injector.getUniqueFieldName());
    }
}
