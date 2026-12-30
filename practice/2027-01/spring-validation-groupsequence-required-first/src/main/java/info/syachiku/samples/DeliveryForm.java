package info.syachiku.samples;

import jakarta.validation.GroupSequence;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DeliveryForm(
        @NotBlank(groups = Required.class) String name,
        @NotBlank(groups = Required.class)
        @Pattern(regexp = "[0-9]{7}", groups = Format.class) String zip) {

    public interface Required {}
    public interface Format {}

    @GroupSequence({Required.class, Format.class})
    public interface InOrder {}
}
