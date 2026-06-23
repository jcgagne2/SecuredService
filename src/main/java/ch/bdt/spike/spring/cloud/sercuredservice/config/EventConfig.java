package ch.bdt.spike.spring.cloud.sercuredservice.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;

//@Configuration
@Slf4j
public class EventConfig {
    @EventListener
    public void onSuccess(AuthenticationSuccessEvent success) {
        log.info("Authentication success: {}", success);
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent failures) {
        log.info("Authentication failure: {}", failures);
    }
}
