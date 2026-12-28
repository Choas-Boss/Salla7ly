
using FixItForMe.DataAccess.Entities;

namespace FixItForMe.Business.Mappings;

public static class TechnicianMappings
{
    public static TechnicianProfileDto ToDto(
        this TechnicianProfile profile)
    {
        ArgumentNullException.ThrowIfNull(profile);

        return new TechnicianProfileDto(
            profile.UserId,
            profile.User.FullName,
            profile.Bio,
            profile.YearsExperience,
            profile.VerificationStatus,
            profile.StatusReason,
            profile.AcceptsEmergencies,
            profile.Categories
                .Select(c => c.CategoryId)
                .ToList(),
            profile.Cities
                .Select(c => c.CityId)
                .ToList(),
            profile.CoverageLatitude,
            profile.CoverageLongitude,
            profile.CoverageRadiusKm
        );
    }

    public static VerificationDocumentDto ToDto(
        this VerificationDocument document)
    {
        ArgumentNullException.ThrowIfNull(document);

        return new VerificationDocumentDto(
            document.Id,
            document.DocType,
            document.CategoryId,
            document.Status,
            document.RejectionReason,
            document.SubmittedAt,
            document.ReviewedAt
        );
    }
}
