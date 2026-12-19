using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace FixItForMe.DataAccess.Migrations;

/// <inheritdoc />
public partial class _20261219075209_InitialCreate : Migration
{
    /// <inheritdoc />
    protected override void Up(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.CreateTable(
            name: "Categories",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                Slug = table.Column<string>(type: "nvarchar(50)", maxLength: 50, nullable: false),
                NameEn = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: false),
                NameAr = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: false),
                RequiresLicense = table.Column<bool>(type: "bit", nullable: false),
                IsActive = table.Column<bool>(type: "bit", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_Categories", x => x.Id);
            });

        migrationBuilder.CreateTable(
            name: "Cities",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                NameEn = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: false),
                NameAr = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: false),
                IsActive = table.Column<bool>(type: "bit", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_Cities", x => x.Id);
            });

        migrationBuilder.CreateTable(
            name: "PhoneVerifications",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                PhoneE164 = table.Column<string>(type: "nvarchar(13)", maxLength: 13, nullable: false),
                CodeHash = table.Column<string>(type: "nvarchar(64)", maxLength: 64, nullable: false),
                Purpose = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                ExpiresAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false),
                Attempts = table.Column<short>(type: "smallint", nullable: false),
                ConsumedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: true),
                CreatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_PhoneVerifications", x => x.Id);
                table.CheckConstraint("CK_PV_Attempts", "[Attempts] BETWEEN 0 AND 10");
            });

        migrationBuilder.CreateTable(
            name: "Users",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                Role = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                PhoneE164 = table.Column<string>(type: "nvarchar(13)", maxLength: 13, nullable: false),
                FullName = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: false),
                Email = table.Column<string>(type: "nvarchar(254)", maxLength: 254, nullable: true),
                PasswordHash = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: false),
                PhoneVerifiedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: true),
                Status = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                CreatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false),
                UpdatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_Users", x => x.Id);
                table.CheckConstraint("CK_Users_Phone", "[PhoneE164] LIKE '+201[0125][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]'");
            });

        migrationBuilder.CreateTable(
            name: "Services",
            columns: table => new
            {
                Id = table.Column<int>(type: "int", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                CategoryId = table.Column<long>(type: "bigint", nullable: false),
                Name = table.Column<string>(type: "nvarchar(150)", maxLength: 150, nullable: false),
                Description = table.Column<string>(type: "nvarchar(1000)", maxLength: 1000, nullable: true),
                StartingPrice = table.Column<decimal>(type: "decimal(18,2)", precision: 18, scale: 2, nullable: true),
                IsEmergency = table.Column<bool>(type: "bit", nullable: false),
                EmergencyFee = table.Column<decimal>(type: "decimal(18,2)", precision: 18, scale: 2, nullable: false),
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
                    onDelete: ReferentialAction.Restrict);
            });

        migrationBuilder.CreateTable(
            name: "RefreshTokens",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                UserId = table.Column<long>(type: "bigint", nullable: false),
                TokenHash = table.Column<string>(type: "nvarchar(64)", maxLength: 64, nullable: false),
                ExpiresAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false),
                CreatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false),
                RevokedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: true),
                ReplacedByTokenHash = table.Column<string>(type: "nvarchar(max)", nullable: true)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_RefreshTokens", x => x.Id);
                table.ForeignKey(
                    name: "FK_RefreshTokens_Users_UserId",
                    column: x => x.UserId,
                    principalTable: "Users",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Cascade);
            });

        migrationBuilder.CreateTable(
            name: "TechnicianProfiles",
            columns: table => new
            {
                UserId = table.Column<long>(type: "bigint", nullable: false),
                Bio = table.Column<string>(type: "nvarchar(max)", nullable: true),
                YearsExperience = table.Column<short>(type: "smallint", nullable: true),
                VerificationStatus = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                VerifiedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: true),
                VerifiedById = table.Column<long>(type: "bigint", nullable: true),
                StatusReason = table.Column<string>(type: "nvarchar(max)", nullable: true),
                AcceptsEmergencies = table.Column<bool>(type: "bit", nullable: false),
                CreatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false),
                UpdatedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_TechnicianProfiles", x => x.UserId);
                table.CheckConstraint("CK_TP_Verified", "[VerificationStatus] <> 'Verified' OR [VerifiedAt] IS NOT NULL");
                table.CheckConstraint("CK_TP_Years", "[YearsExperience] IS NULL OR [YearsExperience] BETWEEN 0 AND 70");
                table.ForeignKey(
                    name: "FK_TechnicianProfiles_Users_UserId",
                    column: x => x.UserId,
                    principalTable: "Users",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Cascade);
                table.ForeignKey(
                    name: "FK_TechnicianProfiles_Users_VerifiedById",
                    column: x => x.VerifiedById,
                    principalTable: "Users",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
            });

        migrationBuilder.CreateTable(
            name: "TechnicianCategories",
            columns: table => new
            {
                TechnicianId = table.Column<long>(type: "bigint", nullable: false),
                CategoryId = table.Column<long>(type: "bigint", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_TechnicianCategories", x => new { x.TechnicianId, x.CategoryId });
                table.ForeignKey(
                    name: "FK_TechnicianCategories_Categories_CategoryId",
                    column: x => x.CategoryId,
                    principalTable: "Categories",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
                table.ForeignKey(
                    name: "FK_TechnicianCategories_TechnicianProfiles_TechnicianId",
                    column: x => x.TechnicianId,
                    principalTable: "TechnicianProfiles",
                    principalColumn: "UserId",
                    onDelete: ReferentialAction.Cascade);
            });

        migrationBuilder.CreateTable(
            name: "TechnicianCities",
            columns: table => new
            {
                TechnicianId = table.Column<long>(type: "bigint", nullable: false),
                CityId = table.Column<long>(type: "bigint", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_TechnicianCities", x => new { x.TechnicianId, x.CityId });
                table.ForeignKey(
                    name: "FK_TechnicianCities_Cities_CityId",
                    column: x => x.CityId,
                    principalTable: "Cities",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
                table.ForeignKey(
                    name: "FK_TechnicianCities_TechnicianProfiles_TechnicianId",
                    column: x => x.TechnicianId,
                    principalTable: "TechnicianProfiles",
                    principalColumn: "UserId",
                    onDelete: ReferentialAction.Cascade);
            });

        migrationBuilder.CreateTable(
            name: "VerificationDocuments",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                TechnicianId = table.Column<long>(type: "bigint", nullable: false),
                DocType = table.Column<string>(type: "nvarchar(30)", maxLength: 30, nullable: false),
                CategoryId = table.Column<long>(type: "bigint", nullable: true),
                StorageKey = table.Column<string>(type: "nvarchar(300)", maxLength: 300, nullable: false),
                Status = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                RejectionReason = table.Column<string>(type: "nvarchar(max)", nullable: true),
                ReviewedById = table.Column<long>(type: "bigint", nullable: true),
                ReviewedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: true),
                SubmittedAt = table.Column<DateTimeOffset>(type: "datetimeoffset", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_VerificationDocuments", x => x.Id);
                table.CheckConstraint("CK_VD_Reject", "[Status] <> 'Rejected' OR LEN(LTRIM(RTRIM(ISNULL([RejectionReason], '')))) > 0");
                table.CheckConstraint("CK_VD_Review", "([Status] = 'Pending' AND [ReviewedById] IS NULL AND [ReviewedAt] IS NULL) OR ([Status] <> 'Pending' AND [ReviewedById] IS NOT NULL AND [ReviewedAt] IS NOT NULL)");
                table.ForeignKey(
                    name: "FK_VerificationDocuments_Categories_CategoryId",
                    column: x => x.CategoryId,
                    principalTable: "Categories",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
                table.ForeignKey(
                    name: "FK_VerificationDocuments_TechnicianProfiles_TechnicianId",
                    column: x => x.TechnicianId,
                    principalTable: "TechnicianProfiles",
                    principalColumn: "UserId",
                    onDelete: ReferentialAction.Cascade);
                table.ForeignKey(
                    name: "FK_VerificationDocuments_Users_ReviewedById",
                    column: x => x.ReviewedById,
                    principalTable: "Users",
                    principalColumn: "Id",
                    onDelete: ReferentialAction.Restrict);
            });

        migrationBuilder.CreateIndex(
            name: "IX_Categories_Slug",
            table: "Categories",
            column: "Slug",
            unique: true);

        migrationBuilder.CreateIndex(
            name: "IX_Cities_NameEn",
            table: "Cities",
            column: "NameEn",
            unique: true);

        migrationBuilder.CreateIndex(
            name: "IX_PhoneVerifications_PhoneE164_CreatedAt",
            table: "PhoneVerifications",
            columns: new[] { "PhoneE164", "CreatedAt" });

        migrationBuilder.CreateIndex(
            name: "IX_RefreshTokens_TokenHash",
            table: "RefreshTokens",
            column: "TokenHash",
            unique: true);

        migrationBuilder.CreateIndex(
            name: "IX_RefreshTokens_UserId",
            table: "RefreshTokens",
            column: "UserId");

        migrationBuilder.CreateIndex(
            name: "IX_Services_CategoryId",
            table: "Services",
            column: "CategoryId");

        migrationBuilder.CreateIndex(
            name: "IX_TechnicianCategories_CategoryId_TechnicianId",
            table: "TechnicianCategories",
            columns: new[] { "CategoryId", "TechnicianId" });

        migrationBuilder.CreateIndex(
            name: "IX_TechnicianCities_CityId_TechnicianId",
            table: "TechnicianCities",
            columns: new[] { "CityId", "TechnicianId" });

        migrationBuilder.CreateIndex(
            name: "IX_TechnicianProfiles_VerificationStatus",
            table: "TechnicianProfiles",
            column: "VerificationStatus");

        migrationBuilder.CreateIndex(
            name: "IX_TechnicianProfiles_VerifiedById",
            table: "TechnicianProfiles",
            column: "VerifiedById");

        migrationBuilder.CreateIndex(
            name: "IX_Users_Email",
            table: "Users",
            column: "Email",
            unique: true,
            filter: "[Email] IS NOT NULL");

        migrationBuilder.CreateIndex(
            name: "IX_Users_PhoneE164",
            table: "Users",
            column: "PhoneE164",
            unique: true);

        migrationBuilder.CreateIndex(
            name: "IX_VerificationDocuments_CategoryId",
            table: "VerificationDocuments",
            column: "CategoryId");

        migrationBuilder.CreateIndex(
            name: "IX_VerificationDocuments_ReviewedById",
            table: "VerificationDocuments",
            column: "ReviewedById");

        migrationBuilder.CreateIndex(
            name: "IX_VerificationDocuments_SubmittedAt",
            table: "VerificationDocuments",
            column: "SubmittedAt",
            filter: "[Status] = 'Pending'");

        migrationBuilder.CreateIndex(
            name: "IX_VerificationDocuments_TechnicianId_DocType_Status",
            table: "VerificationDocuments",
            columns: new[] { "TechnicianId", "DocType", "Status" });
    }

    /// <inheritdoc />
    protected override void Down(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.DropTable(
            name: "PhoneVerifications");

        migrationBuilder.DropTable(
            name: "RefreshTokens");

        migrationBuilder.DropTable(
            name: "Services");

        migrationBuilder.DropTable(
            name: "TechnicianCategories");

        migrationBuilder.DropTable(
            name: "TechnicianCities");

        migrationBuilder.DropTable(
            name: "VerificationDocuments");

        migrationBuilder.DropTable(
            name: "Cities");

        migrationBuilder.DropTable(
            name: "Categories");

        migrationBuilder.DropTable(
            name: "TechnicianProfiles");

        migrationBuilder.DropTable(
            name: "Users");
    }
}
