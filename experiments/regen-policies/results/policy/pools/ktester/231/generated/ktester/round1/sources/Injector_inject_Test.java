package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.invoke.VarHandle;

@ExtendWith(MockitoExtension.class)
class Injector_inject_Test {

    private Target target;

    private Field nameField;

    private Field numberField;

    /**
     * Injector that uses a real MethodHandle (setter) for the `name` field.
     */
    private Injector nameInjector;

    /**
     * Injector that uses a real MethodHandle (setter) for the `number` field.
     */
    private Injector numberInjector;

    /**
     * Mocked MethodHandle used to provoke exceptional paths.
     */
    @Mock
    private MethodHandle mockHandle;

    /**
     * Simple POJO used as the injection target for the MethodHandle‑based tests.
     */
    public static class Target {

        public String name;

        public Integer number;
    }

    /**
     * Sample class used to verify VarHandle‑based injection (public boolean field).
     */
    public static class Sample {

        public boolean active;

        public Sample(boolean active) {
            this.active = active;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh target instance for each test.
        target = new Target();
        // Obtain reflective Field objects.
        nameField = Target.class.getField("name");
        numberField = Target.class.getField("number");
        // Build a MethodHandle that performs a direct field set for `name`.
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle nameSetter = lookup.unreflectSetter(nameField);
        nameInjector = new Injector(nameField, nameSetter, "uniqueName", "displayName");
        // Build a MethodHandle for the `number` field (Integer).
        MethodHandle numberSetter = lookup.unreflectSetter(numberField);
        numberInjector = new Injector(numberField, numberSetter, "uniqueNumber", "displayNumber");
    }

    /**
     * -----------------------------------------------------------------------
     *  Normal injection path – the MethodHandle successfully sets the field.
     * -----------------------------------------------------------------------
     */
    @Test
    void inject_SetsStringFieldSuccessfully() {
        // GIVEN
        String expected = "hello";
        // WHEN
        nameInjector.inject(target, expected);
        // THEN
        assertEquals(expected, target.name);
    }

    /**
     * -----------------------------------------------------------------------
     *  Null target object – should raise JsonIoException with an informative message.
     * -----------------------------------------------------------------------
     */
    @Test
    void inject_NullTarget_ThrowsJsonIoException() {
        // GIVEN
        String value = "doesn't matter";
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> nameInjector.inject(null, value));
        assertTrue(ex.getMessage().contains("Attempting to set field"));
        assertTrue(ex.getMessage().contains(nameInjector.getName()));
    }

    /**
     * -----------------------------------------------------------------------
     *  ClassCastException handling – the MethodHandle throws a ClassCastException,
     *  the code falls back to Converter.convert and retries the injection.
     * -----------------------------------------------------------------------
     */
    @Test
    void inject_ClassCastException_ConvertsAndInjects() {
        // GIVEN
        // The `number` field is Integer, we pass a String that can be converted.
        String stringValue = "42";
        // WHEN
        numberInjector.inject(target, stringValue);
        // THEN
        assertEquals(42, target.number);
    }

    /**
     * -----------------------------------------------------------------------
     *  MethodHandle throws a generic Throwable – the injector should wrap it in
     *  JsonIoException.
     * -----------------------------------------------------------------------
     */
    @Test
    void inject_MethodHandleThrowsOtherThrowable_WrappedInJsonIoException() throws Throwable {
        // GIVEN
        // Configure the mock to throw a RuntimeException when invoked.
        when(mockHandle.invoke(any(), any())).thenThrow(new RuntimeException("boom"));
        Injector problematicInjector = new Injector(nameField, mockHandle, "unique", "display");
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> problematicInjector.inject(target, "value"));
        assertTrue(ex.getMessage().contains("Unable to set field"));
        assertTrue(ex.getCause() instanceof RuntimeException);
        assertEquals("boom", ex.getCause().getMessage());
    }

    /**
     * -----------------------------------------------------------------------
     *  When the field is set via the fallback `Field.set` path (useFieldSet = true).
     *  This uses the private constructor; we obtain it via reflection because the
     *  public API does not expose this mode directly.
     * -----------------------------------------------------------------------
     */
    @Test
    void inject_UsesFieldSetWhenFlagTrue() throws Exception {
        // GIVEN
        // Obtain the private constructor that enables useFieldSet.
        java.lang.reflect.Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Field.class, String.class, String.class, boolean.class);
        ctor.setAccessible(true);
        Injector fieldSetInjector = ctor.newInstance(nameField, "uniqueFS", "displayFS", true);
        String expected = "fieldSet";
        // WHEN
        fieldSetInjector.inject(target, expected);
        // THEN
        assertEquals(expected, target.name);
    }

    // -----------------------------------------------------------------------
    @Test
    void inject_VarHandleInjectionSuccess_SetsBooleanField() throws Exception {
        // GIVEN
        // initial value = true
        Sample sample = new Sample(true);
        // public field
        Field activeField = Sample.class.getField("active");
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        // Obtain a VarHandle for the `active` field.
        VarHandle varHandle = lookup.findVarHandle(Sample.class, "active", boolean.class);
        // Build a dummy MethodHandle (won't be used because varHandle != null).
        MethodHandle dummyHandle = lookup.unreflectSetter(activeField);
        Injector varHandleInjector = new Injector(activeField, dummyHandle, "uniqueVar", "displayVar");
        // Inject the VarHandle into the private `varHandle` field via reflection.
        Field varHandleField = Injector.class.getDeclaredField("varHandle");
        varHandleField.setAccessible(true);
        varHandleField.set(varHandleInjector, varHandle);
        // Ensure the `useFieldSet` flag is false (default) so the VarHandle path is taken.
        Field useFieldSetField = Injector.class.getDeclaredField("useFieldSet");
        useFieldSetField.setAccessible(true);
        useFieldSetField.setBoolean(varHandleInjector, false);
        // WHEN
        // we want to set active = false
        varHandleInjector.inject(sample, false);
        // THEN
        assertFalse(sample.active, "The VarHandle injection should have set the field to false");
    }
}
