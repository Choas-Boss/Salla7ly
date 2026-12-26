package sal7ly.api;

/** One notification, as GET /api/notifications returns it. */
public record NotificationDto(
        long id,
        String type,
        Long requestId,
        Long offerId,
        String title,
        String body,
        boolean isEmergency,
        boolean isRead,
        String createdAt
) { }
