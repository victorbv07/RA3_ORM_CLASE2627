package es.ciudadescolar.instituto;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity //Indica que tiene que mapear esta clase
@Table(name = "alumnos") //Indica el nombre de la tabla que va a crear
public class Alumno implements Serializable
{
    @Id //Indica que es la clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) //Le dice a JPA que es auto_increment
    @Column(name = "identificador") //Indica el nombre de la columna que va a crear
    private Long id;

    @Column(name = "nombre", nullable = false) //Define nombre de columna y que no puede ser nulable
    private String nombre;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    public Alumno(){};

    public Alumno(String nombre, String email)
    {
        this.nombre = nombre;
        this.email = email;
    }

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getNombre()
    {
        return nombre;
    }

    public void setNombre(String nombre)
    {
        this.nombre = nombre;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    //Sabiendo que email nos dicen que es único y obligatorio
    @Override
    public int hashCode()
    {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((email == null) ? 0 : email.hashCode());
        return result;
    }

    //Sabiendo que email nos dicen que es único y obligatorio
    @Override
    public boolean equals(Object obj)
    {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;

        Alumno other = (Alumno) obj;

        if (email == null)
        {
            if (other.email != null) return false;
        }
        else if (!email.equals(other.email)) return false;

        return true;
    }

    @Override
    public String toString()
    {
        return "Alumno [id = " + id + ", nombre = " + nombre + ", email = " + email + "]";
    }
}
