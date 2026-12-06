import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MetaUtils_safelyIgnoreException_2_Test {

    // symmetry with the provided template and to illustrate where they would go.
    @Mock
    Runnable mockRunnable;

    /**
     * Custom error used in a few scenarios.
     */
    class MyError extends Error {

        MyError(String m) {
            super(m);
        }
    }

    /**
     * Custom error used in a few scenarios.
     */
    @BeforeEach
    void setupBeforeEach() {
        reset(mockRunnable);
    }
}
