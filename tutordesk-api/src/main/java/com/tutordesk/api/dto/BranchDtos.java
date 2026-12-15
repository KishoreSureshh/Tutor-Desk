package com.tutordesk.api.dto;

import com.tutordesk.api.entity.Branch;
import com.tutordesk.api.enums.ShareType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class BranchDtos {
    private BranchDtos() {}

    public record BranchRequest(
            @NotBlank(message = "Branch name is required")
            @Size(max = 120)
            String name,
            @Size(max = 255)
            String address,
            ShareType shareType,
            @DecimalMin(value = "0.00", message = "Share value cannot be negative")
            BigDecimal shareValue
    ) {}

    public record BranchResponse(
            Long id,
            String name,
            String address,
            Long managerId,
            String managerName,
            String managerPhone,
            ShareType shareType,
            BigDecimal shareValue,
            boolean active
    ) {
        public static BranchResponse from(Branch b) {
            return new BranchResponse(
                    b.getId(),
                    b.getName(),
                    b.getAddress(),
                    b.getManager() != null ? b.getManager().getId() : null,
                    b.getManager() != null ? b.getManager().getFullName() : null,
                    b.getManager() != null ? b.getManager().getPhone() : null,
                    b.getShareType(),
                    b.getShareValue(),
                    b.isActive()
            );
        }
    }
}
