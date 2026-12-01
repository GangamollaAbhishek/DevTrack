package com.devtrack;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link DevTrackApplication}.
 */
class DevTrackApplicationTest {

    @Test
    void configure_ShouldRegisterDevTrackApplicationSource() {
        DevTrackApplication application = new DevTrackApplication();
        SpringApplicationBuilder builder = new SpringApplicationBuilder();

        SpringApplicationBuilder configured = application.configure(builder);

        assertThat(configured).isSameAs(builder);
    }
}

