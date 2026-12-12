
package com.foodies.freshmeal.user.dto;

import com.foodies.freshmeal.common.constants.RoleType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Input DTO for assigning an approved platform role to an existing user.
 *
 * <p>
 * This operation is intended for internal service-layer use after the
 * corresponding Admin application has been approved.
 * </p>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleAssignmentDTO {

    /**
     * Business identifier of the user receiving the role.
     */
    private String userNumber;

    /**
     * Elevated role being granted after Admin approval.
     */
    private RoleType role;
}
