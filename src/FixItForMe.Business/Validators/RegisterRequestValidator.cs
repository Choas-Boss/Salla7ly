using FixItForMe.Business.Common;
using FixItForMe.Contracts.Enums;
using FluentValidation;

namespace FixItForMe.Business.Validators;

public class RegisterRequestValidator : AbstractValidator<RegisterRequest>
{
    public RegisterRequestValidator()
    {
        RuleFor(x => x.FullName)
            .NotEmpty()
            .MaximumLength(100);

        RuleFor(x => x.Phone)
            .Must(p => PhoneNormalizer.TryNormalize(p, out _))
            .WithMessage("Phone must be a valid Egyptian mobile number.");

        RuleFor(x => x.Email)
            .EmailAddress()
            .MaximumLength(254)
            .When(x => !string.IsNullOrWhiteSpace(x.Email));

        RuleFor(x => x.Password)
            .NotEmpty()
            .MinimumLength(8)
            .MaximumLength(72)
            .Matches("[A-Za-z]").WithMessage("Password must contain a letter.")
            .Matches("[0-9]").WithMessage("Password must contain a digit.");

        RuleFor(x => x.Role)
            .Must(r => r is UserRole.Client or UserRole.Technician)
            .WithMessage("Role must be Client or Technician.");
    }
}