import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

class ReadOptionsBuilder_classLoader_Test {

    class MyCustomClassLoader extends ClassLoader {

        MyCustomClassLoader(ClassLoader parent) {
            super(parent);
        }
    }

    /**
     * Simple custom ClassLoader used in a few tests.
     */
//     class MyCustomClassLoader extends ClassLoader {

        MyCustomClassLoader(ClassLoader parent) {
            super(parent);
        }
    }

//     class MyCustomClassLoader extends ClassLoader {

        MyCustomClassLoader(ClassLoader parent) {
            super(parent);
        }
    }

    /**
     * Test that a non‑null ClassLoader is stored and returned correctly **
     */
//     @Test
//     void classLoaderSetsCustomClassLoader() {
//         // GIVEN – a builder and a distinct class loader
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         ClassLoader customLoader = new URLClassLoader(new URL[0], Thread.currentThread().getContextClassLoader());
//         // WHEN – the classLoader method is invoked
//         ReadOptionsBuilder returned = builder.classLoader(customLoader);
//         // THEN – the method returns the same builder (fluent API)
//         assertSame(builder, returned, "classLoader should return the same builder instance");
//         // AND – the built ReadOptions reflects the supplied class loader
//         ReadOptions readOptions = builder.build();
//         assertNotNull(readOptions, "Built ReadOptions must not be null");
//         assertEquals(customLoader, readOptions.getClassLoader(), "The ClassLoader set via builder must be returned by ReadOptions");
//     }

    /**
     * Test that a null argument causes the expected exception **
     */
//     @Test
//     void classLoaderRejectsNull() {
//         // GIVEN – a fresh builder
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // WHEN / THEN – passing null throws an IllegalArgumentException
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.classLoader(null), "Passing a null ClassLoader should throw IllegalArgumentException");
//         assertTrue(ex.getMessage().toLowerCase().contains("classloader"), "Exception message should mention 'classloader'");
//     }

    /**
     * Verify that a second call overwrites the previously stored ClassLoader **
     */
//     @Test
//     void classLoaderOverridesExistingLoader() throws Exception {
//         // GIVEN – two distinct class loaders
//         ClassLoader first = new URLClassLoader(new URL[0], Thread.currentThread().getContextClassLoader());
//         ClassLoader second = Thread.currentThread().getContextClassLoader();
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // WHEN – set the first loader, then the second loader
//         builder.classLoader(first).classLoader(second);
//         // THEN – the builder instance is still the same (fluent API)
//         assertSame(builder, builder, "Builder instance should remain identical after multiple calls");
//         // AND – the final ReadOptions contains the second loader
//         ReadOptions ro = builder.build();
//         assertEquals(second, ro.getClassLoader(), "The last supplied ClassLoader must replace the earlier one");
//     }

    /**
     * Ensure the method always returns the original builder instance **
     */
//     @Test
//     void classLoaderReturnsSameBuilderInstanceOnMultipleCalls() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         ClassLoader loader = new URLClassLoader(new URL[0]);
//         // Call the method twice and capture the returned references
//         ReadOptionsBuilder firstReturn = builder.classLoader(loader);
//         ReadOptionsBuilder secondReturn = builder.classLoader(loader);
//         // Both returns must be the exact same object as the original builder
//         assertSame(builder, firstReturn, "First call must return the original builder");
//         assertSame(builder, secondReturn, "Second call must also return the original builder");
//     }

    /**
     * Accept any ClassLoader implementation, e.g. a dynamic proxy **
     */
//     @Test
//     void classLoaderAcceptsProxyClassLoader() {
//         // Create a proxy that implements ClassLoader but does nothing special
//         ClassLoader proxyLoader = (ClassLoader) Proxy.newProxyInstance(ReadOptionsBuilder.class.getClassLoader(), new Class[] { ClassLoader.class }, new InvocationHandler() {
// 
//             @Override
//             public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
//                 // Delegate to the system class loader for all methods
//                 return method.invoke(ClassLoader.getSystemClassLoader(), args);
//             }
//         });
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.classLoader(proxyLoader);
//         ReadOptions ro = builder.build();
//         assertSame(proxyLoader, ro.getClassLoader(), "Proxy ClassLoader should be stored and returned unchanged");
//     }

    /**
     * The stored ClassLoader must survive subsequent builder configuration **
     */
//     @Test
//     void classLoaderRetainsAfterOtherSettings() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         ClassLoader loader = new URLClassLoader(new URL[0]);
//         // Set the loader first, then change another option
//         builder.classLoader(loader).allowNanAndInfinity(true);
//         ReadOptions ro = builder.build();
//         assertSame(loader, ro.getClassLoader(), "ClassLoader must remain unchanged after other builder settings");
//     }

    /**
     * Verify that the exact reference supplied is kept (no cloning/wrapping) **
     */
//     @Test
//     void classLoaderStoresExactReference() {
//         // Define a tiny custom ClassLoader subclass for identity testing
//         class MyCustomClassLoader extends ClassLoader {
// 
//             MyCustomClassLoader(ClassLoader parent) {
//                 super(parent);
//             }
//         }
//         MyCustomClassLoader custom = new MyCustomClassLoader(Thread.currentThread().getContextClassLoader());
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.classLoader(custom);
//         ReadOptions ro = builder.build();
//         assertSame(custom, ro.getClassLoader(), "Builder should keep the exact reference of the supplied ClassLoader");
//     }
}