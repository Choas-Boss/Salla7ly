using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace FixItForMe.DataAccess.Migrations;

/// <inheritdoc />
public partial class _20261220073145_AddRepairRequests : Migration
{
    /// <inheritdoc />
    protected override void Up(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.CreateTable(
            name: "HazardTypes",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                Name = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_HazardTypes", x => x.Id);
            });

        migrationBuilder.CreateTable(
            name: "RepairRequests",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                ClientId = table.Column<long>(type: "bigint", nullable: false),
                CityId = table.Column<long>(type: "bigint", nullable: false),
                CategoryId = table.Column<long>(type: "bigint", nullable: false),
                Description = table.Column<string>(type: "nvarchar(2000)", maxLength: 2000, nullable: false),
                IsEmergency = table.Column<bool>(type: "bit", nullable: false),
                HazardTypeId = table.Column<long>(type: "bigint", nullable: true),
                Status = table.Column<string>(type: "nvarchar(30)", maxLength: 30, nullable: false),
                CreatedAt = table.Column<DateTime>(type: "datetime2", nullable: false),
                UpdatedAt = table.Column<DateTime>(type: "datetime2", nullable: true),
                RowVersion = table.Column<byte[]>(type: "rowversion", rowVersion: true, nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_RepairRequests", x => x.Id);
                table.ForeignKey(
                    name: "FK_RepairRequests_Categories_CategoryId",
                    column: x => x.CategoryId,
                    principalTable: "Categories",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
                table.ForeignKey(
                    name: "FK_RepairRequests_Cities_CityId",
                    column: x => x.CityId,
                    principalTable: "Cities",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
                table.ForeignKey(
                    name: "FK_RepairRequests_HazardTypes_HazardTypeId",
                    column: x => x.HazardTypeId,
                    principalTable: "HazardTypes",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
                table.ForeignKey(
                    name: "FK_RepairRequests_Users_ClientId",
                    column: x => x.ClientId,
                    principalTable: "Users",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
            });

        migrationBuilder.CreateTable(
            name: "RequestAddresses",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                RepairRequestId = table.Column<long>(type: "bigint", nullable: false),
                Street = table.Column<string>(type: "nvarchar(200)", maxLength: 200, nullable: false),
                Building = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: false),
                Floor = table.Column<string>(type: "nvarchar(50)", maxLength: 50, nullable: true),
                Notes = table.Column<string>(type: "nvarchar(500)", maxLength: 500, nullable: true),
                Latitude = table.Column<double>(type: "float", nullable: true),
                Longitude = table.Column<double>(type: "float", nullable: true)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_RequestAddresses", x => x.Id);
                table.ForeignKey(
                    name: "FK_RequestAddresses_RepairRequests_RepairRequestId",
                    column: x => x.RepairRequestId,
                    principalTable: "RepairRequests",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Cascade);
            });

        migrationBuilder.CreateTable(
            name: "RequestStatusHistories",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                RepairRequestId = table.Column<long>(type: "bigint", nullable: false),
                FromStatus = table.Column<string>(type: "nvarchar(30)", maxLength: 30, nullable: true),
                ToStatus = table.Column<string>(type: "nvarchar(30)", maxLength: 30, nullable: false),
                ChangedByUserId = table.Column<long>(type: "bigint", nullable: true),
                Reason = table.Column<string>(type: "nvarchar(500)", maxLength: 500, nullable: true),
                ChangedAt = table.Column<DateTime>(type: "datetime2", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_RequestStatusHistories", x => x.Id);
                table.ForeignKey(
                    name: "FK_RequestStatusHistories_RepairRequests_RepairRequestId",
                    column: x => x.RepairRequestId,
                    principalTable: "RepairRequests",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Cascade);
            });

        migrationBuilder.CreateIndex(
            name: "IX_RepairRequests_CategoryId",
            table: "RepairRequests",
            column: "CategoryId");

        migrationBuilder.CreateIndex(
            name: "IX_RepairRequests_CityId",
            table: "RepairRequests",
            column: "CityId");

        migrationBuilder.CreateIndex(
            name: "IX_RepairRequests_ClientId",
            table: "RepairRequests",
            column: "ClientId");

        migrationBuilder.CreateIndex(
            name: "IX_RepairRequests_HazardTypeId",
            table: "RepairRequests",
            column: "HazardTypeId");

        migrationBuilder.CreateIndex(
            name: "IX_RepairRequests_Status_CityId_CategoryId",
            table: "RepairRequests",
            columns: new[] { "Status", "CityId", "CategoryId" });

        migrationBuilder.CreateIndex(
            name: "IX_RequestAddresses_RepairRequestId",
            table: "RequestAddresses",
            column: "RepairRequestId",
            unique: true);

        migrationBuilder.CreateIndex(
            name: "IX_RequestStatusHistories_RepairRequestId",
            table: "RequestStatusHistories",
            column: "RepairRequestId");
    }

    /// <inheritdoc />
    protected override void Down(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.DropTable(
            name: "RequestAddresses");

        migrationBuilder.DropTable(
            name: "RequestStatusHistories");

        migrationBuilder.DropTable(
            name: "RepairRequests");

        migrationBuilder.DropTable(
            name: "HazardTypes");
    }
}
