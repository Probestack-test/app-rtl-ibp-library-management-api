package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.probestack.forgestudio.design.model.Book;
import java.util.ArrayList;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * BookListResponse
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-12T10:22:47.840585348Z[GMT]")public class BookListResponse {

  @Valid
  private List<@Valid Book> items = new ArrayList<>();

  private Integer page;

  private Integer limit;

  private Integer total;

  public BookListResponse() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public BookListResponse(List<@Valid Book> items, Integer page, Integer limit, Integer total) {
    this.items = items;
    this.page = page;
    this.limit = limit;
    this.total = total;
  }

  public BookListResponse items(List<@Valid Book> items) {
    this.items = items;
    return this;
  }

  public BookListResponse addItemsItem(Book itemsItem) {
    if (this.items == null) {
      this.items = new ArrayList<>();
    }
    this.items.add(itemsItem);
    return this;
  }

  /**
   * Get items
   * @return items
  */
  @NotNull @Valid   @Schema(name = "items", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("items")
  public List<@Valid Book> getItems() {
    return items;
  }

  public void setItems(List<@Valid Book> items) {
    this.items = items;
  }

  public BookListResponse page(Integer page) {
    this.page = page;
    return this;
  }

  /**
   * Get page
   * @return page
  */
  @NotNull   @Schema(name = "page", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("page")
  public Integer getPage() {
    return page;
  }

  public void setPage(Integer page) {
    this.page = page;
  }

  public BookListResponse limit(Integer limit) {
    this.limit = limit;
    return this;
  }

  /**
   * Get limit
   * @return limit
  */
  @NotNull   @Schema(name = "limit", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("limit")
  public Integer getLimit() {
    return limit;
  }

  public void setLimit(Integer limit) {
    this.limit = limit;
  }

  public BookListResponse total(Integer total) {
    this.total = total;
    return this;
  }

  /**
   * Get total
   * @return total
  */
  @NotNull   @Schema(name = "total", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("total")
  public Integer getTotal() {
    return total;
  }

  public void setTotal(Integer total) {
    this.total = total;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    BookListResponse bookListResponse = (BookListResponse) o;
    return Objects.equals(this.items, bookListResponse.items) &&
        Objects.equals(this.page, bookListResponse.page) &&
        Objects.equals(this.limit, bookListResponse.limit) &&
        Objects.equals(this.total, bookListResponse.total);
  }

  @Override
  public int hashCode() {
    return Objects.hash(items, page, limit, total);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class BookListResponse {\n");
    sb.append("    items: ").append(toIndentedString(items)).append("\n");
    sb.append("    page: ").append(toIndentedString(page)).append("\n");
    sb.append("    limit: ").append(toIndentedString(limit)).append("\n");
    sb.append("    total: ").append(toIndentedString(total)).append("\n");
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

