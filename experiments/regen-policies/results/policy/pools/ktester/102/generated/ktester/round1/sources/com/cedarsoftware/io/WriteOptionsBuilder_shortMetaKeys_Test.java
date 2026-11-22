package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_shortMetaKeys_Test {

    /**
     * Supplies true and false values for the parameterized test above.
     */
    private static Stream<Boolean> shortMetaKeyValues() {
        return Stream.of(true, false);
    }

    @Test
    void shortMetaKeys_true_isPropagatedToBuiltOptions() {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // when
        WriteOptions options = builder.shortMetaKeys(true).build();
        // then
        assertTrue(options.isShortMetaKeys(), "shortMetaKeys(true) should result in WriteOptions.isShortMetaKeys() returning true");
    }

    @Test
    void shortMetaKeys_false_isPropagatedToBuiltOptions() {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // when
        WriteOptions options = builder.shortMetaKeys(false).build();
        // then
        assertFalse(options.isShortMetaKeys(), "shortMetaKeys(false) should result in WriteOptions.isShortMetaKeys() returning false");
    }

    @Test
    void shortMetaKeys_methodIsChainable() {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // when
        WriteOptionsBuilder returned = builder.shortMetaKeys(true);
        // then
        assertSame(builder, returned, "shortMetaKeys should return the same builder instance to allow method chaining");
    }

    /**
     * Verify that a newly created builder produces options with shortMetaKeys disabled.
     */
    @Test
    void shortMetaKeys_default_isFalse() {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // when
        WriteOptions options = builder.build();
        // then
        assertFalse(options.isShortMetaKeys(), "A fresh WriteOptionsBuilder should have shortMetaKeys disabled by default");
    }

    /**
     * Parameterized test for true / false values ensuring the flag is propagated and the builder is chainable.
     */
    @ParameterizedTest
    @MethodSource("shortMetaKeyValues")
    void shortMetaKeys_boolean_isPropagatedAndChainable(boolean flag) {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // when
        WriteOptionsBuilder returned = builder.shortMetaKeys(flag);
        WriteOptions options = builder.build();
        // then
        assertSame(builder, returned, "shortMetaKeys should return the same builder instance for chaining");
        assertEquals(flag, options.isShortMetaKeys(), "shortMetaKeys(" + flag + ") should result in WriteOptions.isShortMetaKeys() returning " + flag);
    }

    /**
     * Verify that chaining two calls respects the last supplied value.
     */
    @Test
    void shortMetaKeys_chainedCalls_lastValueWins() {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // when
        // enable
        builder.shortMetaKeys(true).shortMetaKeys(// then disable
        false);
        WriteOptions options = builder.build();
        // then
        assertFalse(options.isShortMetaKeys(), "After chaining shortMetaKeys(true).shortMetaKeys(false) the final state should be false");
    }
}
