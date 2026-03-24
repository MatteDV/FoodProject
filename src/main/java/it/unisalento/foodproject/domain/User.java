package it.unisalento.foodproject.domain;

import org.springframework.data.annotation.Id;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

public class User {

    @Id
    private String id;
    private String nome;
    private String cognome;
    private String email;
    private String password;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate birthDate;
    
    private int weight;
    private int height;
    private String gender;
    private double activityLevel;   // Sedentario, Leggermente attivo, Attivo, Molto attivo, Estremamente attivo
    /*
        Sedentario (poco/nessun esercizio): BMR * 1,2
        Leggermente attivo (1-3 volte/settimana): BMR * 1,375
        Moderatamente attivo (3-5 volte/settimana): BMR * 1,55
        Molto attivo (6-7 volte/settimana): BMR * 1,725
        Estremamente attivo (esercizio fisico 2 volte al giorno): BMR * 1,9
    */
    private double dailyCalories;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public double getActivityLevel() {
        return activityLevel;
    }

    public void setActivityLevel(double activityLevel) {
        this.activityLevel = activityLevel;
    }

    public double getDailyCalories() {
        return dailyCalories;
    }

    public void setDailyCalories(double dailyCalories) {
        this.dailyCalories = dailyCalories;
    }
}
