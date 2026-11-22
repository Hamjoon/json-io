package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_missingFieldHandler_Test {

    @Mock
    JsonReader.MissingFieldHandler // injected by Mockito
    mockHandler;

    /**
     * Simple concrete implementation that records the last field/value it received.
     */
    private static class RecordingHandler implements JsonReader.MissingFieldHandler {

        String lastField;

        Object lastValue;

        // not used in tests but required by the interface
        Object lastTarget;

        @Override
        public void fieldMissing(Object target, String fieldName, Object value) {
            this.lastTarget = target;
            this.lastField = fieldName;
            this.lastValue = value;
        }
    }

    private static Stream<Arguments> provideHandlersForOverride() {
        return Stream.of(Arguments.of(new RecordingHandler(), new RecordingHandler()));
    }

    @Test
    void missingFieldHandlerIsStoredAndReturned() {
        // Build a ReadOptions instance with a custom MissingFieldHandler.
        ReadOptions options = new ReadOptionsBuilder().missingFieldHandler(mockHandler).build();
        // Verify that the handler set on the builder is the one returned by the built options.
        assertSame(mockHandler, options.getMissingFieldHandler(), "The MissingFieldHandler should be the same instance that was supplied to the builder.");
        // Also verify that the builder returns itself for method‑chaining (fluent API).
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertSame(builder, builder.missingFieldHandler(mockHandler), "missingFieldHandler should return the same builder instance for chaining.");
    }

    @Test
    void missingFieldHandlerDefaultsToNullWhenNotSet() {
        // Build a ReadOptions instance without configuring a MissingFieldHandler.
        ReadOptions options = new ReadOptionsBuilder().build();
        // The default value should be null.
        assertNull(options.getMissingFieldHandler(), "When not configured, the MissingFieldHandler should be null.");
    }

    @Test
    void missingFieldHandlerCanBeSetToNullExplicitly() {
        ReadOptions options = new ReadOptionsBuilder().missingFieldHandler(null).build();
        assertNull(options.getMissingFieldHandler(), "Explicitly setting the handler to null should result in a null value in the built options.");
    }

    @ParameterizedTest(name = "[{index}] Override handler from {0} to {1}")
    @MethodSource("provideHandlersForOverride")
    void missingFieldHandlerOverridesPreviousHandler(JsonReader.MissingFieldHandler first, JsonReader.MissingFieldHandler second) {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().// first assignment
        missingFieldHandler(first).// second overrides first
        missingFieldHandler(second);
        ReadOptions options = builder.build();
        assertSame(second, options.getMissingFieldHandler(), "The second call to missingFieldHandler should replace the previously stored handler.");
    }

    @Test
    void missingFieldHandlerSameInstanceAssignedTwice() {
        RecordingHandler handler = new RecordingHandler();
        ReadOptionsBuilder builder = new ReadOptionsBuilder().missingFieldHandler(// first assignment
        handler).// same instance again
        missingFieldHandler(handler);
        ReadOptions options = builder.build();
        assertSame(handler, options.getMissingFieldHandler(), "Assigning the same handler instance twice must keep the original reference.");
    }

    @Test
    void nullThenNonNullThenNullSequenceResultsInNull() {
        RecordingHandler handler = new RecordingHandler();
        ReadOptionsBuilder builder = new ReadOptionsBuilder().missingFieldHandler(null).missingFieldHandler(handler).// final assignment wins
        missingFieldHandler(null);
        ReadOptions options = builder.build();
        assertNull(options.getMissingFieldHandler(), "The last assignment (null) should win, resulting in a null handler.");
    }

    @Test
    void missingFieldHandlerCanBeProvidedAsLambda() {
        JsonReader.MissingFieldHandler lambdaHandler = (target, fieldName, value) -> {
            // no‑op lambda
        };
        ReadOptions options = new ReadOptionsBuilder().missingFieldHandler(lambdaHandler).build();
        assertNotNull(options.getMissingFieldHandler(), "A lambda implementation should be stored and returned as a non‑null handler.");
        assertSame(lambdaHandler, options.getMissingFieldHandler(), "The stored handler should be the exact lambda instance supplied.");
    }

    @Test
    void missingFieldHandlerAfterOtherOptionsPreservesAllSettings() {
        RecordingHandler handler = new RecordingHandler();
        ReadOptionsBuilder builder = new ReadOptionsBuilder().maxDepth(500).closeStream(false).missingFieldHandler(handler);
        ReadOptions options = builder.build();
        assertEquals(500, options.getMaxDepth(), "maxDepth should be preserved after setting the MissingFieldHandler.");
        assertFalse(options.isCloseStream(), "closeStream flag should be preserved after setting the MissingFieldHandler.");
        assertSame(handler, options.getMissingFieldHandler(), "The MissingFieldHandler should be stored correctly alongside other options.");
    }

    @Test
    void missingFieldHandlerSetterDoesNotInteractWithMockHandler() {
        // The mockHandler is injected by Mockito; we only verify that the builder does not call it.
        ReadOptions options = new ReadOptionsBuilder().missingFieldHandler(mockHandler).build();
        assertSame(mockHandler, options.getMissingFieldHandler(), "The built options must return the same mock instance that was supplied.");
        // No interaction should have happened during the setter call.
        verifyNoInteractions(mockHandler);
    }
}
