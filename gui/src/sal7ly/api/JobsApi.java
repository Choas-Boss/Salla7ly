package sal7ly.api;

import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class JobsApi {

    public record StatusHistoryDto(String fromStatus, String toStatus, String changedAt, String changedByName) {}
    public record JobDto(int requestId, String title, String status, double acceptedPrice,
                         String clientName, String technicianName, String address,
                         List<StatusHistoryDto> history) {}
    public record JobPartDto(int id, String name, double unitPrice, int quantity,
                             double totalPrice, String status) {}
    public record JobCostSummaryDto(double acceptedOfferPrice, double approvedPartsTotal,
                                    double pendingPartsTotal, double totalCost,
                                    List<JobPartDto> parts) {}

    private static final Type PARTS_LIST = new TypeToken<List<JobPartDto>>() {}.getType();
    private final ApiClient api;

    public JobsApi(ApiClient api) {
        this.api = api;
    }

    public JobDto getJob(int requestId) {
        return api.request("GET", "/api/jobs/" + requestId, null, JobDto.class);
    }

    public JobDto startJob(int requestId) {
        return api.request("POST", "/api/jobs/" + requestId + "/start", null, JobDto.class);
    }

    public JobDto completeJob(int requestId) {
        return api.request("POST", "/api/jobs/" + requestId + "/complete", null, JobDto.class);
    }

    public JobPartDto proposePart(int requestId, String name, double unitPrice, int quantity) {
        return api.request("POST", "/api/jobs/" + requestId + "/parts",
                Map.of("name", name, "unitPrice", unitPrice, "quantity", quantity),
                JobPartDto.class);
    }

    public JobPartDto decidePart(int requestId, int partId, boolean approve) {
        return api.request("POST", "/api/jobs/" + requestId + "/parts/" + partId + "/decide",
                Map.of("approve", approve),
                JobPartDto.class);
    }

    public JobCostSummaryDto getCostSummary(int requestId) {
        return api.request("GET", "/api/jobs/" + requestId + "/parts/cost-summary",
                null, JobCostSummaryDto.class);
    }

    public List<JobPartDto> getParts(int requestId) {
        return api.request("GET", "/api/jobs/" + requestId + "/parts", null, PARTS_LIST);
    }
}