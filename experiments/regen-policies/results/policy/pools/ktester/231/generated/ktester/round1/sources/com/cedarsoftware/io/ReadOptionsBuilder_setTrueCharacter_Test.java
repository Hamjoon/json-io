package com.cedarsoftware.io;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_setTrueCharacter_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        builder = null;
    }

    /**
     * Helper to obtain the default false character from a freshly built ReadOptions instance.
     */
    private static char optionsDefaultFalseChar() {
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        return defaultOptions.getConverterOptions().falseChar();
    }

    private static Stream<Arguments> provideTrueCharacters() {
        return Stream.of(// ordinary ASCII
        Arguments.of('Y'), // null edge case
        Arguments.of(null), // Unicode snowman
        Arguments.of('\u2603'));
    }

    /**
     * Helper to obtain the default false character from a freshly built ReadOptions instance.
     */
    private static char defaultFalseChar() {
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        return defaultOptions.getConverterOptions().falseChar();
    }

    /**
     * Sets a private field on the given target object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the value to set (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Retrieves the value of a private field from the given target object.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }

    @Test
    void testSetTrueCharacterChangesConverterOption() {
        // given
        char expected = 'Y';
        // when
        builder.setTrueCharacter(expected);
        ReadOptions options = builder.build();
        // then
        assertEquals(expected, options.getConverterOptions().trueChar(), "The true character should be set to the supplied value");
    }

    @Test
    void testSetTrueCharacterDoesNotAffectFalseCharacter() {
        // given
        char trueChar = 'T';
        char defaultFalseChar = optionsDefaultFalseChar();
        // when
        builder.setTrueCharacter(trueChar);
        ReadOptions options = builder.build();
        // then
        assertEquals(trueChar, options.getConverterOptions().trueChar(), "True character should be the one we set");
        assertEquals(defaultFalseChar, options.getConverterOptions().falseChar(), "False character should remain the default");
    }

    @Test
    void testSetTrueCharacterIsChainable() {
        // given
        char trueChar = 'A';
        char falseChar = 'B';
        // when
        ReadOptions options = builder.setTrueCharacter(trueChar).setFalseCharacter(// using another builder method to verify chaining
        falseChar).build();
        // then
        assertEquals(trueChar, options.getConverterOptions().trueChar(), "Chained setTrueCharacter should set the true character");
        assertEquals(falseChar, options.getConverterOptions().falseChar(), "Chained setFalseCharacter should set the false character");
    }

    @ParameterizedTest(name = "setTrueCharacter({0}) stores the value")
    @MethodSource("provideTrueCharacters")
    void testSetTrueCharacterStoresValue(Character input) {
        // when
        ReadOptionsBuilder returned = builder.setTrueCharacter(input);
        ReadOptions options = builder.build();
        // then
        assertSame(builder, returned, "Method should be chainable and return the same builder");
        assertEquals(input, options.getConverterOptions().trueChar(), "The true character should be stored exactly as supplied");
    }

    @Test
    void testSetTrueCharacterIsChainableWithOtherBuilderMethods() {
        // given
        char trueChar = 'A';
        char falseChar = 'B';
        // when
        ReadOptions options = builder.setTrueCharacter(trueChar).setFalseCharacter(// another builder method to verify chaining
        falseChar).build();
        // then
        assertEquals(trueChar, options.getConverterOptions().trueChar(), "Chained setTrueCharacter should set the true character");
        assertEquals(falseChar, options.getConverterOptions().falseChar(), "Chained setFalseCharacter should set the false character");
    }

    @Test
    void testSetTrueCharacterThrowsWhenOptionsIsNull() throws Exception {
        // Simulate a corrupted builder where the private 'options' field is null.
        setPrivateField(builder, "options", null);
        // The method should throw NPE because it tries to dereference options.converterOptions.
        assertThrows(NullPointerException.class, () -> builder.setTrueCharacter('A'), "Calling setTrueCharacter when internal options is null should throw NPE");
    }

    @Test
    void testSetTrueCharacterThrowsWhenConverterOptionsIsNull() throws Exception {
        // Keep 'options' non‑null but nullify its inner 'converterOptions' field.
        // First obtain the DefaultReadOptions instance from the builder.
        Object optionsInstance = getPrivateField(builder, "options");
        assertNotNull(optionsInstance, "options should not be null before manipulation");
        // Null out the 'converterOptions' field inside DefaultReadOptions.
        setPrivateField(optionsInstance, "converterOptions", null);
        // Expect NPE when trying to set the true character.
        assertThrows(NullPointerException.class, () -> builder.setTrueCharacter('B'), "Calling setTrueCharacter when converterOptions is null should throw NPE");
    }
}