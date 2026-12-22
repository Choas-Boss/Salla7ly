using FixItForMe.DataAccess.Views;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace FixItForMe.DataAccess.Configurations;

public class AssignedJobAddressViewConfiguration
    : IEntityTypeConfiguration<AssignedJobAddressView>
{
    public void Configure(EntityTypeBuilder<AssignedJobAddressView> builder)
    {
        builder.HasNoKey();
        builder.ToView("AssignedJobAddressView");
    }
}