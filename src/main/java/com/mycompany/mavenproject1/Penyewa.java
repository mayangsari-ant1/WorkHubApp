/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject1;

import java.io.Serializable;

public class Penyewa implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idPenyewa;
    private String namaPenyewa;
    private String email;

    // Constructor lama tetap dipertahankan (Overloading)
    public Penyewa(String idPenyewa, String namaPenyewa) {
        this(idPenyewa, namaPenyewa, "-");
    }

    public Penyewa(String idPenyewa, String namaPenyewa, String email) {
        this.idPenyewa = idPenyewa;
        this.namaPenyewa = namaPenyewa;
        this.email = email;
    }

    public String getIdPenyewa() { return idPenyewa; }
    public String getNamaPenyewa() { return namaPenyewa; }
    public String getEmail() { return (email == null || email.isBlank()) ? "-" : email; }
}