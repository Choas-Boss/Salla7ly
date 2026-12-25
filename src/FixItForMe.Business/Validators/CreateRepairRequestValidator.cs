using Contracts.Requests;
using FluentValidation;

namespace Business.Validators;

public class CreateRepairRequestValidator : AbstractValidator<CreateRepairRequestDto>
{
    public CreateRepairRequestValidator()
    {
        RuleFor(x => x.Description)
            .NotEmpty().WithMessage("Description is required.")
            .MaximumLength(2000);

        RuleFor(x => x.CityId).GreaterThan(0);
        RuleFor(x => x.CategoryId).GreaterThan(0);

        RuleFor(x => x.HazardTypeId)
            .NotNull().WithMessage("Hazard type is required for emergency requests.")
            .When(x => x.IsEmergency);

        RuleFor(x => x.Address).NotNull().SetValidator(new RequestAddressValidator());
    }
}

public class RequestAddressValidator : AbstractValidator<RequestAddressDto>
{
    public RequestAddressValidator()
    {
        RuleFor(x => x.Street).NotEmpty().MaximumLength(200);
        RuleFor(x => x.Building).NotEmpty().MaximumLength(100);
        RuleFor(x => x.Floor).MaximumLength(50);
        RuleFor(x => x.Notes).MaximumLength(500);
        RuleFor(x => x.Latitude).InclusiveBetween(-90, 90).When(x => x.Latitude.HasValue);
        RuleFor(x => x.Longitude).InclusiveBetween(-180, 180).When(x => x.Longitude.HasValue);
    }
}