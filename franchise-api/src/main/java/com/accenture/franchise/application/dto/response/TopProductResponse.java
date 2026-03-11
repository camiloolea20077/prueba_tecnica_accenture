package com.accenture.franchise.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopProductResponse {

    private Long branchId;
    private String branchName;
    private Long productId;
    private String productName;
    private Integer stock;
}
