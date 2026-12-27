// Source code is decompiled from a .class file using FernFlower decompiler (from Intellij IDEA).
package sal7ly.api;

import java.math.BigDecimal;

public class OfferDto {
   private final long id;
   private final long requestId;
   private final long technicianId;
   private final String technicianName;
   private final double averageRating;
   private final BigDecimal price;
   private final int estimatedHours;
   private final String note;
   private final String status;
   private final String createdAt;

   public OfferDto(long var1, long var3, long var5, String var7, double var8, BigDecimal var10, int var11, String var12, String var13, String var14) {
      this.id = var1;
      this.requestId = var3;
      this.technicianId = var5;
      this.technicianName = var7;
      this.averageRating = var8;
      this.price = var10;
      this.estimatedHours = var11;
      this.note = var12;
      this.status = var13;
      this.createdAt = var14;
   }

   public long getId() {
      return this.id;
   }

   public long getRequestId() {
      return this.requestId;
   }

   public long getTechnicianId() {
      return this.technicianId;
   }

   public String getTechnicianName() {
      return this.technicianName;
   }

   public double getAverageRating() {
      return this.averageRating;
   }

   public BigDecimal getPrice() {
      return this.price;
   }

   public int getEstimatedHours() {
      return this.estimatedHours;
   }

   public String getNote() {
      return this.note;
   }

   public String getStatus() {
      return this.status;
   }

   public String getCreatedAt() {
      return this.createdAt;
   }
}