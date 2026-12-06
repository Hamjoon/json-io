package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_skipNullFields_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make any accidental reuse obvious.
        builder = null;
    }

    @Test
    void skipNullFields_true_isReflectedInBuiltOptions() {
        // given
        boolean expected = true;
        // when
        WriteOptions options = builder.skipNullFields(expected).build();
        // then
        assertTrue(options.isSkipNullFields(), "skipNullFields(true) should result in isSkipNullFields() returning true");
    }

    @Test
    void skipNullFields_false_isReflectedInBuiltOptions() {
        // given
        boolean expected = false;
        // when
        WriteOptions options = builder.skipNullFields(expected).build();
        // then
        assertFalse(options.isSkipNullFields(), "skipNullFields(false) should result in isSkipNullFields() returning false");
    }

    @Test
    void skipNullFields_returnsSameBuilderInstance_forFluentChaining() {
        // when
        WriteOptionsBuilder returned = builder.skipNullFields(true);
        // then
        assertSame(builder, returned, "skipNullFields should return the same WriteOptionsBuilder instance to allow method chaining");
    }

    @Test
    void defaultSkipNullFields_isFalseWhenMethodNotInvoked() {
        // when
        WriteOptions options = builder.build();
        // then
        assertFalse(options.isSkipNullFields(), "By default, skipNullFields should be false if the builder method is never called");
    }

    @Test
    void skipNullFields_overridesPreviousValue() {
        // Set true first, then false
        WriteOptions options = builder.skipNullFields(true).skipNullFields(false).build();
        assertFalse(options.isSkipNullFields(), "A subsequent call to skipNullFields(false) should override a previous true setting");
    }

    @Test
    void skipNullFields_independenceBetweenBuilders() {
        // Builder A: set true
        WriteOptionsBuilder builderA = new WriteOptionsBuilder();
        WriteOptions optionsA = builderA.skipNullFields(true).build();
        // Builder B: never set (default)
        WriteOptionsBuilder builderB = new WriteOptionsBuilder();
        WriteOptions optionsB = builderB.build();
        assertTrue(optionsA.isSkipNullFields(), "Builder A should report skipNullFields == true");
        assertFalse(optionsB.isSkipNullFields(), "Builder B (new instance) should retain the default false");
    }

    @Test
    void skipNullFields_builderChainingWithOtherOptions() {
        // Chain several options together
        WriteOptions options = builder.prettyPrint(true).skipNullFields(true).shortMetaKeys(true).build();
        assertAll("All chained options should be reflected", () -> assertTrue(options.isPrettyPrint(), "prettyPrint(true) should be true"), () -> assertTrue(options.isSkipNullFields(), "skipNullFields(true) should be true"), () -> assertTrue(options.isShortMetaKeys(), "shortMetaKeys(true) should be true"));
    }

    @Test
    void skipNullFields_immutabilityAfterBuild() {
        // First build with true
        WriteOptions options1 = builder.skipNullFields(true).build();
        // Change builder to false and build again
        WriteOptions options2 = builder.skipNullFields(false).build();
        // Verify that the first options instance remains unchanged
        assertAll("First built options must stay immutable", () -> assertTrue(options1.isSkipNullFields(), "options1 should retain skipNullFields == true"), () -> assertFalse(options2.isSkipNullFields(), "options2 should reflect the later false setting"));
    }

    @Test
    void skipNullFields_idempotentTrue() {
        // Call skipNullFields(true) twice
        WriteOptions options = builder.skipNullFields(true).skipNullFields(true).build();
        assertTrue(options.isSkipNullFields(), "Calling skipNullFields(true) twice should leave the flag true");
    }

    @Test
    void skipNullFields_doesNotAffectOtherFlags() {
        WriteOptions options = builder.skipNullFields(true).build();
        assertAll("Other flags should remain at their defaults", () -> assertFalse(options.isPrettyPrint(), "prettyPrint should stay false by default"), () -> assertFalse(options.isShortMetaKeys(), "shortMetaKeys should stay false by default"));
    }
}
