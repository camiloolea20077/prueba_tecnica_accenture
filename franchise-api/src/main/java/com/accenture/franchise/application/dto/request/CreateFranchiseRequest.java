package com.accenture.franchise.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateFranchiseRequest {

    @NotBlank(message = "Franchise name is required")
    private String name;
}
