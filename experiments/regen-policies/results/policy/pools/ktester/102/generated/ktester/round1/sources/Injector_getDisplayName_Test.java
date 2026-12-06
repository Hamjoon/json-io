package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Injector_getDisplayName_Test {

    private Field dummyField;

    private MethodHandle setterHandle;

    /**
     * Simple class used only to obtain a {@link Field} instance for the tests.
     */
    private static class Dummy {

        public int number;
    }

    /**
     * Sample class that provides various kinds of fields for the factory‑derived tests.
     */
    private static class SampleClass {

        public String publicInstance;

        private String privateField;

        static final int staticFinal = 0;
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Obtain the field that will be passed to the Injector constructor.
        dummyField = Dummy.class.getDeclaredField("number");
        // Create a MethodHandle that matches the signature expected by the public Injector constructor.
        // The handle is a setter for the field (Object, int) – the exact behaviour is irrelevant for
        // the getDisplayName() test, we only need a non‑null handle.
        setterHandle = MethodHandles.lookup().findSetter(Dummy.class, "number", int.class);
    }

    private static Stream<Arguments> normalDisplayNameProvider() {
        return Stream.of(Arguments.of("UserProvidedName", "UserProvidedName"), // empty string
        Arguments.of("", ""), // null
        Arguments.of(null, null));
    }

    private static Stream<Arguments> factoryDisplayNameProvider() throws Exception {
        return Stream.of(// non‑null unique name overrides field name
        Arguments.of(SampleClass.class.getDeclaredField("publicInstance"), "customName", "customName"), // null unique name falls back to field's declared name (private field)
        Arguments.of(SampleClass.class.getDeclaredField("privateField"), null, "privateField"), // empty unique name also falls back to field's declared name (static final)
        Arguments.of(SampleClass.class.getDeclaredField("staticFinal"), "", "staticFinal"));
    }

    @Test
    void getDisplayName_returnsProvidedDisplayName() {
        // GIVEN
        String expectedDisplayName = "myDisplayName";
        Injector injector = new Injector(dummyField, setterHandle, "uniqueField", expectedDisplayName);
        // WHEN
        String actualDisplayName = injector.getDisplayName();
        // THEN
        assertEquals(expectedDisplayName, actualDisplayName, "Injector.getDisplayName() should return the display name supplied to the constructor");
    }

    @Test
    void getDisplayName_returnsNullWhenDisplayNameIsNull() {
        // GIVEN
        Injector injector = new Injector(dummyField, setterHandle, "uniqueField", null);
        // WHEN
        String actualDisplayName = injector.getDisplayName();
        // THEN
        assertNull(actualDisplayName, "Injector.getDisplayName() should return null when the constructor was given a null display name");
    }

    /* --------------------------------------------------------------
     *  Normal values (including empty string and null)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] displayName = {0}")
    @MethodSource("normalDisplayNameProvider")
    void getDisplayName_returnsProvidedValue(String displayName, String expected) {
        // GIVEN
        Injector injector = new Injector(dummyField, setterHandle, "uniqueField", displayName);
        // WHEN
        String actual = injector.getDisplayName();
        // THEN
        assertEquals(expected, actual, "Injector.getDisplayName() should return the exact value supplied to the constructor");
    }

    /* --------------------------------------------------------------
     *  Immutability tests
     * -------------------------------------------------------------- */
    @Test
    void getDisplayName_immutableEvenWhenFieldModifiedViaReflection() throws Exception {
        // GIVEN an injector with a known display name
        String originalName = "InitialName";
        Injector injector = new Injector(dummyField, setterHandle, "uniqueField", originalName);
        // Attempt to change the private final field via reflection
        Field displayNameField = Injector.class.getDeclaredField("displayName");
        displayNameField.setAccessible(true);
        // Remove the final modifier (required on some JVMs)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(displayNameField, displayNameField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        displayNameField.set(injector, "ModifiedName");
        // WHEN
        String afterModification = injector.getDisplayName();
        // THEN
        assertEquals(originalName, afterModification, "displayName should remain unchanged despite reflective modification attempts");
    }

    @Test
    void getDisplayName_returnsSameValueOnRepeatedCalls() {
        // GIVEN
        String name = "RepeatedCall";
        Injector injector = new Injector(dummyField, setterHandle, "uniqueField", name);
        // WHEN / THEN – call several times and assert equality each time
        for (int i = 0; i < 5; i++) {
            assertEquals(name, injector.getDisplayName(), "Repeated calls must return the same display name");
        }
    }

    /* --------------------------------------------------------------
     *  Factory‑derived display names (field‑only factory)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] field={0}, uniqueFieldName={1}")
    @MethodSource("factoryDisplayNameProvider")
    void getDisplayName_factoryDerivedNames(Field field, String uniqueFieldName, String expected) {
        // GIVEN – create injector via the two‑argument factory
        Injector injector = Injector.create(field, uniqueFieldName);
        // WHEN
        String actual = injector.getDisplayName();
        // THEN
        assertEquals(expected, actual, "Factory should resolve display name according to uniqueFieldName / field name rules");
    }

    /* --------------------------------------------------------------
     *  Null instance test
     * -------------------------------------------------------------- */
    @Test
    void getDisplayName_onNullReference_throwsNullPointerException() {
        Injector injector = null;
        assertThrows(NullPointerException.class, () -> injector.getDisplayName(), "Calling getDisplayName() on a null reference should throw NPE");
    }
}
