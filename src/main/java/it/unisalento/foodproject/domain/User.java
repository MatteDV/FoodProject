package it.unisalento.foodproject.domain;

import org.springframework.data.annotation.Id;

public class User {

    private String cf;
    private String nome;
    private String cognome;
    private String email;
    private int age;
    private int weight;
    private int height;
    private String sex;
    private double daily_calories;

    @Id
    public String getCf() {
        return cf;
    }

    public void setCf(String cf) {
        this.cf = cf;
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

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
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

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public double getDaily_calories() {
        return daily_calories;
    }

    public void setDaily_calories(double daily_calories) {
        this.daily_calories = daily_calories;
    }
}
