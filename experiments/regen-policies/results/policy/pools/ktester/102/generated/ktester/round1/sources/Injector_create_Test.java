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
        Field flag = Injector.class.getDeclaredField("IS_JDK17_OR_HIGHER");
        flag.setAccessible(true);
        // Remove the final modifier
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(flag, flag.getModifiers() & ~Modifier.FINAL);
        // Set the new value
        flag.setBoolean(null, value);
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
       1.  Accessible, non‑final field – happy path (JDK < 17)
       ------------------------------------------------------------- */
//     @Test
//     void create_accessible_nonfinal() throws Exception {
//         // simulate JDK 8‑16
//         setJdkFlag(false);
//         Field field = getField("publicIntField");
//         // already accessible
//         field.setAccessible(true);
//         // Mock MethodHandles.lookup().unreflectSetter(...)
//         try (MockedStatic<MethodHandles> mh = mockStatic(MethodHandles.class)) {
//             MethodHandles.Lookup mockLookup = mock(MethodHandles.Lookup.class);
//             mh.when(MethodHandles::lookup).thenReturn(mockLookup);
//             MethodHandle mockHandle = mock(MethodHandle.class);
//             when(mockLookup.unreflectSetter(field)).thenReturn(mockHandle);
//             Injector injector = Injector.create(field, "publicIntField");
//             assertNotNull(injector, "Injector should be created via MethodHandle");
//             assertEquals("publicIntField", injector.getName());
//             assertEquals("publicIntField", injector.getDisplayName());
//             DummyTarget target = new DummyTarget();
//             injector.inject(target, 42);
//             assertEquals(42, target.publicIntField);
//         }
//     }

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
       3.  Accessible, final field – removal fails (JDK < 17)
       ------------------------------------------------------------- */
//     @Test
//     void create_accessible_final_failure() throws Exception {
//         setJdkFlag(false);
//         Field field = getField("publicFinalInt");
//         field.setAccessible(true);
//         // Mock the internal "modifiers" field to throw when setInt()
//         try (MockedStatic<Field> fieldStatic = mockStatic(Field.class)) {
//             Field modifiersField = mock(Field.class);
//             fieldStatic.when(() -> Field.class.getDeclaredField("modifiers")).thenReturn(modifiersField);
//             doThrow(new IllegalAccessException("cannot modify")).when(modifiersField).setInt(any(Field.class), anyInt());
//             Injector injector = Injector.create(field, "publicFinalInt");
//             assertNotNull(injector, "Injector should fall back to Field.set injection when final removal fails");
//             assertEquals("publicFinalInt", injector.getName());
//             DummyTarget target = new DummyTarget();
//             injector.inject(target, 555);
//             // Even though the field is final, the injector uses Field.set, which succeeds via reflection.
//             assertEquals(555, target.publicFinalInt);
//         }
//     }

    /* -------------------------------------------------------------
       4.  Inaccessible, non‑final field – setAccessible succeeds
       ------------------------------------------------------------- */
//     @Test
//     void create_inaccessible_setAccessible_success() throws Exception {
//         setJdkFlag(false);
//         // not accessible by default
//         Field field = getField("privateInt");
//         // No call to setAccessible here – the method under test will do it.
//         try (MockedStatic<MethodHandles> mh = mockStatic(MethodHandles.class)) {
//             MethodHandles.Lookup mockLookup = mock(MethodHandles.Lookup.class);
//             mh.when(MethodHandles::lookup).thenReturn(mockLookup);
//             MethodHandle mockHandle = mock(MethodHandle.class);
//             when(mockLookup.unreflectSetter(field)).thenReturn(mockHandle);
//             Injector injector = Injector.create(field, "privateInt");
//             assertNotNull(injector, "Injector should be created after successful setAccessible");
//             assertEquals("privateInt", injector.getName());
//             DummyTarget target = new DummyTarget();
//             injector.inject(target, 77);
//             // Verify via reflection that the private field was set.
//             field.setAccessible(true);
//             assertEquals(77, field.getInt(target));
//         }
//     }

    /* -------------------------------------------------------------
       5.  Inaccessible, setAccessible throws – JDK 16 (flag false)
       ------------------------------------------------------------- */
//     @Test
//     void create_inaccessible_setAccessible_failure_JDK16() throws Exception {
//         setJdkFlag(false);
//         Field field = mock(Field.class);
//         when(field.isAccessible()).thenReturn(false);
//         doThrow(new SecurityException("access denied")).when(field).setAccessible(true);
//         Injector injector = Injector.create(field, "privateInt");
//         assertNull(injector, "When setAccessible fails on JDK < 17 the method should return null");
//     }

    /* -------------------------------------------------------------
       6.  Inaccessible, setAccessible throws – JDK 17 (flag true)
       ------------------------------------------------------------- */
//     @Test
//     void create_inaccessible_setAccessible_failure_JDK17() throws Exception {
//         setJdkFlag(true);
//         Field field = mock(Field.class);
//         when(field.isAccessible()).thenReturn(false);
//         doThrow(new SecurityException("access denied")).when(field).setAccessible(true);
//         // On JDK 17+ the code falls back to VarHandle creation.
//         Injector injector = Injector.create(field, "privateInt");
//         assertNotNull(injector, "Should fall back to VarHandle creation on JDK 17+");
//         // The injector should still be functional – attempt an injection.
//         // Since the field is a mock, we cannot really set a value, but the existence of the injector is enough.
//     }

    /* -------------------------------------------------------------
       7.  MethodHandle illegal access – JDK 16 (fallback to Field.set)
       ------------------------------------------------------------- */
//     @Test
//     void create_methodHandle_illegalAccess_JDK16() throws Exception {
//         setJdkFlag(false);
//         Field field = getField("publicIntField");
//         field.setAccessible(true);
//         try (MockedStatic<MethodHandles> mh = mockStatic(MethodHandles.class)) {
//             MethodHandles.Lookup mockLookup = mock(MethodHandles.Lookup.class);
//             mh.when(MethodHandles::lookup).thenReturn(mockLookup);
//             when(mockLookup.unreflectSetter(field)).thenThrow(new IllegalAccessException("no access"));
//             Injector injector = Injector.create(field, "publicIntField");
//             assertNotNull(injector, "Should fall back to Field.set injection when MethodHandle fails on JDK < 17");
//             assertEquals("publicIntField", injector.getName());
//             DummyTarget target = new DummyTarget();
//             injector.inject(target, 99);
//             assertEquals(99, target.publicIntField);
//         }
//     }

    /* -------------------------------------------------------------
       8.  MethodHandle illegal access – JDK 17 (fallback to VarHandle)
       ------------------------------------------------------------- */
//     @Test
//     void create_methodHandle_illegalAccess_JDK17() throws Exception {
//         setJdkFlag(true);
//         Field field = getField("publicIntField");
//         field.setAccessible(true);
//         try (MockedStatic<MethodHandles> mh = mockStatic(MethodHandles.class)) {
//             MethodHandles.Lookup mockLookup = mock(MethodHandles.Lookup.class);
//             mh.when(MethodHandles::lookup).thenReturn(mockLookup);
//             when(mockLookup.unreflectSetter(field)).thenThrow(new IllegalAccessException("no access"));
//         }
//         // On JDK 17+ the code should attempt to create a VarHandle after the MethodHandle failure.
//         Injector injector = Injector.create(field, "publicIntField");
//         assertNotNull(injector, "Injector should be created via VarHandle fallback on JDK 17+");
//         DummyTarget target = new DummyTarget();
//         injector.inject(target, 111);
//         assertEquals(111, target.publicIntField);
//     }

    /* -------------------------------------------------------------
       9.  Unique field name propagation
       ------------------------------------------------------------- */
//     @Test
//     void create_uniqueFieldName_propagation() throws Exception {
//         setJdkFlag(false);
//         Field field = getField("publicIntField");
//         field.setAccessible(true);
//         try (MockedStatic<MethodHandles> mh = mockStatic(MethodHandles.class)) {
//             MethodHandles.Lookup mockLookup = mock(MethodHandles.Lookup.class);
//             mh.when(MethodHandles::lookup).thenReturn(mockLookup);
//             MethodHandle mockHandle = mock(MethodHandle.class);
//             when(mockLookup.unreflectSetter(field)).thenReturn(mockHandle);
//             Injector injector = Injector.create(field, "myUniqueName");
//             assertEquals("myUniqueName", injector.getUniqueFieldName(), "Injector must return the supplied unique field name");
//         }
//     }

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

    /* -------------------------------------------------------------
       12.  Inaccessible, final field – removal fails (JDK < 17)
       ------------------------------------------------------------- */
//     @Test
//     void create_inaccessible_setAccessible_success_final_removal_failure_JDK16() throws Exception {
//         setJdkFlag(false);
//         Field field = getField("privateFinalInt");
//         // Mock the internal modifiers field to throw
//         try (MockedStatic<Field> fieldStatic = mockStatic(Field.class)) {
//             Field modifiersField = mock(Field.class);
//             fieldStatic.when(() -> Field.class.getDeclaredField("modifiers")).thenReturn(modifiersField);
//             doThrow(new IllegalAccessException("cannot modify")).when(modifiersField).setInt(any(Field.class), anyInt());
//             Injector injector = Injector.create(field, "privateFinalInt");
//             assertNotNull(injector, "Should fall back to Field.set injection when final removal fails");
//             assertEquals("privateFinalInt", injector.getName());
//             DummyTarget target = new DummyTarget();
//             injector.inject(target, 888);
//             field.setAccessible(true);
//             assertEquals(888, field.getInt(target));
//         }
//     }

    /* -------------------------------------------------------------
       13.  Final field – MethodHandle succeeds on JDK 17+
       ------------------------------------------------------------- */
//     @Test
//     void create_final_JDK17_methodHandle_success() throws Exception {
//         setJdkFlag(true);
//         Field field = getField("publicFinalInt");
//         field.setAccessible(true);
//         try (MockedStatic<MethodHandles> mh = mockStatic(MethodHandles.class)) {
//             MethodHandles.Lookup mockLookup = mock(MethodHandles.Lookup.class);
//             mh.when(MethodHandles::lookup).thenReturn(mockLookup);
//             MethodHandle mockHandle = mock(MethodHandle.class);
//             when(mockLookup.unreflectSetter(field)).thenReturn(mockHandle);
//             Injector injector = Injector.create(field, "publicFinalInt");
//             assertNotNull(injector, "Injector should be created via MethodHandle even for final fields on JDK 17+");
//             assertEquals("publicFinalInt", injector.getName());
//             DummyTarget target = new DummyTarget();
//             injector.inject(target, 321);
//             // Verify that the final field was changed via the MethodHandle.
//             assertEquals(321, target.publicFinalInt);
//         }
//     }
}