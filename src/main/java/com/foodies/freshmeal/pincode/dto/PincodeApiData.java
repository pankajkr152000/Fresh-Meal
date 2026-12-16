
package com.foodies.freshmeal.pincode.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * =============================================================================
 * DTO : PincodeApiData
 * =============================================================================
 *
 * Purpose
 * -------
 * Represents the "data" object returned by the external pincode API.
 *
 * A pincode can contain multiple post offices. Therefore, offices is
 * represented as a List.
 *
 * This DTO belongs exclusively to the external API integration layer.
 * =============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PincodeApiData {

    private String pincode;

    private String district;

    @JsonProperty("stateCode")
    private String stateCode;

    private String state;

    private List<PincodePostOffice> offices;

}
