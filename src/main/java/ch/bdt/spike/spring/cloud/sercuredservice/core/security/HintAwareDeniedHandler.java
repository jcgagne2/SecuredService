package ch.bdt.spike.spring.cloud.sercuredservice.core.security;

import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.authorization.method.MethodAuthorizationDeniedHandler;
import org.springframework.security.authorization.method.MethodInvocationResult;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Component
@Slf4j
public class HintAwareDeniedHandler implements MethodAuthorizationDeniedHandler {
    @Override
    public Object handleDeniedInvocation(MethodInvocation methodInvocation, AuthorizationResult authorizationResult) {
        return "tutu";
    }

    @Override
    public Object handleDeniedInvocationResult(MethodInvocationResult methodInvocationResult,
                                               AuthorizationResult authorizationResult) {
        Method vMethod = methodInvocationResult.getMethodInvocation().getMethod();
        log.info("Method {} denied", vMethod.getName());
        MyHint vHint = AnnotationUtils.findAnnotation(vMethod, MyHint.class);
        if (vHint == null) {
            throw new IllegalStateException("Method " + vMethod.getName() + " is not annotated with @MyHint");
        }
        String vReturnValue = (String) methodInvocationResult.getResult();
        if (vReturnValue == null) {
            return null;
        }
        // On remplace tous les caractères par le hint
        return vReturnValue.replaceAll(".", vHint.value());
    }
}