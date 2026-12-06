package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.Collection;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class ByteArrayWriter_hasPrimitiveForm_Test {

    private ByteArrayWriter writer;

    @Mock
    private WriterContext mockContext;

    /**
     * Minimal concrete implementation of the {@link WriterContext} interface.
     * Only the abstract {@code getObjsReferenced()} method is supplied; all other
     * methods (if any) are defaulted by the interface or are irrelevant for the
     * tests.
     */
//     private static class SimpleWriterContext implements WriterContext {

        @Override
        public Map<Object, Long> getObjsReferenced() {
            // The real implementation is irrelevant for the tests – an empty map is safe.
            return Collections.emptyMap();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        writer = new ByteArrayWriter();
        // mockContext is injected by MockitoExtension
    }

    @AfterEach
    void teardownAfterEach() {
        writer = null;
    }

    /**
     * Supplies a {@link Stream} of arguments for the parameterized test above.
     *
     * The set covers:
     * <ul>
     *   <li>Fresh real WriterContext instance</li>
     *   <li>Null reference</li>
     *   <li>Mockito mock</li>
     *   <li>Mockito spy wrapping a real instance</li>
     *   <li>Mock that throws on any method call</li>
     *   <li>Dynamic proxy that throws on any method call</li>
     *   <li>Anonymous subclass overriding {@code toString()} to throw</li>
     * </ul>
     */
    private static Stream<Arguments> provideContexts() {
        // 1. Standard fresh instance
        WriterContext fresh = new SimpleWriterContext();
        // 2. Null context
        WriterContext nullCtx = null;
        // 3. Simple Mockito mock
        WriterContext mock = Mockito.mock(WriterContext.class);
        // 4. Mockito spy (real object with spying capabilities)
        WriterContext spy = Mockito.spy(new SimpleWriterContext());
        // 5. Mock that throws RuntimeException for any method invocation
        Answer<Object> throwingAnswer = invocation -> {
            throw new RuntimeException("unexpected call");
        };
        WriterContext throwingMock = Mockito.mock(WriterContext.class, throwingAnswer);
        // 6. Dynamic proxy that throws UnsupportedOperationException for any method
        InvocationHandler handler = (proxy, method, args) -> {
            throw new UnsupportedOperationException("proxy method not supported");
        };
        WriterContext proxy = (WriterContext) Proxy.newProxyInstance(WriterContext.class.getClassLoader(), new Class[] { WriterContext.class }, handler);
        // 7. Anonymous subclass overriding toString() to throw
        WriterContext badToString = new SimpleWriterContext() {

            @Override
            public String toString() {
                throw new RuntimeException("toString failure");
            }
        };
        return Stream.of(Arguments.of(fresh, "Standard case: fresh WriterContext instance should yield true."), Arguments.of(nullCtx, "Edge case: null WriterContext should still yield true."), Arguments.of(mock, "Mocked WriterContext should yield true."), Arguments.of(spy, "Spy of WriterContext should yield true."), Arguments.of(throwingMock, "Exception‑throwing mock should still yield true."), Arguments.of(proxy, "Dynamic proxy throwing on any method should still yield true."), Arguments.of(badToString, "Anonymous subclass with failing toString should still yield true."));
    }

    @Test
    void hasPrimitiveForm_returnsTrue_forMockedContext() {
        // GIVEN – writer and a mocked WriterContext are prepared in @BeforeEach
        // WHEN
        boolean result = writer.hasPrimitiveForm(mockContext);
        // THEN
        assertTrue(result, "hasPrimitiveForm should always return true");
    }

    @Test
    void hasPrimitiveForm_returnsTrue_forNullContext() {
        // GIVEN – a null WriterContext
        // WHEN
        boolean result = writer.hasPrimitiveForm(null);
        // THEN
        assertTrue(result, "hasPrimitiveForm should return true even when context is null");
    }

    /**
     * Parameterized test that runs {@code hasPrimitiveForm} against a collection of
     * different {@link WriterContext} implementations / test doubles.
     *
     * Each argument is paired with a human‑readable description that is used as the
     * assertion message, making failures easy to diagnose.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideContexts")
    void hasPrimitiveForm_variousContexts(WriterContext context, String description) {
        // WHEN
        boolean result = writer.hasPrimitiveForm(context);
        // THEN
        assertTrue(result, description);
    }
}