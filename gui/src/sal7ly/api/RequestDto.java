package sal7ly.api;

/**
 * UI model used by RequestsScreen. The backend request ID is int64,
 * so this model keeps it as long rather than narrowing it to int.
 */
public class RequestDto {
    public final long id;
    public final String title;
    public final String category;
    public final String city;
    public final String status; // Open / Assigned / InProgress / Completed / Cancelled
    public final boolean emergency;

    /**
     * These two fields remain for compatibility with the existing screen.
     * The current Swagger has no offers endpoint, so real API mapping sets them to 0.
     */
    public final int offersCount;
    public final int lowestOffer;

    public RequestDto(long id, String title, String category, String city, String status,
                      boolean emergency, int offersCount, int lowestOffer) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.city = city;
        this.status = status;
        this.emergency = emergency;
        this.offersCount = offersCount;
        this.lowestOffer = lowestOffer;
    }
}
