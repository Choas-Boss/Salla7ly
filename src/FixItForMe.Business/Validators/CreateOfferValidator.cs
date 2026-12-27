using FixItForMe.Contracts.Offers;
using FluentValidation;

namespace FixItForMe.Business.Validators;

public class CreateOfferValidator : AbstractValidator<CreateOfferDto>
{
    public CreateOfferValidator()
    {
        RuleFor(x => x.RequestId).GreaterThan(0);

        // Offers.Price is decimal(18,2) in the Offers migration; keep the model and the column in step.
        RuleFor(x => x.Price)
            .GreaterThan(0)
            .LessThanOrEqualTo(1_000_000)
            .PrecisionScale(18, 2, false)
            .WithMessage("Price must have at most 2 decimal places.");

        RuleFor(x => x.EstimatedHours).GreaterThan(0).LessThanOrEqualTo(24 * 30);

        // Offers.Note is nvarchar(500) in OfferConfiguration.
        RuleFor(x => x.Note).MaximumLength(500);
    }
}
