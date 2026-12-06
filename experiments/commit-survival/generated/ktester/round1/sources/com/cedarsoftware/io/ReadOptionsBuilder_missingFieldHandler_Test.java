package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_missingFieldHandler_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        builder = null;
    }

    /**
     * Supplies a non‑null mock handler and a {@code null} value for the
     * {@link #missingFieldHandler_setsHandlerAndReturnsBuilder(JsonReader.MissingFieldHandler)} test.
     */
    static Stream<Arguments> missingFieldHandlerProvider() {
        JsonReader.MissingFieldHandler mockHandler = mock(JsonReader.MissingFieldHandler.class);
        return Stream.of(Arguments.of(mockHandler), Arguments.of((JsonReader.MissingFieldHandler) null));
    }

    @Test
    void missingFieldHandler_setsHandlerAndReturnsBuilder() {
        // GIVEN – a mock MissingFieldHandler
        JsonReader.MissingFieldHandler handler = mock(JsonReader.MissingFieldHandler.class);
        // WHEN – set the handler
        ReadOptionsBuilder returned = builder.missingFieldHandler(handler);
        // THEN – the builder returns itself (fluent API)
        assertSame(builder, returned, "missingFieldHandler should return the same builder instance for method chaining");
        // AND – the built ReadOptions contains exactly the handler we supplied
        ReadOptions built = builder.build();
        assertSame(handler, built.getMissingFieldHandler(), "The MissingFieldHandler stored in the built ReadOptions should be the same instance that was supplied");
    }

    @Test
    void missingFieldHandler_allowsNullHandler() {
        // GIVEN
        JsonReader.MissingFieldHandler handler = null;
        // WHEN
        builder.missingFieldHandler(handler);
        ReadOptions built = builder.build();
        // THEN
        assertNull(built.getMissingFieldHandler(), "A null MissingFieldHandler should be stored as null in the built ReadOptions");
    }

    /**
     * Verifies that a later call to {@code missingFieldHandler(...)} overwrites any
     * previously configured handler.
     */
    @Test
    void missingFieldHandler_overwritesPreviousHandler() {
        // GIVEN – two distinct mock handlers
        JsonReader.MissingFieldHandler firstHandler = mock(JsonReader.MissingFieldHandler.class);
        JsonReader.MissingFieldHandler secondHandler = mock(JsonReader.MissingFieldHandler.class);
        // WHEN – set the first, then the second handler
        builder.missingFieldHandler(firstHandler);
        builder.missingFieldHandler(secondHandler);
        // THEN – the second handler is the one retained after building
        ReadOptions built = builder.build();
        assertSame(secondHandler, built.getMissingFieldHandler(), "The later MissingFieldHandler should overwrite the earlier one");
    }
}