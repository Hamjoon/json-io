package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_Test {

    /**
     * Simple class used only for this test.
     */
    private static class Dummy {
    }

    /**
     * Additional dummy classes used in the JSON‑driven test cases.
     */
    private static class CustomClass {
    }

    private static class ConcurrentTestClass {
    }

    /**
     * Ensure the static set is empty before each test.
     */
    @BeforeEach
    void clearBaseSet() throws Exception {
        getBaseSet().clear();
    }

    /**
     * After each test we clean the static {@code BASE_NOT_CUSTOM_WRITTEN} set so that
     * other tests are not polluted.  The field is private, therefore we use reflection
     * (which does not invoke any private method – it only accesses the field value).
     */
    @AfterEach
    void cleanup() throws Exception {
        // Obtain the private static field that holds the permanent set
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_WRITTEN");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) f.get(null);
        set.remove(Dummy.class);
    }

    /**
     * Helper that hides the exact API of {@link WriteOptions} for the
     * “not‑custom‑written” check.  The real class provides a method
     * {@code isNotCustomWrittenClass(Class<?>)}; if the name changes the
     * compilation will fail, alerting us to update the test.
     */
    private static boolean isNotCustomWritten(WriteOptions opts, Class<?> clazz) {
        try {
            // The method exists in the library; we invoke it via reflection to avoid a direct
            // compile‑time dependency on its exact signature.
            return (boolean) WriteOptions.class.getMethod("isNotCustomWrittenClass", Class.class).invoke(opts, clazz);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to invoke isNotCustomWrittenClass on WriteOptions", e);
        }
    }

    private static Stream<Arguments> simpleAddProvider() {
        return Stream.of(Arguments.of(String.class, "java.lang.String"), Arguments.of(int.class, "int primitive"), Arguments.of(String[].class, "String array"), Arguments.of(List.class, "interface List"), Arguments.of(java.time.DayOfWeek.class, "enum DayOfWeek"));
    }

    @Test
    void testAddPermanentNotCustomWrittenClass() {
        // Verify that the class is *not* present before we add it
        WriteOptions before = new WriteOptionsBuilder().build();
        assertFalse(isNotCustomWritten(before, Dummy.class), "Dummy should not be marked as not‑custom‑written before the static call");
        // Call the static method under test
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Dummy.class);
        // A new builder must pick up the change
        WriteOptions after = new WriteOptionsBuilder().build();
        assertTrue(isNotCustomWritten(after, Dummy.class), "Dummy should be marked as not‑custom‑written after the static call");
    }

    /**
     * Helper to obtain the private static {@code BASE_NOT_CUSTOM_WRITTEN} set.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getBaseSet() throws Exception {
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_WRITTEN");
        f.setAccessible(true);
        return (Set<Class<?>>) f.get(null);
    }

    @ParameterizedTest(name = "[{index}] add {1}")
    @MethodSource("simpleAddProvider")
    void testAddPermanentNotCustomWrittenClass_Simple(Class<?> clazz, String description) throws Exception {
        // Verify the set is empty initially
        Set<Class<?>> set = getBaseSet();
        assertTrue(set.isEmpty(), "Set should start empty");
        // Invoke the static method under test
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(clazz);
        // Verify that the class was added
        assertTrue(set.contains(clazz), "Set must contain the added class: " + description);
        assertEquals(1, set.size(), "Set size must be exactly 1 after single addition");
    }

    @Test
    void testAddPermanentNotCustomWrittenClass_Null() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNotCustomWrittenClass(null), "Adding null should throw NullPointerException");
    }

    @Test
    void testAddPermanentNotCustomWrittenClass_Duplicate() throws Exception {
        Set<Class<?>> set = getBaseSet();
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(ArrayList.class);
        // duplicate
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(ArrayList.class);
        assertEquals(1, set.size(), "Set size must remain 1 after duplicate addition");
        assertTrue(set.contains(ArrayList.class), "ArrayList must be present in the set");
    }

    @Test
    void testAddPermanentNotCustomWrittenClass_MultipleAddsMaintainPrevious() throws Exception {
        Set<Class<?>> set = getBaseSet();
        // first addition
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(String.class);
        assertTrue(set.contains(String.class), "String must be present after first addition");
        // second addition – a different class
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(CustomClass.class);
        assertTrue(set.contains(CustomClass.class), "CustomClass must be present after second addition");
        // both must coexist
        assertEquals(2, set.size(), "Set must contain both classes after two distinct additions");
    }

    @Test
    void testAddPermanentNotCustomWrittenClass_MultipleDistinctAdds() throws Exception {
        Set<Class<?>> set = getBaseSet();
        Class<?>[] classes = { Integer.class, Double.class, Boolean.class };
        for (int i = 0; i < classes.length; i++) {
            WriteOptionsBuilder.addPermanentNotCustomWrittenClass(classes[i]);
            assertTrue(set.contains(classes[i]), "Set must contain " + classes[i].getSimpleName());
            assertEquals(i + 1, set.size(), "Set size should be " + (i + 1) + " after adding " + (i + 1) + " distinct class(es)");
        }
    }

    @Test
    void testAddPermanentNotCustomWrittenClass_ConcurrentAdds() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        Set<Class<?>> set = getBaseSet();
        Callable<Void> task = () -> {
            WriteOptionsBuilder.addPermanentNotCustomWrittenClass(ConcurrentTestClass.class);
            return null;
        };
        List<Callable<Void>> tasks = Collections.nCopies(THREAD_COUNT, task);
        // invoke all tasks concurrently
        executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // Verify that the class appears exactly once
        assertEquals(1, set.size(), "Set size must be 1 after concurrent additions of the same class");
        assertTrue(set.contains(ConcurrentTestClass.class), "Set must contain ConcurrentTestClass after concurrent additions");
    }
}