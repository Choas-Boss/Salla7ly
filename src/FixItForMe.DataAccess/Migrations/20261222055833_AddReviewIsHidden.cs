using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace FixItForMe.DataAccess.Migrations;

/// <inheritdoc />
public partial class _20261222055833_AddReviewIsHidden : Migration
{
    /// <inheritdoc />
    protected override void Up(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.AddColumn<bool>(
            name: "IsHidden",
            table: "Reviews",
            type: "bit",
            nullable: false,
            defaultValue: false);
    }

    /// <inheritdoc />
    protected override void Down(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.DropColumn(
            name: "IsHidden",
            table: "Reviews");
    }
}
