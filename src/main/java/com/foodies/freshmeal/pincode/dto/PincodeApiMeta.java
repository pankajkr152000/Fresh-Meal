
package com.foodies.freshmeal.pincode.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * =============================================================================
 * DTO : PincodeApiMeta
 * =============================================================================
 *
 * Purpose
 * -------
 * Represents the metadata returned by the external pincode API.
 *
 * The metadata contains information about the source dataset used by the
 * provider to generate the pincode lookup response.
 *
 * This DTO belongs exclusively to the external API integration layer.
 * =============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PincodeApiMeta {

    private PincodeApiSource source;

}
