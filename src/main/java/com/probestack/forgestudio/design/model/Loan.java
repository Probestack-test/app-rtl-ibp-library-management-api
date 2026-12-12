package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.UUID;
import org.openapitools.jackson.nullable.JsonNullable;
import org.springframework.format.annotation.DateTimeFormat;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * Loan
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-12T10:22:47.840585348Z[GMT]")public class Loan {

  private UUID id;

  private UUID bookId;

  private UUID memberId;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime borrowedAt;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime dueAt;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private JsonNullable<OffsetDateTime> returnedAt = JsonNullable.<OffsetDateTime>undefined();

  /**
   * Gets or Sets status
   */
  public enum StatusEnum {
    ACTIVE("ACTIVE"),
    
    RETURNED("RETURNED"),
    
    OVERDUE("OVERDUE");

    private String value;

    StatusEnum(String value) {
      this.value = value;
    }

    @JsonValue
    public String getValue() {
      return value;
    }

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    @JsonCreator
    public static StatusEnum fromValue(String value) {
      for (StatusEnum b : StatusEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }
  }
  private StatusEnum status;

  public Loan() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public Loan(UUID id, UUID bookId, UUID memberId, OffsetDateTime borrowedAt, OffsetDateTime dueAt, StatusEnum status) {
    this.id = id;
    this.bookId = bookId;
    this.memberId = memberId;
    this.borrowedAt = borrowedAt;
    this.dueAt = dueAt;
    this.status = status;
  }

  public Loan id(UUID id) {
    this.id = id;
    return this;
  }

  /**
   * Get id
   * @return id
  */
  @NotNull @Valid   @Schema(name = "id", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id")
  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public Loan bookId(UUID bookId) {
    this.bookId = bookId;
    return this;
  }

  /**
   * Get bookId
   * @return bookId
  */
  @NotNull @Valid   @Schema(name = "bookId", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("bookId")
  public UUID getBookId() {
    return bookId;
  }

  public void setBookId(UUID bookId) {
    this.bookId = bookId;
  }

  public Loan memberId(UUID memberId) {
    this.memberId = memberId;
    return this;
  }

  /**
   * Get memberId
   * @return memberId
  */
  @NotNull @Valid   @Schema(name = "memberId", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("memberId")
  public UUID getMemberId() {
    return memberId;
  }

  public void setMemberId(UUID memberId) {
    this.memberId = memberId;
  }

  public Loan borrowedAt(OffsetDateTime borrowedAt) {
    this.borrowedAt = borrowedAt;
    return this;
  }

  /**
   * Get borrowedAt
   * @return borrowedAt
  */
  @NotNull @Valid   @Schema(name = "borrowedAt", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("borrowedAt")
  public OffsetDateTime getBorrowedAt() {
    return borrowedAt;
  }

  public void setBorrowedAt(OffsetDateTime borrowedAt) {
    this.borrowedAt = borrowedAt;
  }

  public Loan dueAt(OffsetDateTime dueAt) {
    this.dueAt = dueAt;
    return this;
  }

  /**
   * Get dueAt
   * @return dueAt
  */
  @NotNull @Valid   @Schema(name = "dueAt", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("dueAt")
  public OffsetDateTime getDueAt() {
    return dueAt;
  }

  public void setDueAt(OffsetDateTime dueAt) {
    this.dueAt = dueAt;
  }

  public Loan returnedAt(OffsetDateTime returnedAt) {
    this.returnedAt = JsonNullable.of(returnedAt);
    return this;
  }

  /**
   * Get returnedAt
   * @return returnedAt
  */
  @Valid   @Schema(name = "returnedAt", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("returnedAt")
  public JsonNullable<OffsetDateTime> getReturnedAt() {
    return returnedAt;
  }

  public void setReturnedAt(JsonNullable<OffsetDateTime> returnedAt) {
    this.returnedAt = returnedAt;
  }

  public Loan status(StatusEnum status) {
    this.status = status;
    return this;
  }

  /**
   * Get status
   * @return status
  */
  @NotNull   @Schema(name = "status", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("status")
  public StatusEnum getStatus() {
    return status;
  }

  public void setStatus(StatusEnum status) {
    this.status = status;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Loan loan = (Loan) o;
    return Objects.equals(this.id, loan.id) &&
        Objects.equals(this.bookId, loan.bookId) &&
        Objects.equals(this.memberId, loan.memberId) &&
        Objects.equals(this.borrowedAt, loan.borrowedAt) &&
        Objects.equals(this.dueAt, loan.dueAt) &&
        equalsNullable(this.returnedAt, loan.returnedAt) &&
        Objects.equals(this.status, loan.status);
  }

  private static <T> boolean equalsNullable(JsonNullable<T> a, JsonNullable<T> b) {
    return a == b || (a != null && b != null && a.isPresent() && b.isPresent() && Objects.deepEquals(a.get(), b.get()));
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, bookId, memberId, borrowedAt, dueAt, hashCodeNullable(returnedAt), status);
  }

  private static <T> int hashCodeNullable(JsonNullable<T> a) {
    if (a == null) {
      return 1;
    }
    return a.isPresent() ? Arrays.deepHashCode(new Object[]{a.get()}) : 31;
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class Loan {\n");
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    bookId: ").append(toIndentedString(bookId)).append("\n");
    sb.append("    memberId: ").append(toIndentedString(memberId)).append("\n");
    sb.append("    borrowedAt: ").append(toIndentedString(borrowedAt)).append("\n");
    sb.append("    dueAt: ").append(toIndentedString(dueAt)).append("\n");
    sb.append("    returnedAt: ").append(toIndentedString(returnedAt)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }
}

