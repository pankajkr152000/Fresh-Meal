
package com.foodies.freshmeal.pincode.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * =============================================================================
 * DTO : PincodeApiSource
 * =============================================================================
 *
 * Purpose
 * -------
 * Represents the source dataset information provided in the external
 * pincode API response metadata.
 *
 * This DTO belongs exclusively to the external API integration layer.
 * =============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PincodeApiSource {

    private String name;

    private String url;

    private String licence;

    private String version;

    private String retrieved;

    private String attribution;

}
