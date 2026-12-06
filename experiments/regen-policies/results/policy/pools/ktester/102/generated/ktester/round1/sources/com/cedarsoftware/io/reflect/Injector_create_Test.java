package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.*;
import java.lang.invoke.VarHandle;

@ExtendWith(MockitoExtension.class)
class Injector_create_Test {

    /**
     * Simple POJO used as the injection target in the tests.
     */
    private static class Target {

        public int publicInt;

        private String privateString;

        // final field – not used for the happy‑path test
        public final double finalDouble = 0.0;
    }

    /**
     * Simple POJO used as the injection target.
     */
    private static class DummyTarget {

        public int publicIntField;

        public final int publicFinalInt = 0;

        private int privateInt;

        private final int privateFinalInt = 0;
    }

    /**
     * Helper to force the value of the private static final flag.
     */
    private static void setJdkFlag(boolean value) throws Exception {
        // Obtain a private lookup for the Injector class
        MethodHandles.Lookup privateLookup = MethodHandles.privateLookupIn(Injector.class, MethodHandles.lookup());
        // Find a VarHandle for the static final boolean field
        VarHandle flagHandle = privateLookup.findStaticVarHandle(Injector.class, "IS_JDK17_OR_HIGHER", boolean.class);
        // Update the flag
        flagHandle.set(value);
    }

    /**
     * Provides the {@link Field} objects used by the tests.
     */
    private static Field getField(String name) throws NoSuchFieldException {
        return DummyTarget.class.getDeclaredField(name);
    }

    /**
     * Verifies that {@code Injector.create(Field, String)} returns a non‑null
     * injector for a normal (non‑final, public) field and that the injector can
     * set a value on an instance of the target class.
     */
    @Test
    void testCreateInjectorForPublicField() throws Exception {
        // Arrange – obtain the public field "publicInt" from the Target class.
        Field field = Target.class.getDeclaredField("publicInt");
        String uniqueName = "uniquePublicInt";
        // Act – create the injector.
        Injector injector = Injector.create(field, uniqueName);
        // Assert – injector is created and its metadata matches expectations.
        assertNotNull(injector, "Injector should not be null for an accessible field");
        assertEquals("publicInt", injector.getName(), "Injector#getName should return the field name");
        assertEquals(uniqueName, injector.getUniqueFieldName(), "Injector#getUniqueFieldName should return the supplied unique name");
        assertEquals("publicInt", injector.getDisplayName(), "Injector#getDisplayName should default to the field name");
        // Use the injector to set a value and verify the target object reflects the change.
        Target target = new Target();
        injector.inject(target, 123);
        assertEquals(123, target.publicInt, "Injector should have set the field value correctly");
    }

    /**
     * Verifies that the method throws a {@link NullPointerException} when a
     * {@code null} field is supplied. The implementation accesses {@code field.isAccessible()}
     * without a null‑check, so a NPE is the expected behaviour.
     */
    @Test
    void testCreateInjectorWithNullField() {
        assertThrows(NullPointerException.class, () -> Injector.create(null, "anyName"), "Calling create with a null Field should throw NullPointerException");
    }

    /**
     * Verifies that a private field can be made accessible and injected.
     * The method under test always attempts {@code field.setAccessible(true)}.
     */
    @Test
    void testCreateInjectorForPrivateField() throws Exception {
        // Arrange – obtain the private field "privateString".
        Field field = Target.class.getDeclaredField("privateString");
        String uniqueName = "uniquePrivateString";
        // Act – create the injector (the method will call setAccessible internally).
        Injector injector = Injector.create(field, uniqueName);
        // Assert – injector is not null and can set the private field.
        assertNotNull(injector, "Injector should be created for a private field after making it accessible");
        Target target = new Target();
        injector.inject(target, "hello");
        // Use reflection to read back the private field for verification.
        field.setAccessible(true);
        Object actual = field.get(target);
        assertEquals("hello", actual, "Injector should have set the private field value correctly");
    }

    /* -------------------------------------------------------------
       2.  Accessible, final field – removal succeeds (JDK < 17)
       ------------------------------------------------------------- */
    @Test
    void create_accessible_final_success() throws Exception {
        setJdkFlag(false);
        Field field = getField("publicFinalInt");
        field.setAccessible(true);
        // The code will try to clear the FINAL modifier via reflection.
        // No mocking needed – the reflective operation succeeds on the test JVM.
        Injector injector = Injector.create(field, "publicFinalInt");
        assertNotNull(injector, "Injector should be created after final‑modifier removal");
        assertEquals("publicFinalInt", injector.getName());
        DummyTarget target = new DummyTarget();
        injector.inject(target, 123);
        // The final field is changed via reflection; verify the new value.
        assertEquals(123, target.publicFinalInt);
    }

    /* -------------------------------------------------------------
       10.  Null field argument
       ------------------------------------------------------------- */
    @Test
    void create_null_field() {
        // flag value irrelevant – NPE occurs before flag is read
        assertThrows(NullPointerException.class, () -> Injector.create(null, "anyName"), "Passing a null Field should result in NullPointerException");
    }

    /* -------------------------------------------------------------
       11.  Inaccessible, final field – removal succeeds (JDK < 17)
       ------------------------------------------------------------- */
    @Test
    void create_inaccessible_setAccessible_success_final_JDK16() throws Exception {
        setJdkFlag(false);
        // private final
        Field field = getField("privateFinalInt");
        // field.isAccessible() will be false by default
        // No need to mock anything – the reflective removal of FINAL works on the test JVM.
        Injector injector = Injector.create(field, "privateFinalInt");
        assertNotNull(injector, "Injector should be created after final‑modifier removal");
        assertEquals("privateFinalInt", injector.getName());
        DummyTarget target = new DummyTarget();
        injector.inject(target, 777);
        field.setAccessible(true);
        assertEquals(777, field.getInt(target));
    }
}
