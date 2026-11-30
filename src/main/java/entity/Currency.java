package entity;

import jakarta.persistence.*;

@Entity
@Table(name = "CURRENCY")
public class Currency {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String abbreviation;
    private String name;
    @Column(name = "units_per_euro")
    private double unitsPerEuro;

    // JPA needs an empty constructor to create objects from database rows.
    public Currency() {
    }

    public Currency(String abbreviation, String name, double unitsPerEuro) {
        this.abbreviation = abbreviation;
        this.name = name;
        this.unitsPerEuro = unitsPerEuro;
    }

    public int getId() { return id; }
    public String getAbbreviation() { return abbreviation; }
    public String getName() { return name; }
    public double getUnitsPerEuro() { return unitsPerEuro; }

    public void setAbbreviation(String abbreviation) { this.abbreviation = abbreviation; }
    public void setName(String name) { this.name = name; }
    public void setUnitsPerEuro(double unitsPerEuro) { this.unitsPerEuro = unitsPerEuro; }

    @Override
    public String toString() {
        return abbreviation + " - " + name;
    }
}
