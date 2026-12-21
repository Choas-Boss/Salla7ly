using FixItForMe.Contracts.Common;

namespace Contracts.Requests;

public class OpenFeedFilterDto : PaginationQuery
{
    public long? CityId { get; set; }
    public long? CategoryId { get; set; }
    public bool EmergencyOnly { get; set; }
}