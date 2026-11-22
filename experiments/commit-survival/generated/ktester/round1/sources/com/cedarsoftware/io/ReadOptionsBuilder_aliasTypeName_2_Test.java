package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_aliasTypeName_2_Test {

    /**
     * Instance of the class under test, created fresh for each test method.
     */
    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN – a new builder in its default state.
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        builder = null;
    }

    @Test
    void aliasTypeName_returnsSameBuilderInstance() {
        // WHEN – the method is invoked with valid, non‑null arguments.
        ReadOptionsBuilder returned = builder.aliasTypeName("com.example.Foo", "FooAlias");
        // THEN – the returned instance is the same as the original builder (fluent API contract).
        assertSame(builder, returned, "aliasTypeName should return the same ReadOptionsBuilder instance to allow method chaining.");
    }

    @Test
    void aliasTypeName_acceptsMultipleCallsFluently() {
        // WHEN – the method is called multiple times in a chain.
        ReadOptionsBuilder chained = builder.aliasTypeName("com.example.Foo", "FooAlias").aliasTypeName("com.example.Bar", "BarAlias");
        // THEN – the final builder reference is still the original instance.
        assertSame(builder, chained, "Chaining aliasTypeName calls should retain the original builder instance.");
    }

    @Test
    void aliasTypeName_doesNotThrowWhenArgumentsAreEmptyStrings() {
        // WHEN / THEN – empty strings are accepted and no exception is thrown.
        assertDoesNotThrow(() -> builder.aliasTypeName("", ""), "aliasTypeName should handle empty string arguments without throwing.");
    }

    @Test
    void aliasTypeName_doesNotThrowWhenArgumentsAreNull() {
        // The implementation does not document null handling; this test verifies the current behaviour.
        // If the implementation changes to reject nulls, the test will fail, signalling a contract change.
        assertDoesNotThrow(() -> builder.aliasTypeName((String) null, (String) null), "aliasTypeName should handle null arguments without throwing (current implementation).");
    }
}
