package sal7ly.api;

import java.math.BigDecimal;

/**
 * One of the signed-in technician's own offers, as GET /api/offers/mine returns it,
 * newest first. requestTitle is the title of the request the offer was made on and
 * sentAt is when the offer went out.
 */
public record MyOfferDto(
        long id,
        long requestId,
        String requestTitle,
        BigDecimal price,
        String status,
        String sentAt
) { }
