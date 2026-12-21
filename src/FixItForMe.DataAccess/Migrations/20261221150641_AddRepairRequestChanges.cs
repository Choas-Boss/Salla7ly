using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace FixItForMe.DataAccess.Migrations;

/// <inheritdoc />
public partial class _20261221150641_AddRepairRequestChanges : Migration
{
    /// <inheritdoc />
    protected override void Up(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.AlterColumn<string>(
            name: "FromStatus",
            table: "RequestStatusHistories",
            type: "nvarchar(20)",
            maxLength: 20,
            nullable: true,
            oldClrType: typeof(string),
            oldType: "nvarchar(20)",
            oldMaxLength: 20);

        migrationBuilder.AddColumn<string>(
            name: "Reason",
            table: "RequestStatusHistories",
            type: "nvarchar(max)",
            nullable: true);

        migrationBuilder.AddColumn<string>(
            name: "Building",
            table: "RequestAddresses",
            type: "nvarchar(max)",
            nullable: false,
            defaultValue: "");

        migrationBuilder.AddColumn<string>(
            name: "Floor",
            table: "RequestAddresses",
            type: "nvarchar(max)",
            nullable: true);

        migrationBuilder.AddColumn<string>(
            name: "Notes",
            table: "RequestAddresses",
            type: "nvarchar(max)",
            nullable: true);

        migrationBuilder.AddColumn<long>(
            name: "HazardTypeId",
            table: "RepairRequests",
            type: "bigint",
            nullable: true);

        migrationBuilder.CreateTable(
            name: "HazardTypes",
            columns: table => new
            {
                Id = table.Column<long>(type: "bigint", nullable: false)
                    .Annotation("SqlServer:Identity", "1, 1"),
                Name = table.Column<string>(type: "nvarchar(max)", nullable: false)
            },
            constraints: table =>
            {
                table.PrimaryKey("PK_HazardTypes", x => x.Id);
            });

        migrationBuilder.CreateIndex(
            name: "IX_RepairRequests_HazardTypeId",
            table: "RepairRequests",
            column: "HazardTypeId");

        migrationBuilder.AddForeignKey(
            name: "FK_RepairRequests_HazardTypes_HazardTypeId",
            table: "RepairRequests",
            column: "HazardTypeId",
            principalTable: "HazardTypes",
            principalColumn: "Id");
    }

    /// <inheritdoc />
    protected override void Down(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.DropForeignKey(
            name: "FK_RepairRequests_HazardTypes_HazardTypeId",
            table: "RepairRequests");

        migrationBuilder.DropTable(
            name: "HazardTypes");

        migrationBuilder.DropIndex(
            name: "IX_RepairRequests_HazardTypeId",
            table: "RepairRequests");

        migrationBuilder.DropColumn(
            name: "Reason",
            table: "RequestStatusHistories");

        migrationBuilder.DropColumn(
            name: "Building",
            table: "RequestAddresses");

        migrationBuilder.DropColumn(
            name: "Floor",
            table: "RequestAddresses");

        migrationBuilder.DropColumn(
            name: "Notes",
            table: "RequestAddresses");

        migrationBuilder.DropColumn(
            name: "HazardTypeId",
            table: "RepairRequests");

        migrationBuilder.AlterColumn<string>(
            name: "FromStatus",
            table: "RequestStatusHistories",
            type: "nvarchar(20)",
            maxLength: 20,
            nullable: false,
            defaultValue: "",
            oldClrType: typeof(string),
            oldType: "nvarchar(20)",
            oldMaxLength: 20,
            oldNullable: true);
    }
}
