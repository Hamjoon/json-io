package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.io.*;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.fail;

@ExtendWith(MockitoExtension.class)
class StackTraceElementFactory_isObjectFinal_Test {

    /**
     * The factory instance used in the tests.
     */
    private StackTraceElementFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory for each test to guarantee isolation.
        factory = new StackTraceElementFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        factory = null;
    }

    @Test
    void isObjectFinal_returnsTrue() {
        // GIVEN a freshly created StackTraceElementFactory (handled in @BeforeEach)
        // WHEN the isObjectFinal method is invoked
        boolean result = factory.isObjectFinal();
        // THEN the result must be true
        assertThat(result).isTrue();
    }

    @Test
    void isObjectFinal_isConsistentlyTrueAcrossMultipleInstances() {
        // GIVEN several independent factory instances
        StackTraceElementFactory factoryA = new StackTraceElementFactory();
        StackTraceElementFactory factoryB = new StackTraceElementFactory();
        // WHEN invoking isObjectFinal on each instance
        boolean resultA = factoryA.isObjectFinal();
        boolean resultB = factoryB.isObjectFinal();
        // THEN both results are true
        assertThat(resultA).isTrue();
        assertThat(resultB).isTrue();
    }

    @Test
    void isObjectFinal_viaInterfaceReference_returnsTrue() {
        // GIVEN a reference to the factory through the JsonReader.ClassFactory interface
        JsonReader.ClassFactory ifaceFactory = new StackTraceElementFactory();
        // WHEN the method is called via the interface
        boolean result = ifaceFactory.isObjectFinal();
        // THEN the result must be true
        assertThat(result).isTrue();
    }

    @Test
    void isObjectFinal_reflectionInvocation_returnsTrue() throws Exception {
        // GIVEN a Method object for the private (actually public) isObjectFinal method
        Method method = StackTraceElementFactory.class.getMethod("isObjectFinal");
        // WHEN invoking the method via reflection
        Object rawResult = method.invoke(factory);
        // THEN the returned Boolean must be true
        assertThat(rawResult).isInstanceOf(Boolean.class);
        assertThat((Boolean) rawResult).isTrue();
    }

    @Test
    void isObjectFinal_afterSerializationDeserialization_returnsTrue() {
        // GIVEN a serialized form of the factory
        byte[] serialized;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(factory);
            out.flush();
            serialized = bos.toByteArray();
        } catch (NotSerializableException e) {
            // The class is not Serializable – this is a failure of the test contract.
            fail("StackTraceElementFactory must be Serializable for this test, but it is not.", e);
            // unreachable, added for clarity
            return;
        } catch (IOException e) {
            fail("Unexpected I/O error during serialization.", e);
            return;
        }
        // WHEN deserializing the bytes back into an object
        StackTraceElementFactory deserializedFactory;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(serialized);
            ObjectInputStream in = new ObjectInputStream(bis)) {
            deserializedFactory = (StackTraceElementFactory) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            fail("Deserialization failed.", e);
            return;
        }
        // THEN the deserialized instance must still report true
        assertThat(deserializedFactory.isObjectFinal()).isTrue();
    }

    @Test
    void isObjectFinal_concurrentCalls_allReturnTrue() throws InterruptedException, ExecutionException {
        // GIVEN a thread pool and a shared factory instance
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<Boolean>> tasks = new ArrayList<>();
        // Each task simply calls isObjectFinal()
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> factory.isObjectFinal());
        }
        // WHEN all tasks are executed concurrently
        List<Future<Boolean>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        // THEN every future must contain true
        for (Future<Boolean> future : futures) {
            assertThat(future.get()).isTrue();
        }
    }
}
