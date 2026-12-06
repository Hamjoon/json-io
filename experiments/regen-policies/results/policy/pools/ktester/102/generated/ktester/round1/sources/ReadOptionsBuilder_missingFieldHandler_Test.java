package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_missingFieldHandler_Test {

    private ReadOptionsBuilder builder;

    @Mock
    private JsonReader.MissingFieldHandler mockHandler;

    @BeforeEach
    void setupBeforeEach() {
        builder = new ReadOptionsBuilder();
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references
        builder = null;
        builder = null;
    }

    private static Stream<Arguments> handlerProvider() {
        JsonReader.MissingFieldHandler lambda = (fieldName, reader, target) -> {
        };
        JsonReader.MissingFieldHandler mock = mock(JsonReader.MissingFieldHandler.class);
        return Stream.of(Arguments.of(null, null, "null handler"), Arguments.of(mock, mock, "mock handler"), Arguments.of(lambda, lambda, "lambda handler"));
    }

    @Test
    void missingFieldHandler_setsHandlerAndReturnsBuilder() {
        // Act
        ReadOptionsBuilder returned = builder.missingFieldHandler(mockHandler);
        // Assert chaining behavior
        assertSame(builder, returned, "missingFieldHandler should return the same builder instance for chaining");
        // Build the final ReadOptions and verify the handler was stored
        ReadOptions readOptions = builder.build();
        assertNotNull(readOptions, "Built ReadOptions should not be null");
        assertSame(mockHandler, readOptions.getMissingFieldHandler(), "The MissingFieldHandler set via the builder should be retrievable from the built ReadOptions");
    }

    @Test
    void missingFieldHandler_allowsNullHandler() {
        // Act
        builder.missingFieldHandler(null);
        ReadOptions readOptions = builder.build();
        // Assert that a null handler is correctly reflected
        assertNull(readOptions.getMissingFieldHandler(), "When a null MissingFieldHandler is supplied, the built ReadOptions should return null");
    }

    @Test
    @DisplayName("Successive calls override previous handler")
    void successiveCallsOverridePreviousHandler() {
        JsonReader.MissingFieldHandler first = mock(JsonReader.MissingFieldHandler.class);
        JsonReader.MissingFieldHandler second = mock(JsonReader.MissingFieldHandler.class);
        builder.missingFieldHandler(first).missingFieldHandler(// second should win
        second);
        ReadOptions readOptions = builder.build();
        assertSame(second, readOptions.getMissingFieldHandler(), "The second call should replace the first; the built ReadOptions must contain the second handler");
    }

    @Test
    @DisplayName("Fluent interface works across multiple configuration methods")
    void fluentInterfaceWithOtherOptions() {
        JsonReader.MissingFieldHandler lambdaHandler = (fieldName, reader, target) -> {
            // no‑op lambda for test purposes
        };
        // chain several builder methods
        ReadOptionsBuilder returned = builder.missingFieldHandler(lambdaHandler).allowNanAndInfinity(true).maxDepth(10);
        assertSame(builder, returned, "All configuration methods must return the original builder instance");
        ReadOptions readOptions = builder.build();
        assertSame(lambdaHandler, readOptions.getMissingFieldHandler(), "Lambda handler must be stored unchanged");
        assertTrue(readOptions.isAllowNanAndInfinity(), "allowNanAndInfinity(true) should be reflected in the built options");
        assertEquals(10, readOptions.getMaxDepth(), "maxDepth(10) should be reflected in the built options");
    }

    @Test
    @DisplayName("Clearing a previously set handler with null works and does not affect earlier built options")
    void clearHandlerWithNullAndVerifyIsolationBetweenBuilds() {
        JsonReader.MissingFieldHandler handlerA = mock(JsonReader.MissingFieldHandler.class);
        // First build with a handler
        builder.missingFieldHandler(handlerA);
        ReadOptions firstOptions = builder.build();
        assertSame(handlerA, firstOptions.getMissingFieldHandler(), "First built options must contain handlerA");
        // Clear the handler and build again
        builder.missingFieldHandler(null);
        ReadOptions secondOptions = builder.build();
        assertNull(secondOptions.getMissingFieldHandler(), "Second built options must have a null MissingFieldHandler after clearing");
        // Ensure the first options still hold the original handler
        assertSame(handlerA, firstOptions.getMissingFieldHandler(), "First options should remain unchanged after subsequent builder modifications");
    }

    @Test
    @DisplayName("Multiple successive calls keep only the last supplied handler")
    void multipleSuccessiveCallsKeepLastHandler() {
        JsonReader.MissingFieldHandler h1 = mock(JsonReader.MissingFieldHandler.class);
        JsonReader.MissingFieldHandler h2 = mock(JsonReader.MissingFieldHandler.class);
        JsonReader.MissingFieldHandler h3 = mock(JsonReader.MissingFieldHandler.class);
        builder.missingFieldHandler(h1).missingFieldHandler(h2).missingFieldHandler(h3);
        ReadOptions readOptions = builder.build();
        assertSame(h3, readOptions.getMissingFieldHandler(), "Only the last supplied handler (h3) should be retained");
    }

    @Test
    @DisplayName("Object identity of builder after calling missingFieldHandler")
    void builderIdentityAfterMissingFieldHandler() {
        JsonReader.MissingFieldHandler handlerX = mock(JsonReader.MissingFieldHandler.class);
        ReadOptionsBuilder afterCall = builder.missingFieldHandler(handlerX);
        assertSame(builder, afterCall, "The object returned by missingFieldHandler(handlerX) must be identical to the original builder");
    }

    @Test
    @DisplayName("Lambda handler is stored and retrieved without alteration")
    void lambdaHandlerIsStoredUnchanged() {
        JsonReader.MissingFieldHandler lambdaHandler = (fieldName, reader, target) -> {
            // simple no‑op lambda
        };
        builder.missingFieldHandler(lambdaHandler);
        ReadOptions readOptions = builder.build();
        assertSame(lambdaHandler, readOptions.getMissingFieldHandler(), "The exact lambda instance supplied should be stored and returned unchanged");
    }

    @ParameterizedTest(name = "missingFieldHandler stores {2}")
    @MethodSource("handlerProvider")
    @DisplayName("Parameterized test for various handler types")
    void parameterizedHandlerTest(JsonReader.MissingFieldHandler supplied, JsonReader.MissingFieldHandler expected, String description) {
        builder.missingFieldHandler(supplied);
        ReadOptions ro = builder.build();
        assertSame(expected, ro.getMissingFieldHandler(), "Handler stored should match the supplied " + description);
    }
}