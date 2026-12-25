CREATE VIEW dbo.AssignedJobAddressView
AS
SELECT
    r.Id AS RequestId,
    a.Street,
    a.Details,
    a.Latitude,
    a.Longitude,
    o.TechnicianId AS TechnicianUserId
FROM RepairRequests r
INNER JOIN RequestAddresses a
    ON a.RequestId = r.Id
INNER JOIN Offers o
    ON o.RequestId = r.Id
    AND o.Status = 'Accepted'
    AND o.TechnicianId = r.AssignedTechnicianId
WHERE r.Status IN ('Accepted', 'InProgress');