package com.technokratos.agona.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class MyLoggerTest {

    private Logger logger;
    private MyLogger myLogger;

    @BeforeEach
    void setUp() {
        logger = mock(Logger.class);
        myLogger = new MyLogger(logger);
        MDC.clear();
    }

    @Test
    void serviceAdviceProceedsAndClearsMdc() throws Throwable {
        ProceedingJoinPoint joinPoint = joinPoint("create", "result");

        Object result = myLogger.beforeServiceMethods(joinPoint);

        assertThat(result).isEqualTo("result");
        assertThat(MDC.getCopyOfContextMap()).isNullOrEmpty();
        verify(joinPoint).proceed();
    }

    @Test
    void controllerAdviceClearsMdcWhenProceedThrows() throws Throwable {
        ProceedingJoinPoint joinPoint = joinPoint("create", null);
        when(joinPoint.proceed()).thenThrow(new IllegalStateException("boom"));

        assertThatThrownBy(() -> myLogger.aroundControllerMethods(joinPoint))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("boom");
        assertThat(MDC.getCopyOfContextMap()).isNullOrEmpty();
    }

    private static ProceedingJoinPoint joinPoint(String methodName, Object result) throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        when(signature.getName()).thenReturn(methodName);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.getTarget()).thenReturn(new Object());
        when(joinPoint.getArgs()).thenReturn(new Object[]{"arg"});
        when(joinPoint.proceed()).thenReturn(result);
        return joinPoint;
    }
}
