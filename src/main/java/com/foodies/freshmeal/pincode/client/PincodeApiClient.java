
package com.foodies.freshmeal.pincode.client;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.foodies.freshmeal.common.exception.PincodeException;
import com.foodies.freshmeal.pincode.constants.PincodeErrorConstants;
import com.foodies.freshmeal.pincode.dto.PincodeApiResponse;

/**
 * =============================================================================
 * Client : PincodeApiClient
 * =============================================================================
 *
 * Purpose
 * -------
 * Responsible for communicating with the external pincode API.
 *
 * Responsibilities
 * ----------------
 * - Execute HTTP requests to the external pincode provider.
 * - Handle external HTTP failures.
 * - Handle network and connection failures.
 * - Handle response deserialization failures.
 * - Validate the availability of the response body.
 *
 * HTTP-level and communication failures are handled at this layer because
 * this class owns the external HTTP communication.
 * =============================================================================
 */
@Component
public class PincodeApiClient {

    private final RestClient pincodeRestClient;

    public PincodeApiClient(final RestClient pincodeRestClient) {
        this.pincodeRestClient = pincodeRestClient;
    }

    /**
     * Fetches pincode details from the external API.
     *
     * @param pincode Indian six-digit pincode
     * @return external API response
     * @throws PincodeException when the external API request fails
     */
    public PincodeApiResponse getPincodeDetails(final String pincode) {

        try {

            PincodeApiResponse response = pincodeRestClient
                    .get()
                    .uri("/pincode/{pincode}", pincode)
                    .retrieve()
                    .body(PincodeApiResponse.class);

            if (response == null) {
                throw new PincodeException(
                        PincodeErrorConstants.PINCODE_API_FAILURE,
                        HttpStatusCode.valueOf(200).value());
            }

            return response;

        } catch (RestClientResponseException exception) {

            // External API returned an HTTP error response.
            throw new PincodeException(
                    PincodeErrorConstants.PINCODE_API_FAILURE,
                    exception.getStatusCode().value());

        } catch (ResourceAccessException exception) {

            // DNS resolution, connection, or timeout failure.
            throw new PincodeException(
                    PincodeErrorConstants.PINCODE_API_FAILURE,
                    0);

        } catch (RestClientException exception) {

            // Response conversion or other HTTP client failure.
            throw new PincodeException(
                    PincodeErrorConstants.PINCODE_API_FAILURE,
                    0);
        }
    }
}
