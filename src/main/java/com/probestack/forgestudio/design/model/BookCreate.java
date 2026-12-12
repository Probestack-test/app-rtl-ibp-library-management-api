package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * BookCreate
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-12T10:22:47.840585348Z[GMT]")public class BookCreate {

  private String title;

  private String author;

  private String isbn;

  private Integer publishedYear;

  public BookCreate() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public BookCreate(String title, String author, String isbn) {
    this.title = title;
    this.author = author;
    this.isbn = isbn;
  }

  public BookCreate title(String title) {
    this.title = title;
    return this;
  }

  /**
   * Get title
   * @return title
  */
  @NotNull @Size(min = 1, max = 200)   @Schema(name = "title", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("title")
  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public BookCreate author(String author) {
    this.author = author;
    return this;
  }

  /**
   * Get author
   * @return author
  */
  @NotNull @Size(min = 1, max = 120)   @Schema(name = "author", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("author")
  public String getAuthor() {
    return author;
  }

  public void setAuthor(String author) {
    this.author = author;
  }

  public BookCreate isbn(String isbn) {
    this.isbn = isbn;
    return this;
  }

  /**
   * Get isbn
   * @return isbn
  */
  @NotNull @Pattern(regexp = "^(?:\\d{10}|\\d{13})$")   @Schema(name = "isbn", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("isbn")
  public String getIsbn() {
    return isbn;
  }

  public void setIsbn(String isbn) {
    this.isbn = isbn;
  }

  public BookCreate publishedYear(Integer publishedYear) {
    this.publishedYear = publishedYear;
    return this;
  }

  /**
   * Get publishedYear
   * minimum: 1400
   * maximum: 2100
   * @return publishedYear
  */
  @Min(1400) @Max(2100)   @Schema(name = "publishedYear", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("publishedYear")
  public Integer getPublishedYear() {
    return publishedYear;
  }

  public void setPublishedYear(Integer publishedYear) {
    this.publishedYear = publishedYear;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    BookCreate bookCreate = (BookCreate) o;
    return Objects.equals(this.title, bookCreate.title) &&
        Objects.equals(this.author, bookCreate.author) &&
        Objects.equals(this.isbn, bookCreate.isbn) &&
        Objects.equals(this.publishedYear, bookCreate.publishedYear);
  }

  @Override
  public int hashCode() {
    return Objects.hash(title, author, isbn, publishedYear);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class BookCreate {\n");
    sb.append("    title: ").append(toIndentedString(title)).append("\n");
    sb.append("    author: ").append(toIndentedString(author)).append("\n");
    sb.append("    isbn: ").append(toIndentedString(isbn)).append("\n");
    sb.append("    publishedYear: ").append(toIndentedString(publishedYear)).append("\n");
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

