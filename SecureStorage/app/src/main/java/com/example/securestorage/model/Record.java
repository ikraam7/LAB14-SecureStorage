package com.example.securestorage.model;


// Représente un enregistrement simple (id, pseudo, age)
public class Record {
    public final int id;
    public final String alias;
    public final int age;

    public Record(int id, String alias, int age) {
        this.id = id;
        this.alias = alias;
        this.age = age;
    }
}
