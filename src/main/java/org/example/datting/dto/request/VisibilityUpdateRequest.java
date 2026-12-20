package org.example.datting.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.example.datting.enums.ProfileVisibility;

@Getter
@Setter
public class VisibilityUpdateRequest {

    @NotNull(message = "Visibility is required")
    private ProfileVisibility visibility;
}
