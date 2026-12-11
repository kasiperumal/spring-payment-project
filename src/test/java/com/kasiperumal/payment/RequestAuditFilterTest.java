package com.kasiperumal.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:audit-filter-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class RequestAuditFilterTest {

    @Autowired
    private MockMvc mvc;

    private ListAppender<ILoggingEvent> listAppender;
    private Logger filterLogger;

    @BeforeEach
    void attachAppender() {
        filterLogger = (Logger) LoggerFactory.getLogger(RequestAuditFilter.class);
        listAppender = new ListAppender<>();
        listAppender.start();
        filterLogger.addAppender(listAppender);
    }

    @AfterEach
    void detachAppender() {
        filterLogger.detachAppender(listAppender);
    }

    @Test
    void logsOneLinePerRequest() throws Exception {
        mvc.perform(get("/api/payments").servletPath("/api/payments"))
                .andExpect(status().isOk());

        assertThat(listAppender.list).hasSize(1);
        ILoggingEvent event = listAppender.list.get(0);
        assertThat(event.getLevel()).isEqualTo(Level.INFO);
        String message = event.getFormattedMessage();
        assertThat(message).startsWith("GET /api/payments 200");
        assertThat(message).endsWith("ms");
    }

    @Test
    void logLineContainsNoSensitiveFields() throws Exception {
        mvc.perform(get("/api/payments").servletPath("/api/payments").param("secret", "value"))
                .andExpect(status().isOk());

        assertThat(listAppender.list).hasSize(1);
        String message = listAppender.list.get(0).getFormattedMessage();
        assertThat(message).doesNotContain("secret");
        assertThat(message).doesNotContain("value");
    }
}
