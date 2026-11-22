package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;

class ReadOptionsBuilder_allowNanAndInfinity_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up
        builder = null;
    }

    @Test
    void allowNanAndInfinity_true_setsOptionAndReturnsBuilder() {
        // Act
        ReadOptionsBuilder returned = builder.allowNanAndInfinity(true);
        // Assert fluent API returns the same builder instance
        assertSame(builder, returned, "allowNanAndInfinity should return the same builder instance");
        // Build the options and verify the flag
        ReadOptions options = builder.build();
        assertTrue(options.isAllowNanAndInfinity(), "ReadOptions should report allowNanAndInfinity as true after setting it to true");
    }

    @Test
    void allowNanAndInfinity_false_setsOptionAndReturnsBuilder() {
        // First set to true to ensure we can change it back to false
        builder.allowNanAndInfinity(true);
        // Act
        ReadOptionsBuilder returned = builder.allowNanAndInfinity(false);
        // Assert fluent API returns the same builder instance
        assertSame(builder, returned, "allowNanAndInfinity should return the same builder instance");
        // Build the options and verify the flag
        ReadOptions options = builder.build();
        assertFalse(options.isAllowNanAndInfinity(), "ReadOptions should report allowNanAndInfinity as false after setting it to false");
    }

    @Test
    void defaultAllowNanAndInfinity_isFalse() {
        // When the builder is built without calling allowNanAndInfinity(),
        // the default must be false.
        ReadOptions options = builder.build();
        assertFalse(options.isAllowNanAndInfinity(), "Default ReadOptions should have allowNanAndInfinity set to false");
    }

    @Test
    void allowNanAndInfinity_true_twice_idempotent() {
        builder.allowNanAndInfinity(true);
        // second call with same value
        builder.allowNanAndInfinity(true);
        ReadOptions options = builder.build();
        assertTrue(options.isAllowNanAndInfinity(), "Calling allowNanAndInfinity(true) twice should leave the flag true");
    }

    @Test
    void allowNanAndInfinity_false_twice_idempotent() {
        builder.allowNanAndInfinity(false);
        // second call with same value
        builder.allowNanAndInfinity(false);
        ReadOptions options = builder.build();
        assertFalse(options.isAllowNanAndInfinity(), "Calling allowNanAndInfinity(false) twice should leave the flag false");
    }

    @Test
    void allowNanAndInfinity_toggle_true_then_false() {
        builder.allowNanAndInfinity(true);
        // overwrite with false
        builder.allowNanAndInfinity(false);
        ReadOptions options = builder.build();
        assertFalse(options.isAllowNanAndInfinity(), "The second call should overwrite the first; final value must be false");
    }

    @Test
    void allowNanAndInfinity_toggle_false_then_true() {
        builder.allowNanAndInfinity(false);
        // overwrite with true
        builder.allowNanAndInfinity(true);
        ReadOptions options = builder.build();
        assertTrue(options.isAllowNanAndInfinity(), "The second call should overwrite the first; final value must be true");
    }

    @Test
    void allowNanAndInfinity_true_afterSettingCharset_keepsCharset() {
        // Set another option first
        builder.setCharset(StandardCharsets.UTF_8);
        // Now set the flag
        builder.allowNanAndInfinity(true);
        ReadOptions options = builder.build();
        // Verify the flag
        assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity should be true after being set");
        // Verify that the charset option is still present (via custom option accessor)
        Object charset = options.getCustomOption("charset");
        assertEquals(StandardCharsets.UTF_8, charset, "Charset option should remain UTF‑8 after calling allowNanAndInfinity");
    }

    @Test
    void mixedChaining_allowNanAndInfinity_andMaxDepth() {
        // Chain multiple calls, the last allowNanAndInfinity value should win
        builder.allowNanAndInfinity(true).maxDepth(10).allowNanAndInfinity(false);
        ReadOptions options = builder.build();
        // Final flag value must be false
        assertFalse(options.isAllowNanAndInfinity(), "The last allowNanAndInfinity(false) call should determine the final flag value");
        // Verify that the unrelated option (maxDepth) is preserved
        assertEquals(10, options.getMaxDepth(), "maxDepth should retain the value set in the chain");
    }

    @Test
    void allowNanAndInfinity_returnsSameBuilderInstance() {
        ReadOptionsBuilder returned = builder.allowNanAndInfinity(true);
        assertSame(builder, returned, "allowNanAndInfinity must return the same builder instance for fluent chaining");
    }
}
