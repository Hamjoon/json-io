package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class ReadOptionsBuilder_setFalseCharacter_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // use the public no‑arg constructor
        builder = new ReadOptionsBuilder();
    }

    /**
     * Provides a set of characters (including control, whitespace, Unicode and null)
     * together with a human‑readable description for the parameterized test.
     */
    private static Stream<Arguments> falseCharValues() {
        return Stream.of(// regular letters
        Arguments.of('Y', "regular character 'Y'"), // default zero character overridden
        Arguments.of('0', "character '0' overriding the default"), // Unicode null character (code point 0)
        Arguments.of('\u0000', "Unicode null character '\\u0000'"), // whitespace
        Arguments.of(' ', "space character"), // emoji surrogate high part (Java char can only hold a single 16‑bit unit)
        Arguments.of('\uD83D', "emoji surrogate high surrogate '\\uD83D' (part of 😀)"), // explicit Character object via constructor
        Arguments.of(new Character('Q'), "explicit Character instance 'Q'"));
    }

    @Test
    void setFalseCharacter_assignsGivenCharacter_andReturnsSameBuilder() {
        // given
        Character expected = 'X';
        // when
        ReadOptionsBuilder returned = builder.setFalseCharacter(expected);
        // obtain the immutable options
        ReadOptions built = builder.build();
        ConverterOptions convOpts = built.getConverterOptions();
        // then
        assertSame(builder, returned, "setFalseCharacter should return the same builder instance");
        assertEquals(expected, convOpts.falseChar(), "ConverterOptions.falseChar() should reflect the character supplied to setFalseCharacter");
    }

    @Test
    void setFalseCharacter_allowsNullValue() {
        // given
        Character expected = null;
        // when
        builder.setFalseCharacter(expected);
        ReadOptions built = builder.build();
        ConverterOptions convOpts = built.getConverterOptions();
        // then
        assertNull(convOpts.falseChar(), "ConverterOptions.falseChar() should be null when setFalseCharacter(null) is called");
    }

    @ParameterizedTest(name = "setFalseCharacter with {1}")
    @MethodSource("falseCharValues")
    void setFalseCharacter_variousInputs(Character ch, String description) {
        // when
        ReadOptionsBuilder returned = builder.setFalseCharacter(ch);
        ReadOptions built = builder.build();
        ConverterOptions convOpts = built.getConverterOptions();
        // then
        assertSame(builder, returned, "Fluent API must return the same builder");
        assertEquals(ch, convOpts.falseChar(), "falseChar should be set to the supplied value for case: " + description);
    }

    /**
     * Verify that passing {@code null} works (already covered by a dedicated test,
     * but we also include it here for completeness in the parameterized suite).
     */
    @Test
    void setFalseCharacter_nullIsAcceptedInParameterizedStyle() {
        builder.setFalseCharacter(null);
        ReadOptions built = builder.build();
        ConverterOptions convOpts = built.getConverterOptions();
        assertNull(convOpts.falseChar(), "falseChar must be null after setFalseCharacter(null)");
    }

    @Test
    void setFalseCharacter_multipleCalls_lastOneWins() {
        // first call
        builder.setFalseCharacter('A');
        // second call overrides the first
        builder.setFalseCharacter('B');
        ReadOptions built = builder.build();
        ConverterOptions convOpts = built.getConverterOptions();
        assertEquals('B', convOpts.falseChar(), "The second call to setFalseCharacter should overwrite the previous value");
    }

    @Test
    void setFalseCharacter_doesNotAffectTrueChar() {
        // change falseChar only
        builder.setFalseCharacter('Z');
        ReadOptions built = builder.build();
        ConverterOptions convOpts = built.getConverterOptions();
        // trueChar should stay at its default (CommonValues.CHARACTER_ONE)
        assertEquals(CommonValues.CHARACTER_ONE, convOpts.trueChar(), "trueChar must remain at its default value after setting falseChar");
        assertEquals('Z', convOpts.falseChar(), "falseChar should be set to 'Z'");
    }

    @Test
    void setFalseCharacter_usingNewCharacterConstructor_behavesLikeLiteral() {
        // using the explicit constructor form new Character('Q')
        Character ch = new Character('Q');
        builder.setFalseCharacter(ch);
        ReadOptions built = builder.build();
        ConverterOptions convOpts = built.getConverterOptions();
        assertEquals('Q', convOpts.falseChar(), "Character created via constructor should be stored correctly");
    }
}
