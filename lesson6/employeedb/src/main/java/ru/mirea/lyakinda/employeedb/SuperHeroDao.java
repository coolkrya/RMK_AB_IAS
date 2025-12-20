package ru.mirea.lyakinda.employeedb;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface SuperHeroDao {

    @Query("SELECT * FROM superheroes")
    List<SuperHero> getAll();

    @Query("SELECT * FROM superheroes WHERE id = :id")
    SuperHero getById(long id);

    @Query("SELECT * FROM superheroes WHERE name LIKE :name LIMIT 1")
    SuperHero findByName(String name);

    @Query("SELECT * FROM superheroes WHERE universe = :universe")
    List<SuperHero> getByUniverse(String universe);

    @Query("SELECT * FROM superheroes WHERE powerLevel >= :minPower")
    List<SuperHero> getByPowerLevel(int minPower);

    @Insert
    void insert(SuperHero superhero);

    @Update
    void update(SuperHero superhero);

    @Delete
    void delete(SuperHero superhero);

    @Query("DELETE FROM superheroes")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM superheroes")
    int getCount();
}