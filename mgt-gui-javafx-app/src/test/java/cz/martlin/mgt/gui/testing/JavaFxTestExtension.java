package cz.martlin.mgt.gui.testing;

import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;

/**
 * JUnit 5 extension for JavaFX tests: starts the JavaFX toolkit once per JVM (safe to apply to
 * multiple test classes) and runs every intercepted test method (and {@code @BeforeEach} / {@code
 * @AfterEach} method) synchronously on the JavaFX application thread, so test bodies can call
 * JavaFX APIs directly without wrapping themselves in {@code Platform.runLater}. Register with
 * {@code @ExtendWith(JavaFxTestExtension.class)}.
 *
 * <p>Also provides each test with a fresh, off-screen {@link Stage}: created before each test,
 * injected into any test (or {@code @BeforeEach} / {@code @AfterEach}) method declaring a {@code
 * Stage} parameter, and hidden after the test. The test only sets its scene and shows it.
 *
 * <p>Mirrors the {@code cz.martlin.mgt.engine.testing} convention in the engine library; test-scope
 * only.
 */
public final class JavaFxTestExtension
        implements BeforeAllCallback, BeforeEachCallback, AfterEachCallback, ParameterResolver, InvocationInterceptor {

    /** Store namespace holding the per-test stage. */
    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(JavaFxTestExtension.class);

    /** Store key of the per-test stage. */
    private static final String STAGE_KEY = "stage";

    /** Off-screen position of the per-test stage, so tests don't flash windows on the screen. */
    private static final double OFF_SCREEN_POSITION = -10_000;

    /**
     * Starts the JavaFX toolkit if it isn't already running, and disables implicit exit so a
     * test's stage being hidden doesn't shut the toolkit down for subsequent test classes in the
     * same JVM. Called once per test class.
     *
     * @param context the extension context of the test class about to run
     */
    @Override
    public void beforeAll(ExtensionContext context) {
        try {
            Platform.startup(() -> Platform.setImplicitExit(false));
        } catch (IllegalStateException alreadyStarted) {
            // JavaFX toolkit already running from an earlier test class in this JVM - fine.
        }
    }

    /**
     * Creates the per-test off-screen stage (on the JavaFX application thread, as JavaFX
     * requires) and stores it for {@link #resolveParameter} and {@link #afterEach}.
     *
     * @param context the extension context of the test about to run
     * @throws Exception whatever creating the stage threw
     */
    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        AtomicReference<Stage> stageReference = new AtomicReference<>();
        runOnFxThreadAndWait(() -> stageReference.set(createStage()));

        ExtensionContext.Store store = context.getStore(NAMESPACE);
        store.put(STAGE_KEY, stageReference.get());
    }

    /**
     * Hides the per-test stage, if one was created.
     *
     * @param context the extension context of the test that just ran
     * @throws Exception whatever hiding the stage threw
     */
    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        ExtensionContext.Store store = context.getStore(NAMESPACE);
        Stage stage = store.remove(STAGE_KEY, Stage.class);
        if (stage == null) {
            return;
        }

        runOnFxThreadAndWait(stage::hide);
    }

    /**
     * Tells whether the given parameter is the per-test stage.
     *
     * @param parameterContext the parameter to resolve
     * @param extensionContext unused; required by the {@link ParameterResolver} contract
     * @return {@code true} if the parameter is of type {@link Stage}
     */
    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        Class<?> type = parameterContext.getParameter().getType();
        return type == Stage.class;
    }

    /**
     * Returns the per-test stage.
     *
     * @param parameterContext unused; required by the {@link ParameterResolver} contract
     * @param extensionContext the extension context of the current test
     * @return the per-test stage
     */
    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        ExtensionContext.Store store = extensionContext.getStore(NAMESPACE);
        return store.get(STAGE_KEY, Stage.class);
    }

    /**
     * Runs the intercepted test method on the JavaFX application thread, blocking the test thread
     * until it completes and rethrowing whatever it threw (assertion failures included) so JUnit
     * reports the original failure, not a wrapper around it.
     *
     * @param invocation the intercepted test method invocation
     * @param invocationContext unused; required by the {@link InvocationInterceptor} contract
     * @param extensionContext unused; required by the {@link InvocationInterceptor} contract
     */
    @Override
    public void interceptTestMethod(Invocation<Void> invocation,
            ReflectiveInvocationContext<Method> invocationContext, ExtensionContext extensionContext)
            throws Throwable {
        runOnFxThreadAndWait(invocation);
    }

    /**
     * Runs the intercepted {@code @BeforeEach} method on the JavaFX application thread, exactly
     * like {@link #interceptTestMethod}.
     *
     * @param invocation the intercepted method invocation
     * @param invocationContext unused; required by the {@link InvocationInterceptor} contract
     * @param extensionContext unused; required by the {@link InvocationInterceptor} contract
     */
    @Override
    public void interceptBeforeEachMethod(Invocation<Void> invocation,
            ReflectiveInvocationContext<Method> invocationContext, ExtensionContext extensionContext)
            throws Throwable {
        runOnFxThreadAndWait(invocation);
    }

    /**
     * Runs the intercepted {@code @AfterEach} method on the JavaFX application thread, exactly
     * like {@link #interceptTestMethod}.
     *
     * @param invocation the intercepted method invocation
     * @param invocationContext unused; required by the {@link InvocationInterceptor} contract
     * @param extensionContext unused; required by the {@link InvocationInterceptor} contract
     */
    @Override
    public void interceptAfterEachMethod(Invocation<Void> invocation,
            ReflectiveInvocationContext<Method> invocationContext, ExtensionContext extensionContext)
            throws Throwable {
        runOnFxThreadAndWait(invocation);
    }

    /**
     * Creates a new stage, positioned off-screen. Must be called on the JavaFX application thread.
     *
     * @return the new stage
     */
    private Stage createStage() {
        Stage stage = new Stage();
        stage.setX(OFF_SCREEN_POSITION);
        stage.setY(OFF_SCREEN_POSITION);
        return stage;
    }

    /**
     * Runs the given action on the JavaFX application thread and blocks until it completes, for
     * the extension's own callbacks (which may only throw an {@link Exception}).
     *
     * @param action the action to run
     * @throws Exception whatever the action itself threw
     */
    private void runOnFxThreadAndWait(Runnable action) throws Exception {
        try {
            runOnFxThreadAndWait(() -> {
                action.run();
                return null;
            });
        } catch (Exception | Error e) {
            throw e;
        } catch (Throwable throwable) {
            throw new AssertionError("Unexpected throwable on the JavaFX application thread", throwable);
        }
    }

    /**
     * Runs the given invocation on the JavaFX application thread and blocks until it completes.
     *
     * @param invocation the invocation to run
     * @throws Throwable whatever the invocation itself threw
     */
    private void runOnFxThreadAndWait(Invocation<Void> invocation) throws Throwable {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                invocation.proceed();
            } catch (Throwable throwable) {
                failure.set(throwable);
            } finally {
                latch.countDown();
            }
        });

        await(latch);

        Throwable throwable = failure.get();
        if (throwable != null) {
            throw throwable;
        }
    }

    /**
     * Waits for the given latch, converting an interrupt into an {@link AssertionError} rather
     * than a checked exception the caller would otherwise have to declare.
     *
     * @param latch the latch to wait for
     */
    private void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Interrupted while waiting for the JavaFX application thread", e);
        }
    }

}
