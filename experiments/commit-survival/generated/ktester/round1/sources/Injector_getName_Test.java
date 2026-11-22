package com.cedarsoftware.io.reflect;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class Injector_getName_Test {

    private Field publicField;

    private Field privateIntField;

    private Injector injectorForPublic;

    private Injector injectorForPrivate;

    private Field privateField;

    private Field dollarHiddenField;

    private Field unicodeField;

    private Field syntheticField;

    private Injector injectorForDollar;

    private Injector injectorForUnicode;

    private Injector injectorForSynthetic;

    /**
     * Sample class used only for obtaining {@link Field} objects.
     */
    private static class Sample {

        public String publicField;

        private int privateField;

        public String $hidden;

        // Unicode micro sign in identifier
        public String µField;

        // Name that mimics a compiler‑generated synthetic field
        public String synthetic$0;
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Obtain the Field objects via reflection.
        publicField = Sample.class.getDeclaredField("publicField");
        privateField = Sample.class.getDeclaredField("privateField");
        dollarHiddenField = Sample.class.getDeclaredField("$hidden");
        unicodeField = Sample.class.getDeclaredField("µField");
        syntheticField = Sample.class.getDeclaredField("synthetic$0");
        // Create a generic MethodHandle – the actual handle is irrelevant for getName().
        MethodHandle dummyHandle = MethodHandles.lookup().findVirtual(Object.class, "toString", MethodType.methodType(String.class));
        // Build Injector instances using the (presumed) public constructor.
        injectorForPublic = new Injector(publicField, dummyHandle, "uniquePublic", "displayPublic");
        injectorForPrivate = new Injector(privateField, dummyHandle, "uniquePrivate", "displayPrivate");
        injectorForDollar = new Injector(dollarHiddenField, dummyHandle, "uniqueDollar", "displayDollar");
        injectorForUnicode = new Injector(unicodeField, dummyHandle, "uniqueUnicode", "displayUnicode");
        injectorForSynthetic = new Injector(syntheticField, dummyHandle, "uniqueSynthetic", "displaySynthetic");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset instance fields to avoid cross‑test contamination.
        publicField = null;
        privateField = null;
        dollarHiddenField = null;
        unicodeField = null;
        syntheticField = null;
        injectorForPublic = null;
        injectorForPrivate = null;
        injectorForDollar = null;
        injectorForUnicode = null;
        injectorForSynthetic = null;
    }

    /**
     * Supplies a stream of arguments: the {@link Field} to be wrapped by an {@link Injector}
     * and the expected name returned by {@code getName()}.
     */
    private static Stream<Arguments> fieldNameProvider() {
        return Stream.of(Arguments.of("$hidden", "dollarHiddenField"), Arguments.of("µField", "unicodeField"), Arguments.of("synthetic$0", "syntheticField"));
    }

    @Test
    void getName_returnsExactFieldName_forPublicField() {
        // GIVEN – injectorForPublic has been constructed with the "publicField" Field.
        // WHEN
        String name = injectorForPublic.getName();
        // THEN
        assertEquals("publicField", name, "Injector.getName() should return the exact field name");
    }

    @Test
    void getName_returnsExactFieldName_forPrivateField() {
        // GIVEN – injectorForPrivate has been constructed with the "privateField" Field.
        // WHEN
        String name = injectorForPrivate.getName();
        // THEN
        assertEquals("privateField", name, "Injector.getName() should return the exact field name even for private fields");
    }

    @ParameterizedTest(name = "[{index}] getName() should return \"{0}\"")
    @MethodSource("fieldNameProvider")
    void getName_returnsExactFieldName_forSpecialIdentifiers(String expectedName, String fieldVariableName) throws Exception {
        // Resolve the Field instance from the variable name using reflection on this test class.
        Field field = (Field) Injector_getName_Test.class.getDeclaredField(fieldVariableName).get(Injector_getName_Test.this);
        // Build an Injector for the given field.
        MethodHandle dummyHandle = MethodHandles.lookup().findVirtual(Object.class, "toString", MethodType.methodType(String.class));
        Injector injector = new Injector(field, dummyHandle, "unique-" + expectedName, "display-" + expectedName);
        // WHEN
        String actualName = injector.getName();
        // THEN
        assertEquals(expectedName, actualName, "Injector.getName() should return the exact field name for identifier \"" + expectedName + "\"");
    }

    @Test
    void getName_throwsNullPointerException_whenFieldIsNull() throws Exception {
        // Build an Injector with a null Field reference.
        MethodHandle dummyHandle = MethodHandles.lookup().findVirtual(Object.class, "toString", MethodType.methodType(String.class));
        // The constructor is assumed to accept a null field; getName() will then NPE.
        Injector injectorWithNull = new Injector(null, dummyHandle, "uniqueNull", "displayNull");
        // WHEN / THEN
        assertThrows(NullPointerException.class, injectorWithNull::getName, "Calling getName() on an Injector created with a null Field should throw NullPointerException");
    }
}
