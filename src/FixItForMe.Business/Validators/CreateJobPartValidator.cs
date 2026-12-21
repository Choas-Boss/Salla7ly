using FixItForMe.Business.Exceptions;
using FixItForMe.Contracts.Jobs;

public static class CreateJobPartValidator
{
    public static void Validate(ProposePartRequest request)
    {
        if (string.IsNullOrWhiteSpace(request.Name) || request.Name.Trim().Length > 150)
            throw new BusinessRuleException("Part name is required and must be at most 150 characters.");

        if (request.UnitPrice <= 0 || request.UnitPrice > 1_000_000)
            throw new BusinessRuleException("Unit price must be greater than 0.");

        if (request.Quantity < 1 || request.Quantity > 100)
            throw new BusinessRuleException("Quantity must be between 1 and 100.");
    }
}