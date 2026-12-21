using System.ComponentModel.DataAnnotations;

namespace Salla7ly.Offers.Models
{
    public class Offer
    {
        public long Id { get; set; }
        public long RequestId { get; set; }
        public long TechnicianId { get; set; }
        public decimal BasePrice { get; set; }
        public DateTimeOffset PromisedArrivalAt { get; set; }
        public string? Note { get; set; }
        public string Status { get; set; } = "pending";
        public DateTimeOffset? AcceptedAt { get; set; }
        public DateTimeOffset? WithdrawnAt { get; set; }
        public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.Now;
        public DateTimeOffset UpdatedAt { get; set; } = DateTimeOffset.Now;

        [Timestamp]
        public byte[] RowVersion { get; set; } = default!;
    }
}