using FixItForMe.Contracts.Offers;
using FixItForMe.DataAccess.Entities;

namespace FixItForMe.Business.Mapping;

public static class OfferMappings
{
    // TechnicianName and AverageRating are passed in: the name comes from the Users projection and the
    // rating from the reviews aggregate, so the mapping stays free of EF navigation properties.
    public static OfferDto ToDto(this Offer offer, string technicianName, double averageRating = 0) =>
        new(
            offer.Id,
            offer.RequestId,
            offer.TechnicianId,
            technicianName,
            averageRating,
            offer.Price,
            offer.EstimatedHours,
            offer.Note,
            offer.Status,
            offer.CreatedAt);
}
