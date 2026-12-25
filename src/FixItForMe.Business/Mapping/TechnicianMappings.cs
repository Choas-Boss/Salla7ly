using FixItForMe.DataAccess.Entities;

namespace FixItForMe.Business.Mappings;

public static class TechnicianMappings
{
    public static TechnicianProfileDto ToDto(this TechnicianProfile p)
        => new(
        p.UserId, p.User.FullName, p.Bio, p.YearsExperience, p.VerificationStatus, p.StatusReason, p.AcceptsEmergencies,
        p.Categories.Select(c => c.CategoryId).ToList(), p.Cities.Select(c => c.CityId).ToList());

    public static VerificationDocumentDto ToDto(this VerificationDocument d)
        => new(d.Id, d.DocType, d.CategoryId, d.Status, d.RejectionReason, d.SubmittedAt, d.ReviewedAt);
}