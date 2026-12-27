package sal7ly.api;

import sal7ly.model.Models.JobPartDto;
import sal7ly.model.Models.JobStatusHistoryItemDto;
import sal7ly.model.Models.ProposePartRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * Thin adapter for the job screens.
 *
 * ui/screens/JobTrackingScreen was written before ApiClient existed: it takes an int
 * request id, calls getJob/startJob/completeJob/proposePart, and reads its own two
 * records. This class keeps that shape and forwards to ApiClient, so the screen keeps
 * compiling and working without being rewritten.
 */
public class JobsApi {

    /** One row of the job timeline, as the screen reads it. */
    public record StatusHistoryDto(String fromStatus, String toStatus, String changedAt) { }

    /** The job the screen renders. */
    public record JobDto(
            long requestId,
            String title,
            String status,
            Long technicianId,
            String technicianName,
            Double acceptedPrice,
            List<StatusHistoryDto> history
    ) { }

    private final ApiClient client;

    public JobsApi(ApiClient client) {
        this.client = client;
    }

    public JobDto getJob(int requestId) {
        return map(client.getJob(requestId));
    }

    public JobDto startJob(int requestId) {
        return map(client.startJob(requestId));
    }

    public JobDto completeJob(int requestId) {
        return map(client.completeJob(requestId));
    }

    public JobPartDto proposePart(int requestId, String name, double unitPrice, int quantity) {
        return client.proposePart(requestId, new ProposePartRequest(name, unitPrice, quantity));
    }

    private static JobDto map(sal7ly.model.Models.JobDto job) {
        if (job == null) {
            return null;
        }

        List<StatusHistoryDto> history = new ArrayList<StatusHistoryDto>();
        if (job.history() != null) {
            for (JobStatusHistoryItemDto item : job.history()) {
                history.add(new StatusHistoryDto(item.fromStatus(), item.toStatus(), item.changedAt()));
            }
        }

        return new JobDto(job.requestId(), job.title(), job.status(), job.technicianId(),
                job.technicianName(), job.acceptedPrice(), history);
    }
}
