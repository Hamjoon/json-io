package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_showTypeInfoMinimal_Test {

    /**
     * Builder instance used in the tests.
     */
    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh builder for each test guarantees isolation.
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the builder reference – helps the GC in long test suites.
        builder = null;
    }

    /**
     * Verifies that {@code showTypeInfoMinimal()} configures the resulting
     * {@link WriteOptions} to use the {@code MINIMAL} {@link WriteOptions.ShowType}
     * strategy.
     *
     * The builder defaults to {@code MINIMAL}, but the test also checks that
     * the method correctly overrides a previously‑set value (e.g. {@code ALWAYS}).
     */
    @Test
    void showTypeInfoMinimal_setsMinimalShowType() {
        // Arrange – first set a different show‑type to ensure the method really changes it.
        WriteOptionsBuilder returnedFromAlways = builder.showTypeInfoAlways();
        assertSame(builder, returnedFromAlways, "showTypeInfoAlways() should return the same builder instance for chaining");
        // Act – switch back to minimal and capture the returned builder.
        WriteOptionsBuilder returnedFromMinimal = builder.showTypeInfoMinimal();
        assertSame(builder, returnedFromMinimal, "showTypeInfoMinimal() should return the same builder instance for chaining");
        WriteOptions options = builder.build();
        // Assert – the built options must report minimal type showing and not always/never.
        assertTrue(options.isMinimalShowingType(), "showTypeInfoMinimal() should configure WriteOptions to use MINIMAL show type");
        assertFalse(options.isAlwaysShowingType(), "After calling showTypeInfoMinimal(), isAlwaysShowingType() must be false");
        assertFalse(options.isNeverShowingType(), "After calling showTypeInfoMinimal(), isNeverShowingType() must be false");
    }

    /**
     * A sanity check that a newly created builder (without any prior
     * configuration) already yields MINIMAL when {@code showTypeInfoMinimal()}
     * is invoked. This confirms the method does not break the default state.
     */
    @Test
    void showTypeInfoMinimal_onFreshBuilder_isMinimal() {
        // Act – call the method on a brand‑new builder.
        WriteOptionsBuilder freshBuilder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = freshBuilder.showTypeInfoMinimal();
        // Verify fluent API contract.
        assertSame(freshBuilder, returned, "showTypeInfoMinimal() should return the same builder instance for chaining");
        WriteOptions options = freshBuilder.build();
        // Assert – minimal show type should be active, others inactive.
        assertTrue(options.isMinimalShowingType(), "A fresh builder after calling showTypeInfoMinimal() must have MINIMAL show type");
        assertFalse(options.isAlwaysShowingType(), "A fresh builder after calling showTypeInfoMinimal() must not have ALWAYS show type");
        assertFalse(options.isNeverShowingType(), "A fresh builder after calling showTypeInfoMinimal() must not have NEVER show type");
    }
}
