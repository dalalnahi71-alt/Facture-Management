package com.dalal.client_service.entity;
import jakarta.persistence.*;


@Entity
@Table(name="client" )
public class Client {
  @Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

@Column(name="ICE",unique = true, nullable = false)
private Long ICE;

    @Column(name = "name")
    private String name;

    @Column(name = "email", unique = true)
    private String email;

    @Column(name = "Raison_social" , nullable = false, unique = true)
    private String raisonSocial;

    @Column(name = "adresse")
    private String adresse;

    public Long getICE() {
        return ICE;
    }

    public void setICE(Long ICE) {
        this.ICE = ICE  ;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRaisonSocial() {
        return raisonSocial;
    }

    public void setRaisonSocial(String raisonSocial) {
        this.raisonSocial = raisonSocial;
    }

public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }




}
