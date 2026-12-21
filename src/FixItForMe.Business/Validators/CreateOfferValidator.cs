using FixItForMe.Contracts.Offers;
using FluentValidation;

namespace FixItForMe.Business.Validators;

public class CreateOfferValidator : AbstractValidator<CreateOfferDto>
{
    public CreateOfferValidator()
    {
        RuleFor(x => x.RequestId).GreaterThan(0);
        RuleFor(x => x.Price).GreaterThan(0);
        RuleFor(x => x.EstimatedHours).GreaterThan(0);
    }
}