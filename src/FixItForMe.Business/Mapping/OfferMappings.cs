
using FixItForMe.Contracts.Offers;
using FixItForMe.DataAccess.Entities;

namespace FixItForMe.Business.Mappings;

public static class OfferMappings
{
    public static OfferDto ToDto(
        this Offer offer,
        string technicianName,
        double averageRating = 0)
        => new(
            offer.Id,
            offer.RequestId,
            offer.TechnicianId,
            technicianName,
            averageRating,
            offer.Price,
            offer.EstimatedHours,
            offer.Note,
            offer.Status.ToString(),
            offer.CreatedAt);
}
