package sal7ly.api;

public class RequestDto {
    public final int id;
    public final String title, category, city, status;   // status: Open / Assigned / InProgress / Completed
    public final boolean emergency;
    public final int offersCount, lowestOffer;           // lowestOffer بالجنيه، 0 لو مفيش
    public RequestDto(int id, String title, String category, String city, String status,
                      boolean emergency, int offersCount, int lowestOffer) {
        this.id = id; this.title = title; this.category = category; this.city = city;
        this.status = status; this.emergency = emergency;
        this.offersCount = offersCount; this.lowestOffer = lowestOffer;
    }
}
