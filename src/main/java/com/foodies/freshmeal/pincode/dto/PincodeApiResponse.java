
package com.foodies.freshmeal.pincode.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * =============================================================================
 * DTO : PincodeApiResponse
 * =============================================================================
 *
 * Purpose
 * -------
 * Represents the top-level response received from the external pincode API.
 *
 * The response contains the actual pincode information inside the "data"
 * object and source information inside the "meta" object.
 *
 * This DTO belongs exclusively to the external API integration layer.
 * =============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PincodeApiResponse {

    private PincodeApiData data;

    private PincodeApiMeta meta;

}
