using System.Reflection;
using FixItForMe.DataAccess.Context;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace FixItForMe.DataAccess.Migrations;

public partial class _20261222025134_AddAssignedJobAddressView : Migration
{
    protected override void Up(MigrationBuilder migrationBuilder)
    {
        const string resourceName =
            "FixItForMe.DataAccess.Sql.Views.AssignedJobAddressView.sql";

        var assembly = typeof(AppDbContext).Assembly;

        using var stream = assembly.GetManifestResourceStream(resourceName)
            ?? throw new InvalidOperationException(
                $"Embedded resource '{resourceName}' was not found.");

        using var reader = new StreamReader(stream);

        migrationBuilder.Sql(reader.ReadToEnd());
    }

    protected override void Down(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.Sql(
            "DROP VIEW IF EXISTS dbo.AssignedJobAddressView;");
    }
}