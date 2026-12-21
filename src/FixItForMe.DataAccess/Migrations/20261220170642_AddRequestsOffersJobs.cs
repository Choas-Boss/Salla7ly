using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace FixItForMe.DataAccess.Migrations;

/// <inheritdoc />
public partial class _20261220170642_AddRequestsOffersJobs : Migration
{
    /// <inheritdoc />
    protected override void Up(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.CreateTable(
            name: "RepairRequests",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                ClientId = table.Column<long>(type: "bigint", nullable: false),
                AssignedTechnicianId = table.Column<long>(type: "bigint", nullable: true),
                CategoryId = table.Column<long>(type: "bigint", nullable: false),
                CityId = table.Column<long>(type: "bigint", nullable: false),
                ServiceId = table.Column<int>(type: "int", nullable: true),
                Title = table.Column<string>(type: "nvarchar(150)", maxLength: 150, nullable: false),
                Description = table.Column<string>(type: "nvarchar(2000)", maxLength: 2000, nullable: false),
                IsEmergency = table.Column<bool>(type: "bit", nullable: false),
                Status = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                RowVersion = table.Column<byte[]>(type: "rowversion", rowVersion: true, nullable: false),
                CreatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false),
                UpdatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false)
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
                    name: "FK_RepairRequests_Services_ServiceId",
                    column: x => x.ServiceId,
                    principalTable: "Services",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
                table.ForeignKey(
                    name: "FK_RepairRequests_Users_AssignedTechnicianId",
                    column: x => x.AssignedTechnicianId,
                    principalTable: "Users",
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
            name: "JobParts",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                RequestId = table.Column<long>(type: "bigint", nullable: false),
                Name = table.Column<string>(type: "nvarchar(150)", maxLength: 150, nullable: false),
                UnitPrice = table.Column<decimal>(type: "decimal(18,2)", precision: 18, scale: 2, nullable: false),
                Quantity = table.Column<int>(type: "int", nullable: false),
                Status = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                CreatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false),
                DecidedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: true)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_JobParts", x => x.Id);
                table.ForeignKey(
                    name: "FK_JobParts_RepairRequests_RequestId",
                    column: x => x.RequestId,
                    principalTable: "RepairRequests",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Cascade);
            });

        migrationBuilder.CreateTable(
            name: "Notifications",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                UserId = table.Column<long>(type: "bigint", nullable: false),
                RequestId = table.Column<long>(type: "bigint", nullable: true),
                Title = table.Column<string>(type: "nvarchar(150)", maxLength: 150, nullable: false),
                Message = table.Column<string>(type: "nvarchar(500)", maxLength: 500, nullable: false),
                IsRead = table.Column<bool>(type: "bit", nullable: false),
                CreatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_Notifications", x => x.Id);
                table.ForeignKey(
                    name: "FK_Notifications_RepairRequests_RequestId",
                    column: x => x.RequestId,
                    principalTable: "RepairRequests",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
                table.ForeignKey(
                    name: "FK_Notifications_Users_UserId",
                    column: x => x.UserId,
                    principalTable: "Users",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Cascade);
            });

        migrationBuilder.CreateTable(
            name: "Offers",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                RequestId = table.Column<long>(type: "bigint", nullable: false),
                TechnicianId = table.Column<long>(type: "bigint", nullable: false),
                Price = table.Column<decimal>(type: "decimal(18,2)", precision: 18, scale: 2, nullable: false),
                EstimatedHours = table.Column<int>(type: "int", nullable: false),
                Note = table.Column<string>(type: "nvarchar(500)", maxLength: 500, nullable: true),
                Status = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                RowVersion = table.Column<byte[]>(type: "rowversion", rowVersion: true, nullable: false),
                CreatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_Offers", x => x.Id);
                table.ForeignKey(
                    name: "FK_Offers_RepairRequests_RequestId",
                    column: x => x.RequestId,
                    principalTable: "RepairRequests",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Cascade);
                table.ForeignKey(
                    name: "FK_Offers_Users_TechnicianId",
                    column: x => x.TechnicianId,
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
                RequestId = table.Column<long>(type: "bigint", nullable: false),
                Street = table.Column<string>(type: "nvarchar(200)", maxLength: 200, nullable: false),
                Details = table.Column<string>(type: "nvarchar(500)", maxLength: 500, nullable: false),
                Latitude = table.Column<double>(type: "float", nullable: true),
                Longitude = table.Column<double>(type: "float", nullable: true)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_RequestAddresses", x => x.Id);
                table.ForeignKey(
                    name: "FK_RequestAddresses_RepairRequests_RequestId",
                    column: x => x.RequestId,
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
                RequestId = table.Column<long>(type: "bigint", nullable: false),
                FromStatus = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                ToStatus = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                ChangedByUserId = table.Column<long>(type: "bigint", nullable: true),
                ChangedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_RequestStatusHistories", x => x.Id);
                table.ForeignKey(
                    name: "FK_RequestStatusHistories_RepairRequests_RequestId",
                    column: x => x.RequestId,
                    principalTable: "RepairRequests",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Cascade);
                table.ForeignKey(
                    name: "FK_RequestStatusHistories_Users_ChangedByUserId",
                    column: x => x.ChangedByUserId,
                    principalTable: "Users",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
            });

        migrationBuilder.CreateTable(
            name: "Reviews",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                RequestId = table.Column<long>(type: "bigint", nullable: false),
                ClientId = table.Column<long>(type: "bigint", nullable: false),
                TechnicianId = table.Column<long>(type: "bigint", nullable: false),
                Rating = table.Column<int>(type: "int", nullable: false),
                Comment = table.Column<string>(type: "nvarchar(1000)", maxLength: 1000, nullable: true),
                CreatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_Reviews", x => x.Id);
                table.CheckConstraint("CK_Reviews_Rating", "[Rating] BETWEEN 1 AND 5");
                table.ForeignKey(
                    name: "FK_Reviews_RepairRequests_RequestId",
                    column: x => x.RequestId,
                    principalTable: "RepairRequests",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Cascade);
                table.ForeignKey(
                    name: "FK_Reviews_Users_ClientId",
                    column: x => x.ClientId,
                    principalTable: "Users",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
                table.ForeignKey(
                    name: "FK_Reviews_Users_TechnicianId",
                    column: x => x.TechnicianId,
                    principalTable: "Users",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
            });

        migrationBuilder.CreateIndex(
            name: "IX_JobParts_RequestId",
            table: "JobParts",
            column: "RequestId");

        migrationBuilder.CreateIndex(
            name: "IX_Notifications_RequestId",
            table: "Notifications",
            column: "RequestId");

        migrationBuilder.CreateIndex(
            name: "IX_Notifications_UserId_IsRead",
            table: "Notifications",
            columns: new[] { "UserId", "IsRead" });

        migrationBuilder.CreateIndex(
            name: "IX_Offers_RequestId_TechnicianId",
            table: "Offers",
            columns: new[] { "RequestId", "TechnicianId" },
            unique: true,
            filter: "[Status] <> 'Withdrawn'");

        migrationBuilder.CreateIndex(
            name: "IX_Offers_TechnicianId",
            table: "Offers",
            column: "TechnicianId");

        migrationBuilder.CreateIndex(
            name: "IX_RepairRequests_AssignedTechnicianId",
            table: "RepairRequests",
            column: "AssignedTechnicianId");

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
            name: "IX_RepairRequests_ServiceId",
            table: "RepairRequests",
            column: "ServiceId");

        migrationBuilder.CreateIndex(
            name: "IX_RepairRequests_Status_CityId_CategoryId",
            table: "RepairRequests",
            columns: new[] { "Status", "CityId", "CategoryId" });

        migrationBuilder.CreateIndex(
            name: "IX_RequestAddresses_RequestId",
            table: "RequestAddresses",
            column: "RequestId",
            unique: true);

        migrationBuilder.CreateIndex(
            name: "IX_RequestStatusHistories_ChangedByUserId",
            table: "RequestStatusHistories",
            column: "ChangedByUserId");

        migrationBuilder.CreateIndex(
            name: "IX_RequestStatusHistories_RequestId",
            table: "RequestStatusHistories",
            column: "RequestId");

        migrationBuilder.CreateIndex(
            name: "IX_Reviews_ClientId",
            table: "Reviews",
            column: "ClientId");

        migrationBuilder.CreateIndex(
            name: "IX_Reviews_RequestId",
            table: "Reviews",
            column: "RequestId",
            unique: true);

        migrationBuilder.CreateIndex(
            name: "IX_Reviews_TechnicianId",
            table: "Reviews",
            column: "TechnicianId");
    }

    /// <inheritdoc />
    protected override void Down(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.DropTable(
            name: "JobParts");

        migrationBuilder.DropTable(
            name: "Notifications");

        migrationBuilder.DropTable(
            name: "Offers");

        migrationBuilder.DropTable(
            name: "RequestAddresses");

        migrationBuilder.DropTable(
            name: "RequestStatusHistories");

        migrationBuilder.DropTable(
            name: "Reviews");

        migrationBuilder.DropTable(
            name: "RepairRequests");
    }
}
