
package com.foodies.freshmeal.pincode.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * =============================================================================
 * DTO : PincodePostOffice
 * =============================================================================
 *
 * Purpose
 * -------
 * Represents a single post-office record returned by the external pincode API.
 *
 * This DTO belongs exclusively to the external API integration layer and
 * should remain isolated from the Address domain model.
 * =============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PincodePostOffice {

    private String name;

    private String type;

    private Boolean delivery;

    private String division;

    private String region;

    private String circle;

    private String district;

    private String stateCode;

    private String state;

    private Double latitude;

    private Double longitude;

}
