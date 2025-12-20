package ru.mirea.lyakinda.employeedb;


import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "superheroes")
public class SuperHero {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    public String realName;
    public String universe;
    public String powers;
    public int powerLevel;
    public String firstAppearance;

    // Конструктор по умолчанию
    public SuperHero() {}

    // Конструктор с параметрами
    public SuperHero(String name, String realName, String universe,
                     String powers, int powerLevel, String firstAppearance) {
        this.name = name;
        this.realName = realName;
        this.universe = universe;
        this.powers = powers;
        this.powerLevel = powerLevel;
        this.firstAppearance = firstAppearance;
    }

    // Геттеры и сеттеры
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }

    public String getUniverse() { return universe; }
    public void setUniverse(String universe) { this.universe = universe; }

    public String getPowers() { return powers; }
    public void setPowers(String powers) { this.powers = powers; }

    public int getPowerLevel() { return powerLevel; }
    public void setPowerLevel(int powerLevel) { this.powerLevel = powerLevel; }

    public String getFirstAppearance() { return firstAppearance; }
    public void setFirstAppearance(String firstAppearance) {
        this.firstAppearance = firstAppearance;
    }

    @Override
    public String toString() {
        return name + " (" + realName + ") - " + universe;
    }
}