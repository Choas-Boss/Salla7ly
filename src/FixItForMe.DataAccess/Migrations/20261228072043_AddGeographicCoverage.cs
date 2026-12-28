using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace FixItForMe.DataAccess.Migrations;

/// <inheritdoc />
public partial class _20261228072043_AddGeographicCoverage : Migration
{
    /// <inheritdoc />
    protected override void Up(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.AddColumn<double>(
            name: "CoverageLatitude",
            table: "TechnicianProfiles",
            type: "float",
            nullable: true);

        migrationBuilder.AddColumn<double>(
            name: "CoverageLongitude",
            table: "TechnicianProfiles",
            type: "float",
            nullable: true);

        migrationBuilder.AddColumn<int>(
            name: "CoverageRadiusKm",
            table: "TechnicianProfiles",
            type: "int",
            nullable: true);

        migrationBuilder.AddColumn<double>(
            name: "Latitude",
            table: "Cities",
            type: "float",
            nullable: true);

        migrationBuilder.AddColumn<double>(
            name: "Longitude",
            table: "Cities",
            type: "float",
            nullable: true);
    }

    /// <inheritdoc />
    protected override void Down(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.DropColumn(
            name: "CoverageLatitude",
            table: "TechnicianProfiles");

        migrationBuilder.DropColumn(
            name: "CoverageLongitude",
            table: "TechnicianProfiles");

        migrationBuilder.DropColumn(
            name: "CoverageRadiusKm",
            table: "TechnicianProfiles");

        migrationBuilder.DropColumn(
            name: "Latitude",
            table: "Cities");

        migrationBuilder.DropColumn(
            name: "Longitude",
            table: "Cities");
    }
}
