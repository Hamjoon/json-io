package com.cedarsoftware.io;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class ReadOptionsBuilder_setFalseCharacter_Test{

    private ReadOptionsBuilder builder;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test to avoid state leakage
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to release
    }

    /**
     * Verify that {@code setFalseCharacter(Character)} stores the supplied character
     * in the underlying {@link ReadOptionsBuilder.DefaultConverterOptions} and that the
     * method returns the same builder instance (fluent API).
     */
    @Test
    void setFalseCharacter_setsValueAndReturnsBuilder() {
        Character expected = 'Z';

        // invoke the method under test
        ReadOptionsBuilder result = builder.setFalseCharacter(expected);

        // the builder should be returned (fluent)
        assertSame(builder, result, "setFalseCharacter should return the same builder instance");

        // build the ReadOptions and inspect the falseChar via the public API
        ReadOptions readOptions = builder.build();

        // The concrete type is package‑private, but our test resides in the same package,
        // so we can safely cast.
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;

        // The converter options are exposed through a public getter.
        ReadOptionsBuilder.DefaultConverterOptions converterOptions =
                (ReadOptionsBuilder.DefaultConverterOptions) internal.getConverterOptions();

        assertEquals(expected, converterOptions.falseChar(),
                "The falseChar should be set to the value passed to setFalseCharacter");
    }

    /**
     * Verify that passing {@code null} clears the false character setting.
     */
    @Test
    void setFalseCharacter_withNull_clearsValue() {
        // set a non‑null value first to ensure the field changes
        builder.setFalseCharacter('A');

        // now set it to null
        builder.setFalseCharacter(null);

        ReadOptions readOptions = builder.build();
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        ReadOptionsBuilder.DefaultConverterOptions converterOptions =
                (ReadOptionsBuilder.DefaultConverterOptions) internal.getConverterOptions();

        assertNull(converterOptions.falseChar(),
                "The falseChar should be null after setFalseCharacter(null) is called");
    }
}