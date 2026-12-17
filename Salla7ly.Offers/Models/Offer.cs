using System;
using System.Collections.Generic;
using System.Text;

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
        public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.Now;
        public DateTimeOffset? AcceptedAt { get; set; }
    }
}
