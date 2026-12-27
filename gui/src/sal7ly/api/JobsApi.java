
package sal7ly.api;

import sal7ly.model.Models.*;

import java.util.List;
import java.util.Objects;

/**
 * Jobs API facade.
 *
 * Keeps job-related operations grouped separately from the main ApiClient.
 * ApiClient remains responsible for HTTP requests, authentication and JSON parsing.
 */
public final class JobsApi {

    private final ApiClient api;

    public JobsApi(ApiClient api) {
        this.api = Objects.requireNonNull(api, "ApiClient cannot be null.");
    }

    // ---------------- Job tracking ----------------

    public JobDto getJob(long requestId) {
        return api.getJob(requestId);
    }

    public JobDto startJob(long requestId) {
        return api.startJob(requestId);
    }

    public JobDto completeJob(long requestId) {
        return api.completeJob(requestId);
    }

    // ---------------- Job parts ----------------

    public JobCostSummaryDto getJobCostSummary(long requestId) {
        return api.getJobCostSummary(requestId);
    }

    public AssignedJobAddressDto getAssignedJobAddress(long requestId) {
        return api.getAssignedJobAddress(requestId);
    }

    public List<JobPartDto> getJobParts(long requestId) {
        return api.getJobParts(requestId);
    }

    public JobPartDto proposePart(
            long requestId,
            String name,
            double unitPrice,
            int quantity
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Part name is required.");
        }

        if (!Double.isFinite(unitPrice) || unitPrice <= 0) {
            throw new IllegalArgumentException("Part price must be greater than zero.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Part quantity must be greater than zero.");
        }

        ProposePartRequest body = new ProposePartRequest(
                name.trim(),
                unitPrice,
                quantity
        );

        return api.proposePart(requestId, body);
    }

    public JobPartDto decidePart(
            long requestId,
            long partId,
            boolean approve
    ) {
        return api.decidePart(requestId, partId, approve);
    }
}
