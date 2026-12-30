package lab;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

public final class DeliverySettings {
    public record Retry(String name, @NotNull @Min(1) Integer attempts) {}

    @ConfigurationProperties("delivery")
    @Validated
    public record PresenceOnly(@NotNull Retry retry) {}

    @ConfigurationProperties("delivery")
    @Validated
    public record ContentsOnly(@Valid Retry retry) {}

    @ConfigurationProperties("delivery")
    @Validated
    public record Required(@NotNull @Valid Retry retry) {}

    @ConfigurationProperties("delivery")
    @Validated
    public record CreateChild(@DefaultValue @Valid Retry retry) {}
}
