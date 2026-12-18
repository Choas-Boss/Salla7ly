using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

#pragma warning disable CA1814 // Prefer jagged arrays over multidimensional

namespace FixItForMe.DataAccess.Migrations;

/// <inheritdoc />
public partial class _20261218050007_InitialCreate : Migration
{
    /// <inheritdoc />
    protected override void Up(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.CreateTable(
            name: "Categories",
            columns: table => new
            {
                Id = table.Column<int>(type: "int", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                Name = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: false),
                IconUrl = table.Column<string>(type: "nvarchar(max)", nullable: true)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_Categories", x => x.Id);
            });

        migrationBuilder.CreateTable(
            name: "Services",
            columns: table => new
            {
                Id = table.Column<int>(type: "int", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                CategoryId = table.Column<int>(type: "int", nullable: false),
                Name = table.Column<string>(type: "nvarchar(150)", maxLength: 150, nullable: false),
                Description = table.Column<string>(type: "nvarchar(max)", nullable: true),
                StartingPrice = table.Column<decimal>(type: "decimal(10,2)", precision: 10, scale: 2, nullable: true),
                IsEmergency = table.Column<bool>(type: "bit", nullable: false),
                EmergencyFee = table.Column<decimal>(type: "decimal(10,2)", precision: 10, scale: 2, nullable: false),
                EstimatedArrivalMinutes = table.Column<int>(type: "int", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_Services", x => x.Id);
                table.ForeignKey(
                    name: "FK_Services_Categories_CategoryId",
                    column: x => x.CategoryId,
                    principalTable: "Categories",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Cascade);
            });

        migrationBuilder.InsertData(
            table: "Categories",
            columns: new[] { "Id", "IconUrl", "Name" },
            values: new object[,]
            {
                { 1, null, "Plumbing" },
                { 2, null, "Electrical" },
                { 3, null, "Air Conditioning" }
            });

        migrationBuilder.InsertData(
            table: "Services",
            columns: new[] { "Id", "CategoryId", "Description", "EmergencyFee", "EstimatedArrivalMinutes", "IsEmergency", "Name", "StartingPrice" },
            values: new object[,]
            {
                { 1, 1, null, 100m, 45, true, "Leak repair", 150m },
                { 2, 1, null, 0m, 0, false, "Drain unclogging", 120m },
                { 3, 2, null, 150m, 30, true, "Power outage fix", 200m },
                { 4, 3, null, 0m, 0, false, "AC maintenance", 300m }
            });

        migrationBuilder.CreateIndex(
            name: "IX_Services_CategoryId",
            table: "Services",
            column: "CategoryId");
    }

    /// <inheritdoc />
    protected override void Down(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.DropTable(
            name: "Services");

        migrationBuilder.DropTable(
            name: "Categories");
    }
}
