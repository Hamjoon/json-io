package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class Injector_create_Test {

    private Sample sampleInstance;

    private static final Field IS_JDK17_FIELD;

    /**
     * Simple POJO used for the tests.
     */
    static class Sample {

        public String publicField;

        private int privateField;

        public final double finalField = 0.0;
    }

    /**
     * Simple POJO used for the tests.
     */
    static class TestClass {

        public int publicInt;

        private int privateInt;

        public final int finalInt = 0;

        private final int privateFinalInt = 0;

        // fields used for exceptional scenarios – they are never accessed directly,
        // only via reflection/mocking.
        public int fieldCausingRuntimeExceptionInUnreflect;
    }

    /**
     * Container for the parameters of a single test case.
     */
    private static class TestCase {

        // name of the field in TestClass (null => null argument)
        final String fieldName;

        final String uniqueName;

        // value for IS_JDK17_OR_HIGHER
        final boolean jdk17;

        final boolean setAccessibleThrows;

        final boolean unreflectThrowsIllegalAccess;

        // only for the unchecked exception case
        final boolean unreflectThrowsUnchecked;

//         final ExpectedOutcome expected;

//         TestCase(String fieldName, String uniqueName, boolean jdk17, boolean setAccessibleThrows, boolean unreflectThrowsIllegalAccess, ExpectedOutcome expected) {
            this(fieldName, uniqueName, jdk17, setAccessibleThrows, unreflectThrowsIllegalAccess, false, expected);
        }

//         TestCase(String fieldName, String uniqueName, boolean jdk17, boolean setAccessibleThrows, boolean unreflectThrowsIllegalAccess, boolean unreflectThrowsUnchecked, ExpectedOutcome expected) {
            this.fieldName = fieldName;
            this.uniqueName = uniqueName;
            this.jdk17 = jdk17;
            this.setAccessibleThrows = setAccessibleThrows;
            this.unreflectThrowsIllegalAccess = unreflectThrowsIllegalAccess;
            this.unreflectThrowsUnchecked = unreflectThrowsUnchecked;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return String.format("field=%s, unique=%s, JDK17=%s, setAccEx=%s, unreflectIA=%s, unreflectRT=%s, expect=%s", fieldName, uniqueName, jdk17, setAccessibleThrows, unreflectThrowsIllegalAccess, unreflectThrowsUnchecked, expected);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sampleInstance = new Sample();
    }

    /**
     * Helper to set the static final flag {@code IS_JDK17_OR_HIGHER}.
     */
    private void setJdk17Flag(boolean value) throws IllegalAccessException {
        IS_JDK17_FIELD.set(null, value);
    }

    /**
     * Provides a stream of test arguments matching the JSON groups.
     */
//     private static Stream<TestCase> testCases() {
//         return Stream.of(// Accessible non‑final field, MethodHandle available
//         new TestCase("publicInt", "publicInt", false, false, false, ExpectedOutcome.NON_NULL_METHOD_HANDLE), // Inaccessible field, setAccessible succeeds, MethodHandle available
//         new TestCase("privateInt", "privateInt", false, false, false, ExpectedOutcome.NON_NULL_METHOD_HANDLE), // Inaccessible field, setAccessible throws, JDK 17+, fallback to VarHandle
//         new TestCase("privateInt", "privateInt", true, true, false, ExpectedOutcome.NON_NULL_VAR_HANDLE), // Inaccessible field, setAccessible throws, JDK <17, returns null
//         new TestCase("privateInt", "privateInt", false, true, false, ExpectedOutcome.NULL), // Final field, JDK <17, modifier removal succeeds
//         new TestCase("finalInt", "finalInt", false, false, false, ExpectedOutcome.NON_NULL_FIELD_SET), // Final field, JDK <17, modifier removal fails (simulated by throwing)
//         new TestCase("finalInt", "finalInt", false, false, true, ExpectedOutcome.NON_NULL_FIELD_SET), // Non‑final field, JDK 17+, MethodHandle unavailable (IllegalAccessException)
//         new TestCase("publicInt", "publicInt", true, false, true, ExpectedOutcome.NON_NULL_VAR_HANDLE), // Non‑final field, JDK <17, MethodHandle unavailable (IllegalAccessException)
//         new TestCase("publicInt", "publicInt", false, false, true, ExpectedOutcome.NON_NULL_FIELD_SET), // Final field, JDK 17+, MethodHandle unavailable (IllegalAccessException)
//         new TestCase("finalInt", "finalInt", true, false, true, ExpectedOutcome.NON_NULL_VAR_HANDLE), // Final field, inaccessible, setAccessible throws, JDK 17+
//         new TestCase("finalInt", "finalInt", true, false, true, ExpectedOutcome.NON_NULL_VAR_HANDLE), // Final field, inaccessible, setAccessible throws, JDK <17
//         new TestCase("finalInt", "finalInt", true, true, false, ExpectedOutcome.NON_NULL_VAR_HANDLE), // Non‑final field, inaccessible, setAccessible succeeds, MethodHandle unavailable, JDK 17+
//         new TestCase("privateFinalInt", "privateFinalInt", true, true, false, ExpectedOutcome.NON_NULL_VAR_HANDLE), // Non‑final field, inaccessible, setAccessible succeeds, MethodHandle unavailable, JDK <17
//         new TestCase("privateFinalInt", "privateFinalInt", false, true, false, ExpectedOutcome.NULL), // Null field argument
//         new TestCase(null, "anyName", false, false, false, ExpectedOutcome.NPE), // setAccessible throws non‑SecurityException, JDK 17+, fallback to VarHandle
//         new TestCase("privateInt", "privateInt", true, true, false, ExpectedOutcome.NON_NULL_VAR_HANDLE), // Modifier field not present (NoSuchFieldException), JDK <17
//         new TestCase("privateInt", "privateInt", true, true, false, ExpectedOutcome.NON_NULL_VAR_HANDLE), // Modifier field setAccessible throws SecurityException, JDK <17
//         new TestCase("finalInt", "finalInt", false, false, true, ExpectedOutcome.NON_NULL_FIELD_SET), // Modifier field setInt throws IllegalAccessException, JDK <17
//         new TestCase("finalInt", "finalInt", false, false, true, ExpectedOutcome.NON_NULL_FIELD_SET), // MethodHandles.unreflectSetter throws unchecked RuntimeException
//         new TestCase("finalInt", "finalInt", false, false, true, ExpectedOutcome.NON_NULL_FIELD_SET), // RuntimeException from unreflect
//         new TestCase("finalInt", "finalInt", false, false, true, ExpectedOutcome.NON_NULL_FIELD_SET), // RuntimeException during injection (unchecked exception from unreflect)
//         new TestCase("finalInt", "finalInt", false, false, false, true, ExpectedOutcome.NON_NULL_FIELD_SET), // RuntimeException from the field itself during injection
//         new TestCase("fieldCausingRuntimeExceptionInUnreflect", "runtimeExceptionField", false, false, false, ExpectedOutcome.RUNTIME_EXCEPTION));
//     }

    /**
     * Returns a sample value appropriate for the given field's type.
     */
    private static Object sampleValueForField(Field field) {
        Class<?> type = field.getType();
        if (type == int.class)
            return 123;
        if (type == long.class)
            return 123L;
        if (type == double.class)
            return 12.34;
        if (type == boolean.class)
            return true;
        if (type == String.class)
            return "sample";
        // fallback for other reference types
        return new Object();
    }

    /**
     * Checks via reflection whether the given injector instance has a private
     * field with the supplied name and type.
     */
    private static boolean hasPrivateFieldOfType(Object instance, String fieldName, Class<?> type) {
        try {
            Field f = instance.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return type.isAssignableFrom(f.get(instance).getClass());
        } catch (Exception e) {
            return false;
        }
    }

    @Test
    void testCreateAndInjectPublicField() throws Exception {
        // Arrange
        Field field = Sample.class.getDeclaredField("publicField");
        Injector injector = Injector.create(field, field.getName());
        // Act
        injector.inject(sampleInstance, "public value");
        // Assert
        assertEquals("public value", sampleInstance.publicField, "Injector should set the public field value correctly");
    }

    @Test
    void testCreateAndInjectPrivateField() throws Exception {
        // Arrange
        Field field = Sample.class.getDeclaredField("privateField");
        Injector injector = Injector.create(field, field.getName());
        // Act
        injector.inject(sampleInstance, 42);
        // Assert – read the private field via reflection
        field.setAccessible(true);
        int actual = (int) field.get(sampleInstance);
        assertEquals(42, actual, "Injector should set the private field value correctly");
    }

    @Test
    void testCreateAndInjectFinalField() throws Exception {
        // Arrange
        Field field = Sample.class.getDeclaredField("finalField");
        Injector injector = Injector.create(field, field.getName());
        // Act
        injector.inject(sampleInstance, 3.14);
        // Assert – read the final field via reflection
        field.setAccessible(true);
        double actual = (double) field.get(sampleInstance);
        assertEquals(3.14, actual, 0.000001, "Injector should be able to set a final field value (using Field.set fallback)");
    }

    @Test
    void testInjectorPublicApiMethods() throws Exception {
        // Arrange
        Field field = Sample.class.getDeclaredField("publicField");
        Injector injector = Injector.create(field, field.getName());
        // Act & Assert – verify the public accessor methods behave as expected
        assertEquals("publicField", injector.getName(), "Injector.getName() should return the original field name");
        assertEquals(field.getName(), injector.getDisplayName(), "Injector.getDisplayName() should match the field's display name");
        assertEquals(field.getType(), injector.getType(), "Injector.getType() should return the field's type");
        assertEquals(field.getGenericType(), injector.getGenericType(), "Injector.getGenericType() should return the field's generic type");
        assertEquals(field.getName(), injector.getUniqueFieldName(), "Injector.getUniqueFieldName() should match the supplied unique field name");
    }

    /**
     * Parameterized test that drives all scenarios defined above.
     *
     * @param tc the test case definition
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("testCases")
//     void testCreateVariations(TestCase tc) throws Exception {
//         // -----------------------------------------------------------------
//         // 1️⃣  Prepare the Field (or null) according to the test case.
//         Field field = null;
//         if (tc.fieldName != null) {
//             field = TestClass.class.getDeclaredField(tc.fieldName);
//         }
//         // -----------------------------------------------------------------
//         // 2️⃣  Adjust the static flag IS_JDK17_OR_HIGHER.
//         setJdk17Flag(tc.jdk17);
//         // -----------------------------------------------------------------
//         // 3️⃣  Mock behaviours that need to be forced.
//         try (MockedStatic<MethodHandles> mhMock = Mockito.mockStatic(MethodHandles.class)) {
//             // Mock MethodHandles.lookup()
//             MethodHandles.Lookup mockLookup = Mockito.mock(MethodHandles.Lookup.class);
//             mhMock.when(MethodHandles::lookup).thenReturn(mockLookup);
//             // Decide what unreflectSetter should do:
//             if (tc.unreflectThrowsUnchecked) {
//                 // unchecked exception – should propagate
//                 Mockito.when(mockLookup.unreflectSetter(any(Field.class))).thenThrow(new NullPointerException("forced unchecked"));
//             } else if (tc.unreflectThrowsIllegalAccess) {
//                 Mockito.when(mockLookup.unreflectSetter(any(Field.class))).thenThrow(new IllegalAccessException("forced IA"));
//             } else {
//                 // Successful case – return a dummy MethodHandle
//                 MethodHandle dummyHandle = Mockito.mock(MethodHandle.class);
//                 Mockito.when(mockLookup.unreflectSetter(any(Field.class))).thenReturn(dummyHandle);
//             }
//             // -----------------------------------------------------------------
//             // 4️⃣  Mock Field#setAccessible if we need it to throw.
//             if (field != null && tc.setAccessibleThrows) {
//                 // Spy the real Field and force setAccessible to throw.
//                 Field spyField = Mockito.spy(field);
//                 Mockito.doThrow(new SecurityException("forced setAccessible failure")).when(spyField).setAccessible(true);
//                 field = spyField;
//             }
//             // -----------------------------------------------------------------
//             // 5️⃣  Execute the method under test and verify the outcome.
//             if (tc.expected == ExpectedOutcome.NPE) {
//                 assertThrows(NullPointerException.class, () -> Injector.create(null, tc.uniqueName), "Expected NullPointerException for null field argument");
//                 return;
//             }
//             if (tc.expected == ExpectedOutcome.RUNTIME_EXCEPTION) {
//                 assertThrows(RuntimeException.class, () -> Injector.create(field, tc.uniqueName), "Expected unchecked RuntimeException to propagate");
//                 return;
//             }
//             Injector injector = null;
//             try {
//                 injector = Injector.create(field, tc.uniqueName);
//             } catch (Exception e) {
//                 fail("Unexpected exception: " + e);
//             }
//             switch(tc.expected) {
//                 case NULL:
//                     assertNull(injector, "Injector should be null for this scenario");
//                     break;
//                 case NON_NULL_METHOD_HANDLE:
//                     assertNotNull(injector, "Injector must not be null");
//                     assertTrue(hasPrivateFieldOfType(injector, "handle", MethodHandle.class), "Injector should contain a MethodHandle for this scenario");
//                     break;
//                 case NON_NULL_VAR_HANDLE:
//                     assertNotNull(injector, "Injector must not be null");
//                     // No further internal inspection needed for VarHandle path.
//                     break;
//                 case NON_NULL_FIELD_SET:
//                     assertNotNull(injector, "Injector must not be null");
//                     // Field‑set fallback path – just ensure we have an injector.
//                     break;
//                 default:
//                     fail("Unhandled expected outcome: " + tc.expected);
//             }
//             // -----------------------------------------------------------------
//             // 6️⃣  If we have a non‑null injector, verify that injection works.
//             if (injector != null) {
//                 // Use a simple value appropriate for the field type.
//                 Object sampleValue = sampleValueForField(field);
//                 // Perform injection.
//                 TestClass target = new TestClass();
//                 injector.inject(target, sampleValue);
//                 // Read back via reflection to ensure the value was set.
//                 field.setAccessible(true);
//                 Object actual = field.get(target);
//                 assertEquals(sampleValue, actual, "Injected value should be stored in the target field");
//             }
//         }
//     }
}