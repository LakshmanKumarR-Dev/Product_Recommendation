package com.recommenda.model;

/**
 * Product Model — represents a product in the recommendation system.
 */
public class Product {

    private int id;
    private String name;
    private String category;
    private double price;
    private double rating;
    private String description;
    private String imageUrl;

    // ── Constructors ──────────────────────────

    public Product() {}

    public Product(int id, String name, String category,
                   double price, double rating,
                   String description, String imageUrl) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.rating = rating;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    // ── Getters & Setters ─────────────────────

    public int getId()                   { return id; }
    public void setId(int id)            { this.id = id; }

    public String getName()              { return name; }
    public void setName(String name)     { this.name = name; }

    public String getCategory()          { return category; }
    public void setCategory(String cat)  { this.category = cat; }

    public double getPrice()             { return price; }
    public void setPrice(double price)   { this.price = price; }

    public double getRating()            { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getDescription()       { return description; }
    public void setDescription(String d) { this.description = d; }

    public String getImageUrl()          { return imageUrl; }
    public void setImageUrl(String url)  { this.imageUrl = url; }

    // ── JSON Serialization ────────────────────

    /**
     * Converts this product to a JSON string manually
     * (No external libraries required).
     */
    public String toJson() {
        return "{"
            + "\"id\":" + id + ","
            + "\"name\":\"" + escapeJson(name) + "\","
            + "\"category\":\"" + escapeJson(category) + "\","
            + "\"price\":" + price + ","
            + "\"rating\":" + rating + ","
            + "\"description\":\"" + escapeJson(description) + "\","
            + "\"imageUrl\":\"" + escapeJson(imageUrl) + "\""
            + "}";
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name + "', category='" + category + "'}";
    }
}
