package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import com.cedarsoftware.io.JsonIoException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
// <-- added import
import org.junit.jupiter.api.function.Executable;

@ExtendWith(MockitoExtension.class)
class Injector_getUniqueFieldName_Test {

    private Field sampleField;

    private MethodHandle dummyHandle;

    private Injector injector;

    /**
     * Simple class used only to obtain a reflective {@link Field} instance.
     */
    private static class Sample {

        public int value;
    }

    /**
     * Class used for the three‑argument overload.
     * It now contains a proper setter method so that {@link Injector#create(Field, String, String)}
     * can locate the method and return a non‑null {@link Injector} instance.
     */
    private static class TestClass {

        public String sampleField;

        // Added setter to make the three‑argument overload work.
        public void setSample(String value) {
            this.sampleField = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Obtain the field that will be passed to the Injector constructor.
        sampleField = Sample.class.getDeclaredField("value");
        // Create a dummy MethodHandle – the actual method is irrelevant for the
        // getUniqueFieldName() test, we just need a valid, non‑null handle.
        dummyHandle = MethodHandles.lookup().findVirtual(Sample.class, "toString", MethodType.methodType(String.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset instance fields to avoid accidental cross‑test contamination.
        injector = null;
        sampleField = null;
        dummyHandle = null;
    }

    private static Stream<Arguments> provideNormalCases() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("value");
        Field methodField = TestClass.class.getDeclaredField("sampleField");
        return Stream.of(// two‑argument overload, regular unique name
        Arguments.of(field, null, "unique1"), // three‑argument overload, method name supplied (now valid)
        Arguments.of(methodField, "setSample", "uniqueMethod"));
    }

    /* --------------------------------------------------------------
     *  Helper – assert that the thrown exception is one of the expected types
     * -------------------------------------------------------------- */
    private static void assertThrowsAnyOf(Class<? extends Throwable> first, Class<? extends Throwable> second, Executable executable, String message) {
        try {
            executable.execute();
            fail(message + " Expected exception but none was thrown.");
        } catch (Throwable e) {
            if (!first.isInstance(e) && !second.isInstance(e)) {
                fail(message + " Thrown exception type " + e.getClass() + " is not one of the expected types.");
            }
            // Expected path – exception type matches.
        }
    }

    @Test
    @DisplayName("getUniqueFieldName returns the exact value supplied to the constructor")
    void testGetUniqueFieldNameReturnsProvidedValue() {
        // GIVEN
        String expectedUniqueName = "myUniqueField123";
        injector = new Injector(sampleField, dummyHandle, expectedUniqueName, "displayName");
        // WHEN
        String actualUniqueName = injector.getUniqueFieldName();
        // THEN
        assertEquals(expectedUniqueName, actualUniqueName, "The unique field name returned by getUniqueFieldName() should match the value passed to the constructor.");
    }

    @Test
    @DisplayName("getUniqueFieldName correctly returns null when constructed with a null unique name")
    void testGetUniqueFieldNameReturnsNullWhenConstructedWithNull() {
        // GIVEN
        injector = new Injector(sampleField, dummyHandle, null, "displayName");
        // WHEN
        String actualUniqueName = injector.getUniqueFieldName();
        // THEN
        assertNull(actualUniqueName, "When the Injector is constructed with a null unique field name, getUniqueFieldName() should return null.");
    }

    @ParameterizedTest(name = "{index} => field={0}, methodName={1}, unique={2}")
    @MethodSource("provideNormalCases")
    @DisplayName("Normal cases – getUniqueFieldName returns the supplied unique name")
    void testNormalCases(Field field, String methodName, String uniqueName) {
        // GIVEN
        Injector injector;
        if (methodName == null) {
            // Two‑argument overload
            injector = Injector.create(field, uniqueName);
        } else {
            // Three‑argument overload
            injector = Injector.create(field, methodName, uniqueName);
        }
        // WHEN
        String actual = injector.getUniqueFieldName();
        // THEN
        assertEquals(uniqueName, actual, "Injector should return the exact unique field name that was supplied to the factory method.");
    }

    @Test
    @DisplayName("Edge case – null unique field name results in getter returning null")
    void testNullUniqueFieldNameReturnsNull() {
        // GIVEN
        Injector injector = Injector.create(sampleField, (String) null);
        // WHEN
        String actual = injector.getUniqueFieldName();
        // THEN
        assertNull(actual, "When the unique field name supplied to the factory is null, the getter must return null.");
    }

    @Test
    @DisplayName("Edge case – null Field argument causes an exception")
    void testNullFieldThrowsException() {
        // GIVEN
        Field nullField = null;
        String anyName = "anyName";
        // WHEN / THEN
        // The current implementation throws NullPointerException, which is acceptable.
        assertThrows(NullPointerException.class, () -> Injector.create(nullField, anyName), "Creating an Injector with a null Field should fail with a NullPointerException.");
    }

    @Test
    @DisplayName("Calling getUniqueFieldName on a null Injector reference throws NullPointerException")
    void testGetUniqueFieldNameOnNullReference() {
        // GIVEN
        Injector injector = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> injector.getUniqueFieldName(), "Invoking getUniqueFieldName() on a null reference must throw NullPointerException.");
    }
}
