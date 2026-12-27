package sal7ly.api;

import sal7ly.model.Models;
import java.util.List;
/**
 * Facade over {@link ApiClient} for job tracking and spare-parts endpoints.
 */
public class JobsApi {
    public record StatusHistoryDto(String fromStatus, String toStatus, String changedAt) {}
    public record JobDto(
            long requestId,
            String title,
            String status,
            Long technicianId,
            String technicianName,
            double acceptedPrice,
            List<StatusHistoryDto> history
    ) {}
    private final ApiClient client;
    public JobsApi(ApiClient client) {
        this.client = client;
    }
    public JobDto getJob(int requestId) {
        return toJobDto(client.getJob(requestId));
    }
    public JobDto startJob(int requestId) {
        return toJobDto(client.startJob(requestId));
    }
    public JobDto completeJob(int requestId) {
        return toJobDto(client.completeJob(requestId));
    }
    public Models.JobPartDto proposePart(int requestId, String name, double unitPrice, int quantity) {
        return client.proposePart(requestId, new Models.ProposePartRequest(name, unitPrice, quantity));
    }
    public List<Models.JobPartDto> getJobParts(int requestId) {
        return client.getJobParts(requestId);
    }
    public Models.JobPartDto decidePart(int requestId, long partId, boolean approve) {
        return client.decidePart(requestId, partId, approve);
    }
    public Models.JobCostSummaryDto getCostSummary(int requestId) {
        return client.getJobCostSummary(requestId);
    }
    private static JobDto toJobDto(Models.JobDto dto) {
        List<StatusHistoryDto> history = dto.history() == null
                ? List.of()
                : dto.history().stream()
                .map(h -> new StatusHistoryDto(h.fromStatus(), h.toStatus(), h.changedAt()))
                .toList();
        double price = dto.acceptedPrice() == null ? 0.0 : dto.acceptedPrice();
        return new JobDto(
                dto.requestId(),
                dto.title(),
                dto.status(),
                dto.technicianId(),
                dto.technicianName(),
                price,
                history
        );
    }
}
